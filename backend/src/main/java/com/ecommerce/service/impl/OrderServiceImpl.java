package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.ErrorCode;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.OrderCreateDTO;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.repository.OrderMapper;
import com.ecommerce.repository.ProductSkuMapper;
import com.ecommerce.service.*;
import com.ecommerce.vo.OrderItemVO;
import com.ecommerce.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final ProductService productService;
    private final ProductSkuMapper productSkuMapper;
    private final OrderItemService orderItemService;
    private final UserAddressService addressService;
    private final CartService cartService;
    private final LogisticsService logisticsService;
    private final CouponService couponService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(Long userId, OrderCreateDTO dto) {
        // 获取收货地址
        UserAddress address = addressService.getById(dto.getAddressId());
        if (address == null) {
            throw new BusinessException("收货地址不存在");
        }

        // 计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        Long merchantId = null;

        for (OrderCreateDTO.CartItem item : dto.getItems()) {
            Product product = productService.getById(item.getProductId());
            if (product == null || product.getStatus() != 1) {
                throw new BusinessException(ErrorCode.PRODUCT_OFF_SHELF);
            }

            // 扣减库存
            boolean success = productService.deductStock(item.getSkuId(), item.getQuantity());
            if (!success) {
                throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH);
            }

            merchantId = product.getMerchantId();

            // 查询SKU
            ProductSku sku = productSkuMapper.selectById(item.getSkuId());
            BigDecimal itemTotal = sku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setSkuId(sku.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getMainImage());
            orderItem.setPrice(sku.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setTotalAmount(itemTotal);
            orderItems.add(orderItem);

            // 删除购物车
            if (item.getCartId() != null) {
                cartService.removeById(item.getCartId());
            }
        }

        // 计算优惠
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal couponAmount = BigDecimal.ZERO;
        BigDecimal pointsAmount = BigDecimal.ZERO;

        // 使用优惠券
        if (dto.getCouponId() != null) {
            couponAmount = couponService.useCoupon(dto.getCouponId(), userId, totalAmount);
            discountAmount = discountAmount.add(couponAmount);
        }

        // 使用积分
        if (dto.getUsePoints() != null && dto.getUsePoints() > 0) {
            pointsAmount = BigDecimal.valueOf(dto.getUsePoints()).multiply(BigDecimal.valueOf(0.01));
            discountAmount = discountAmount.add(pointsAmount);
        }

        // 计算运费(简单逻辑：满99包邮)
        BigDecimal freightAmount = BigDecimal.ZERO;
        if (totalAmount.compareTo(BigDecimal.valueOf(99)) < 0) {
            freightAmount = BigDecimal.valueOf(10);
        }

        BigDecimal payAmount = totalAmount.subtract(discountAmount).add(freightAmount);

        // 生成订单号
        String orderNo = generateOrderNo();

        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setMerchantId(merchantId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(payAmount);
        order.setFreightAmount(freightAmount);
        order.setDiscountAmount(discountAmount);
        order.setCouponId(dto.getCouponId());
        order.setCouponAmount(couponAmount);
        order.setPointsAmount(pointsAmount);
        order.setPointsUsed(dto.getUsePoints() != null ? dto.getUsePoints() : 0);
        order.setPayType(dto.getPayType());
        order.setStatus(0); // 待支付
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        order.setBuyerNote(dto.getBuyerNote());
        order.setAutoReceiveTime(LocalDateTime.now().plusDays(15)); // 15天自动收货
        save(order);

        // 保存订单商品
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            item.setOrderNo(orderNo);
        }
        orderItemService.saveBatch(orderItems);

        return getOrderDetail(order.getId(), userId);
    }

    @Override
    public OrderVO getOrderDetail(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null || (userId != null && !order.getUserId().equals(userId))) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        OrderVO vo = BeanUtil.copyProperties(order, OrderVO.class);
        vo.setStatusText(getStatusText(order.getStatus()));

        // 查询订单商品
        List<OrderItem> items = orderItemService.lambdaQuery()
                .eq(OrderItem::getOrderId, orderId)
                .list();
        vo.setItems(items.stream().map(item -> {
            OrderItemVO itemVO = BeanUtil.copyProperties(item, OrderItemVO.class);
            return itemVO;
        }).collect(Collectors.toList()));

        // 查询物流
        if (order.getStatus() >= 2) {
            Logistics logistics = logisticsService.lambdaQuery()
                    .eq(Logistics::getOrderId, orderId)
                    .one();
            if (logistics != null) {
                vo.setLogistics(BeanUtil.copyProperties(logistics, com.ecommerce.vo.LogisticsVO.class));
            }
        }

        return vo;
    }

    @Override
    public PageResult<OrderVO> getUserOrderList(Long userId, Integer status, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> page = page(new Page<>(pageNum, pageSize), wrapper);
        List<OrderVO> voList = page.getRecords().stream()
                .map(order -> getOrderDetail(order.getId(), null))
                .collect(Collectors.toList());

        return new PageResult<>(page.getTotal(), voList, pageNum, pageSize);
    }

    @Override
    public PageResult<OrderVO> getMerchantOrderList(Long merchantId, Integer status, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getMerchantId, merchantId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> page = page(new Page<>(pageNum, pageSize), wrapper);
        List<OrderVO> voList = page.getRecords().stream()
                .map(order -> getOrderDetail(order.getId(), null))
                .collect(Collectors.toList());

        return new PageResult<>(page.getTotal(), voList, pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, Long userId, String reason) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != 0) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }

        order.setStatus(4);
        order.setCancelReason(reason);
        order.setCancelTime(LocalDateTime.now());
        updateById(order);

        // 恢复库存
        List<OrderItem> items = orderItemService.lambdaQuery()
                .eq(OrderItem::getOrderId, orderId)
                .list();
        for (OrderItem item : items) {
            productService.restoreStock(item.getSkuId(), item.getQuantity());
        }

        // 恢复优惠券
        if (order.getCouponId() != null) {
            couponService.restoreCoupon(order.getCouponId(), userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deliverOrder(Long orderId, Long merchantId, String company, String trackingNo) {
        Order order = getById(orderId);
        if (order == null || !order.getMerchantId().equals(merchantId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != 1) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }

        order.setStatus(2);
        order.setDeliveryTime(LocalDateTime.now());
        updateById(order);

        // 保存物流信息
        Logistics logistics = new Logistics();
        logistics.setOrderId(orderId);
        logistics.setOrderNo(order.getOrderNo());
        logistics.setCompany(company);
        logistics.setTrackingNo(trackingNo);
        logistics.setStatus(1);
        logisticsService.save(logistics);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceive(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != 2) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }

        order.setStatus(3);
        order.setReceiveTime(LocalDateTime.now());
        updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payCallback(String orderNo, String tradeNo) {
        Order order = lambdaQuery().eq(Order::getOrderNo, orderNo).one();
        if (order == null || order.getStatus() != 0) {
            return;
        }

        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        order.setPayTradeNo(tradeNo);
        updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoCancelExpiredOrders() {
        // 30分钟未支付自动取消
        LocalDateTime expireTime = LocalDateTime.now().minusMinutes(30);
        List<Order> orders = baseMapper.selectExpiredOrders(expireTime);
        for (Order order : orders) {
            cancelOrder(order.getId(), order.getUserId(), "超时未支付自动取消");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoConfirmReceive() {
        // 15天未确认自动收货
        List<Order> orders = baseMapper.selectAutoReceiveOrders(LocalDateTime.now());
        for (Order order : orders) {
            order.setStatus(3);
            order.setReceiveTime(LocalDateTime.now());
            updateById(order);
        }
    }

    private String generateOrderNo() {
        return "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + IdUtil.getSnowflakeNextIdStr().substring(0, 6);
    }

    private String getStatusText(Integer status) {
        return switch (status) {
            case 0 -> "待支付";
            case 1 -> "待发货";
            case 2 -> "待收货";
            case 3 -> "已完成";
            case 4 -> "已取消";
            case 5 -> "已退款";
            default -> "未知";
        };
    }
}

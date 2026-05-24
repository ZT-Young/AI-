package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.OrderCreateDTO;
import com.ecommerce.entity.Order;
import com.ecommerce.vo.OrderVO;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 创建订单
     */
    OrderVO createOrder(Long userId, OrderCreateDTO dto);

    /**
     * 订单详情
     */
    OrderVO getOrderDetail(Long orderId, Long userId);

    /**
     * 用户订单列表
     */
    PageResult<OrderVO> getUserOrderList(Long userId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 商家订单列表
     */
    PageResult<OrderVO> getMerchantOrderList(Long merchantId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 取消订单
     */
    void cancelOrder(Long orderId, Long userId, String reason);

    /**
     * 发货
     */
    void deliverOrder(Long orderId, Long merchantId, String company, String trackingNo);

    /**
     * 确认收货
     */
    void confirmReceive(Long orderId, Long userId);

    /**
     * 支付回调
     */
    void payCallback(String orderNo, String tradeNo);

    /**
     * 自动取消过期订单
     */
    void autoCancelExpiredOrders();

    /**
     * 自动确认收货
     */
    void autoConfirmReceive();
}

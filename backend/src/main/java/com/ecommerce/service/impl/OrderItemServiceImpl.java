package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.repository.OrderItemMapper;
import com.ecommerce.service.OrderItemService;
import org.springframework.stereotype.Service;

/**
 * 订单商品服务实现
 */
@Service
public class OrderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> implements OrderItemService {
}

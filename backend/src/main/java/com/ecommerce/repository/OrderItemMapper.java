package com.ecommerce.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单商品Mapper
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}

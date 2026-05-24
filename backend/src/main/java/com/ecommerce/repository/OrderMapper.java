package com.ecommerce.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT * FROM `order` WHERE status = 0 AND create_time < #{expireTime} AND deleted = 0")
    List<Order> selectExpiredOrders(@Param("expireTime") LocalDateTime expireTime);

    @Select("SELECT * FROM `order` WHERE status = 2 AND auto_receive_time < #{now} AND deleted = 0")
    List<Order> selectAutoReceiveOrders(@Param("now") LocalDateTime now);
}

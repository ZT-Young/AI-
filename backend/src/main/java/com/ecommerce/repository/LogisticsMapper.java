package com.ecommerce.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.entity.Logistics;
import org.apache.ibatis.annotations.Mapper;

/**
 * 物流Mapper
 */
@Mapper
public interface LogisticsMapper extends BaseMapper<Logistics> {
}

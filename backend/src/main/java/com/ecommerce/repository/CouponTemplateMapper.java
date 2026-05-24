package com.ecommerce.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.entity.CouponTemplate;
import org.apache.ibatis.annotations.Mapper;

/**
 * 优惠券模板Mapper
 */
@Mapper
public interface CouponTemplateMapper extends BaseMapper<CouponTemplate> {
}

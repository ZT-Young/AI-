package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.entity.CouponTemplate;

import java.math.BigDecimal;

/**
 * 优惠券服务接口
 */
public interface CouponService extends IService<CouponTemplate> {

    /**
     * 领取优惠券
     */
    void receiveCoupon(Long couponTemplateId, Long userId);

    /**
     * 使用优惠券
     */
    BigDecimal useCoupon(Long couponId, Long userId, BigDecimal orderAmount);

    /**
     * 恢复优惠券
     */
    void restoreCoupon(Long couponId, Long userId);
}

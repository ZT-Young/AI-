package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.ErrorCode;
import com.ecommerce.entity.CouponTemplate;
import com.ecommerce.entity.UserCoupon;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.repository.CouponTemplateMapper;
import com.ecommerce.repository.UserCouponMapper;
import com.ecommerce.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券服务实现
 */
@Service
@RequiredArgsConstructor
public class CouponServiceImpl extends ServiceImpl<CouponTemplateMapper, CouponTemplate> implements CouponService {

    private final UserCouponMapper userCouponMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receiveCoupon(Long couponTemplateId, Long userId) {
        CouponTemplate template = getById(couponTemplateId);
        if (template == null || template.getStatus() != 1) {
            throw new BusinessException(ErrorCode.COUPON_NOT_FOUND);
        }

        // 检查时间
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(template.getStartTime()) || now.isAfter(template.getEndTime())) {
            throw new BusinessException(ErrorCode.COUPON_NOT_AVAILABLE);
        }

        // 检查库存
        if (template.getUsed() >= template.getTotal()) {
            throw new BusinessException(ErrorCode.COUPON_NOT_AVAILABLE);
        }

        // 检查领取限制
        Long count = userCouponMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getCouponTemplateId, couponTemplateId)
        );
        if (count >= template.getPerLimit()) {
            throw new BusinessException(ErrorCode.COUPON_RECEIVED);
        }

        // 发放优惠券
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponTemplateId(couponTemplateId);
        userCoupon.setStatus(0);
        userCouponMapper.insert(userCoupon);

        // 更新已领数量
        template.setUsed(template.getUsed() + 1);
        updateById(template);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal useCoupon(Long couponId, Long userId, BigDecimal orderAmount) {
        UserCoupon userCoupon = userCouponMapper.selectById(couponId);
        if (userCoupon == null || !userCoupon.getUserId().equals(userId) || userCoupon.getStatus() != 0) {
            throw new BusinessException(ErrorCode.COUPON_NOT_AVAILABLE);
        }

        CouponTemplate template = getById(userCoupon.getCouponTemplateId());
        if (template == null) {
            throw new BusinessException(ErrorCode.COUPON_NOT_FOUND);
        }

        // 检查最低消费
        if (orderAmount.compareTo(template.getMinAmount()) < 0) {
            throw new BusinessException("未达到最低消费金额");
        }

        BigDecimal discount;
        if (template.getType() == 1) {
            // 满减券
            discount = template.getValue();
        } else if (template.getType() == 2) {
            // 折扣券
            discount = orderAmount.multiply(BigDecimal.ONE.subtract(template.getValue().divide(BigDecimal.TEN)));
            if (template.getMaxDiscount() != null && discount.compareTo(template.getMaxDiscount()) > 0) {
                discount = template.getMaxDiscount();
            }
        } else {
            // 无门槛券
            discount = template.getValue();
        }

        // 标记已使用
        userCoupon.setStatus(1);
        userCoupon.setUseTime(LocalDateTime.now());
        userCouponMapper.updateById(userCoupon);

        return discount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreCoupon(Long couponId, Long userId) {
        UserCoupon userCoupon = userCouponMapper.selectById(couponId);
        if (userCoupon != null && userCoupon.getUserId().equals(userId)) {
            userCoupon.setStatus(0);
            userCoupon.setUseTime(null);
            userCouponMapper.updateById(userCoupon);
        }
    }
}

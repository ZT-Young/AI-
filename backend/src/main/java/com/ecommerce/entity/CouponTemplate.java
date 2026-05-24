package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券模板实体
 */
@Data
@TableName("coupon_template")
public class CouponTemplate implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long merchantId;

    private String name;

    /**
     * 类型:1满减,2折扣,3无门槛
     */
    private Integer type;

    private BigDecimal value;

    private BigDecimal minAmount;

    private BigDecimal maxDiscount;

    private Integer total;

    private Integer used;

    private Integer perLimit;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String categoryIds;

    private String productIds;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Data
@TableName("`order`")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long userId;

    private Long merchantId;

    private BigDecimal totalAmount;

    private BigDecimal payAmount;

    private BigDecimal freightAmount;

    private BigDecimal discountAmount;

    private Long couponId;

    private BigDecimal couponAmount;

    private BigDecimal pointsAmount;

    private Integer pointsUsed;

    private Integer payType;

    private LocalDateTime payTime;

    private String payTradeNo;

    /**
     * 状态:0待支付,1待发货,2待收货,3已完成,4已取消,5已退款
     */
    private Integer status;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    private String buyerNote;

    private String sellerNote;

    private LocalDateTime deliveryTime;

    private LocalDateTime receiveTime;

    private LocalDateTime autoReceiveTime;

    private String cancelReason;

    private LocalDateTime cancelTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}

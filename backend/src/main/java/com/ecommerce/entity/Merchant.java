package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商家实体
 */
@Data
@TableName("merchant")
public class Merchant implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String shopName;

    private String shopLogo;

    private String shopDesc;

    private String contactName;

    private String contactPhone;

    private String businessLicense;

    private String idCardFront;

    private String idCardBack;

    private Long categoryId;

    /**
     * 状态:0待审核,1正常,2冻结,3驳回
     */
    private Integer status;

    private String auditRemark;

    private BigDecimal commissionRate;

    private String settleAccount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}

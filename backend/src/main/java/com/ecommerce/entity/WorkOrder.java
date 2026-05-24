package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 工单实体
 */
@Data
@TableName("work_order")
public class WorkOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long sessionId;

    private Long userId;

    private Long merchantId;

    /**
     * 类型:1咨询,2投诉,3建议,4售后
     */
    private Integer type;

    private String title;

    private String description;

    private String images;

    /**
     * 优先级:1低,2中,3高,4紧急
     */
    private Integer priority;

    /**
     * 状态:0待处理,1处理中,2待确认,3已关闭
     */
    private Integer status;

    private Long assigneeId;

    private String processNote;

    private LocalDateTime deadline;

    private String closeReason;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

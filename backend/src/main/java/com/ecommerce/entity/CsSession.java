package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 客服会话实体
 */
@Data
@TableName("cs_session")
public class CsSession implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String sessionNo;

    private Long userId;

    private Long merchantId;

    private Long staffId;

    /**
     * 类型:1机器人,2人工
     */
    private Integer type;

    /**
     * 状态:0进行中,1已结束
     */
    private Integer status;

    private String source;

    private String orderNo;

    private Integer satisfaction;

    private String summary;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

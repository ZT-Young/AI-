package com.ecommerce.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 客服消息实体
 */
@Data
@TableName("cs_message")
public class CsMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;

    /**
     * 发送者类型:1用户,2机器人,3客服
     */
    private Integer senderType;

    private Long senderId;

    private String content;

    /**
     * 内容类型:1文本,2图片,3商品卡片,4订单卡片,5系统消息
     */
    private Integer contentType;

    private String extraData;

    private Integer isRead;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

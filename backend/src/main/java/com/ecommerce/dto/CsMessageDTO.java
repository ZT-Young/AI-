package com.ecommerce.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

/**
 * 客服消息DTO
 */
@Data
public class CsMessageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "会话ID不能为空")
    private Long sessionId;

    /**
     * 内容类型:1文本,2图片,3商品卡片,4订单卡片
     */
    private Integer contentType = 1;

    private String content;

    private String extraData;

    /**
     * 关联订单号
     */
    private String orderNo;
}

package com.ecommerce.vo;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 客服消息VO
 */
@Data
public class CsMessageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long sessionId;

    private Integer senderType;

    private Long senderId;

    private String senderName;

    private String senderAvatar;

    private String content;

    private Integer contentType;

    private String extraData;

    private Integer isRead;

    private LocalDateTime createTime;
}

package com.ecommerce.vo;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 客服会话VO
 */
@Data
public class CsSessionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String sessionNo;

    private Long userId;

    private String userName;

    private String userAvatar;

    private Long merchantId;

    private String shopName;

    private Long staffId;

    private String staffName;

    private Integer type;

    private Integer status;

    private String source;

    private String orderNo;

    private Integer satisfaction;

    private String summary;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private LocalDateTime createTime;

    private LocalDateTime lastMessageTime;

    private String lastMessage;

    private Integer unreadCount;

    private List<CsMessageVO> messages;

    private UserPortraitVO userPortrait;
}

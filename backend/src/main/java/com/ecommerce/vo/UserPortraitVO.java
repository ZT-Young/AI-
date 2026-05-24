package com.ecommerce.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 用户画像VO - 客服侧边栏展示
 */
@Data
public class UserPortraitVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;

    private String nickname;

    private String avatar;

    private String phone;

    private Integer memberLevel;

    private String memberLevelName;

    private Integer totalOrders;

    private BigDecimal totalAmount;

    private Integer totalReviews;

    private Integer totalConsultations;

    private Integer totalAftersales;

    private List<OrderVO> recentOrders;

    private List<CsSessionVO> recentSessions;

    private List<String> tags;
}

package com.ecommerce.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情VO
 */
@Data
public class OrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String orderNo;

    private Long userId;

    private String userName;

    private Long merchantId;

    private String shopName;

    private BigDecimal totalAmount;

    private BigDecimal payAmount;

    private BigDecimal freightAmount;

    private BigDecimal discountAmount;

    private BigDecimal couponAmount;

    private Integer payType;

    private LocalDateTime payTime;

    private Integer status;

    private String statusText;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    private String buyerNote;

    private String sellerNote;

    private LocalDateTime deliveryTime;

    private LocalDateTime receiveTime;

    private LocalDateTime createTime;

    private List<OrderItemVO> items;

    private LogisticsVO logistics;
}

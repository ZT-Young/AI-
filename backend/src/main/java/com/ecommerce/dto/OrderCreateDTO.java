package com.ecommerce.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 创建订单DTO
 */
@Data
public class OrderCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "购物车商品不能为空")
    private List<CartItem> items;

    @NotNull(message = "收货地址不能为空")
    private Long addressId;

    private Long couponId;

    private Integer usePoints;

    private String buyerNote;

    /**
     * 支付方式:1微信,2支付宝,3余额
     */
    private Integer payType;

    @Data
    public static class CartItem implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long cartId;

        @NotNull(message = "商品ID不能为空")
        private Long productId;

        @NotNull(message = "SKU ID不能为空")
        private Long skuId;

        @NotNull(message = "数量不能为空")
        private Integer quantity;
    }
}

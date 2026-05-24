package com.ecommerce.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CartVO {
    private Long id;
    private Long userId;
    private Long productId;
    private Long skuId;
    private Integer quantity;
    private Integer checked;
    private String productName;
    private String productImage;
    private BigDecimal price;
    private Integer stock;
    private String skuSpecs;
    private LocalDateTime createTime;
}

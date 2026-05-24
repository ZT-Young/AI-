package com.ecommerce.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * SKU VO
 */
@Data
public class SkuVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long productId;

    private String skuCode;

    private Map<String, String> specs;

    private BigDecimal price;

    private Integer stock;

    private String image;

    private Integer sales;
}

package com.ecommerce.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品详情VO
 */
@Data
public class ProductVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long merchantId;

    private String merchantName;

    private String shopName;

    private Long categoryId;

    private String categoryName;

    private String name;

    private String subtitle;

    private String mainImage;

    private List<String> images;

    private String video;

    private String detail;

    private BigDecimal price;

    private BigDecimal marketPrice;

    private Integer sales;

    private Integer stock;

    private String unit;

    private Integer isNew;

    private Integer isHot;

    private Integer isRecommend;

    private List<SkuVO> skus;

    private List<String> specNames;

    private List<List<String>> specValues;
}

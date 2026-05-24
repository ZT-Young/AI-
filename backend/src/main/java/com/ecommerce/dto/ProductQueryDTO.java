package com.ecommerce.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品查询DTO
 */
@Data
public class ProductQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long categoryId;

    private Long merchantId;

    private Long brandId;

    private String keyword;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    private Integer isNew;

    private Integer isHot;

    private Integer isRecommend;

    /**
     * 排序:1销量,2价格升序,3价格降序,4最新
     */
    private Integer sortType;

    private Integer pageNum = 1;

    private Integer pageSize = 20;
}

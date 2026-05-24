package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.ProductQueryDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.vo.ProductVO;

/**
 * 商品服务接口
 */
public interface ProductService extends IService<Product> {

    /**
     * 商品列表查询
     */
    PageResult<ProductVO> getProductList(ProductQueryDTO query);

    /**
     * 商品详情
     */
    ProductVO getProductDetail(Long productId);

    /**
     * 商品上架
     */
    void onShelf(Long productId, Long merchantId);

    /**
     * 商品下架
     */
    void offShelf(Long productId, Long merchantId);

    /**
     * 扣减库存
     */
    boolean deductStock(Long skuId, Integer quantity);

    /**
     * 恢复库存
     */
    boolean restoreStock(Long skuId, Integer quantity);
}

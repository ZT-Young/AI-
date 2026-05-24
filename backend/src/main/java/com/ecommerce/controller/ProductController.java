package com.ecommerce.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.ProductQueryDTO;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductSku;
import com.ecommerce.repository.ProductMapper;
import com.ecommerce.repository.ProductSkuMapper;
import com.ecommerce.service.ProductService;
import com.ecommerce.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品控制器
 */
@Tag(name = "商品管理")
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;

    @Operation(summary = "商品列表")
    @GetMapping("/list")
    public Result<PageResult<ProductVO>> getProductList(ProductQueryDTO query) {
        return Result.success(productService.getProductList(query));
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public Result<ProductVO> getProductDetail(@PathVariable Long id) {
        return Result.success(productService.getProductDetail(id));
    }

    @Operation(summary = "添加商品")
    @PostMapping("/add")
    public Result<Void> addProduct(@RequestBody ProductAddDTO dto) {
        Product product = new Product();
        product.setMerchantId(dto.getMerchantId() != null ? dto.getMerchantId() : 1L);
        product.setCategoryId(dto.getCategoryId() != null ? dto.getCategoryId() : 1L);
        product.setName(dto.getName());
        product.setSubtitle(dto.getSubtitle());
        product.setMainImage(dto.getMainImage());
        product.setPrice(dto.getPrice());
        product.setMarketPrice(dto.getMarketPrice());
        product.setStock(dto.getStock());
        product.setSales(0);
        product.setStatus(1);
        product.setIsHot(dto.getIsHot() != null ? dto.getIsHot() : 0);
        product.setIsNew(dto.getIsNew() != null ? dto.getIsNew() : 0);
        product.setIsRecommend(dto.getIsRecommend() != null ? dto.getIsRecommend() : 0);
        productMapper.insert(product);

        // 添加SKU
        if (dto.getSkus() != null && !dto.getSkus().isEmpty()) {
            for (SkuDTO skuDto : dto.getSkus()) {
                ProductSku sku = new ProductSku();
                sku.setProductId(product.getId());
                sku.setSkuCode(skuDto.getSkuCode());
                sku.setSpecs(skuDto.getSpecs());
                sku.setPrice(skuDto.getPrice());
                sku.setStock(skuDto.getStock());
                sku.setStatus(1);
                productSkuMapper.insert(sku);
            }
        }

        return Result.success();
    }

    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productMapper.deleteById(id);
        // 删除关联的SKU
        productSkuMapper.delete(new LambdaQueryWrapper<ProductSku>()
                .eq(ProductSku::getProductId, id));
        return Result.success();
    }

    @Data
    public static class ProductAddDTO {
        private Long merchantId;
        private Long categoryId;
        private String name;
        private String subtitle;
        private String mainImage;
        private BigDecimal price;
        private BigDecimal marketPrice;
        private Integer stock;
        private Integer isHot;
        private Integer isNew;
        private Integer isRecommend;
        private List<SkuDTO> skus;
    }

    @Data
    public static class SkuDTO {
        private String skuCode;
        private String specs;
        private BigDecimal price;
        private Integer stock;
    }
}

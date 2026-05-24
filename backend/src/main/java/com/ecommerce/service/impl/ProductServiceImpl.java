package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.ErrorCode;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.ProductQueryDTO;
import com.ecommerce.entity.Merchant;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductSku;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.repository.ProductMapper;
import com.ecommerce.repository.ProductSkuMapper;
import com.ecommerce.service.MerchantService;
import com.ecommerce.service.ProductService;
import com.ecommerce.vo.ProductVO;
import com.ecommerce.vo.SkuVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品服务实现
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    private final ProductSkuMapper skuMapper;
    private final MerchantService merchantService;

    @Override
    public PageResult<ProductVO> getProductList(ProductQueryDTO query) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1); // 只查询上架商品

        if (query.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, query.getCategoryId());
        }
        if (query.getMerchantId() != null) {
            wrapper.eq(Product::getMerchantId, query.getMerchantId());
        }
        if (query.getBrandId() != null) {
            wrapper.eq(Product::getBrandId, query.getBrandId());
        }
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.like(Product::getName, query.getKeyword());
        }
        if (query.getMinPrice() != null) {
            wrapper.ge(Product::getPrice, query.getMinPrice());
        }
        if (query.getMaxPrice() != null) {
            wrapper.le(Product::getPrice, query.getMaxPrice());
        }
        if (query.getIsNew() != null && query.getIsNew() == 1) {
            wrapper.eq(Product::getIsNew, 1);
        }
        if (query.getIsHot() != null && query.getIsHot() == 1) {
            wrapper.eq(Product::getIsHot, 1);
        }
        if (query.getIsRecommend() != null && query.getIsRecommend() == 1) {
            wrapper.eq(Product::getIsRecommend, 1);
        }

        // 排序
        if (query.getSortType() != null) {
            switch (query.getSortType()) {
                case 1 -> wrapper.orderByDesc(Product::getSales);
                case 2 -> wrapper.orderByAsc(Product::getPrice);
                case 3 -> wrapper.orderByDesc(Product::getPrice);
                case 4 -> wrapper.orderByDesc(Product::getCreateTime);
                default -> wrapper.orderByDesc(Product::getSort);
            }
        } else {
            wrapper.orderByDesc(Product::getSort);
        }

        Page<Product> page = page(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);

        List<ProductVO> voList = page.getRecords().stream().map(product -> {
            ProductVO vo = BeanUtil.copyProperties(product, ProductVO.class);
            if (product.getImages() != null) {
                vo.setImages(JSONUtil.toList(product.getImages(), String.class));
            }
            // 查询SKU
            List<ProductSku> skus = skuMapper.selectList(
                    new LambdaQueryWrapper<ProductSku>()
                            .eq(ProductSku::getProductId, product.getId())
                            .eq(ProductSku::getStatus, 1)
            );
            List<SkuVO> skuVOs = skus.stream().map(sku -> {
                SkuVO skuVO = BeanUtil.copyProperties(sku, SkuVO.class, "specs");
                if (sku.getSpecs() != null) {
                    skuVO.setSpecs(JSONUtil.toBean(sku.getSpecs(), Map.class));
                }
                return skuVO;
            }).collect(Collectors.toList());
            vo.setSkus(skuVOs);

            // 商家信息
            Merchant merchant = merchantService.getById(product.getMerchantId());
            if (merchant != null) {
                vo.setShopName(merchant.getShopName());
            }
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(page.getTotal(), voList, query.getPageNum(), query.getPageSize());
    }

    @Override
    public ProductVO getProductDetail(Long productId) {
        Product product = getById(productId);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        ProductVO vo = BeanUtil.copyProperties(product, ProductVO.class);
        if (product.getImages() != null) {
            vo.setImages(JSONUtil.toList(product.getImages(), String.class));
        }

        // 查询SKU
        List<ProductSku> skus = skuMapper.selectList(
                new LambdaQueryWrapper<ProductSku>()
                        .eq(ProductSku::getProductId, productId)
                        .eq(ProductSku::getStatus, 1)
        );
        List<SkuVO> skuVOs = skus.stream().map(sku -> {
            SkuVO skuVO = BeanUtil.copyProperties(sku, SkuVO.class, "specs");
            if (sku.getSpecs() != null) {
                skuVO.setSpecs(JSONUtil.toBean(sku.getSpecs(), Map.class));
            }
            return skuVO;
        }).collect(Collectors.toList());
        vo.setSkus(skuVOs);

        // 商家信息
        Merchant merchant = merchantService.getById(product.getMerchantId());
        if (merchant != null) {
            vo.setShopName(merchant.getShopName());
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onShelf(Long productId, Long merchantId) {
        Product product = getById(productId);
        if (product == null || !product.getMerchantId().equals(merchantId)) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        product.setStatus(1);
        updateById(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offShelf(Long productId, Long merchantId) {
        Product product = getById(productId);
        if (product == null || !product.getMerchantId().equals(merchantId)) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        product.setStatus(0);
        updateById(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductStock(Long skuId, Integer quantity) {
        ProductSku sku = skuMapper.selectById(skuId);
        if (sku == null || sku.getStock() < quantity) {
            return false;
        }
        // 扣减SKU库存
        sku.setStock(sku.getStock() - quantity);
        sku.setSales(sku.getSales() + quantity);
        skuMapper.updateById(sku);
        // 扣减SPU库存
        baseMapper.deductStock(sku.getProductId(), quantity);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean restoreStock(Long skuId, Integer quantity) {
        ProductSku sku = skuMapper.selectById(skuId);
        if (sku == null) {
            return false;
        }
        sku.setStock(sku.getStock() + quantity);
        skuMapper.updateById(sku);
        baseMapper.restoreStock(sku.getProductId(), quantity);
        return true;
    }
}

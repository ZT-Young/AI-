package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductSku;
import com.ecommerce.repository.CartMapper;
import com.ecommerce.repository.ProductMapper;
import com.ecommerce.repository.ProductSkuMapper;
import com.ecommerce.service.CartService;
import com.ecommerce.vo.CartVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 购物车服务实现
 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    private final ProductMapper productMapper;
    private final ProductSkuMapper skuMapper;

    @Override
    public List<CartVO> getCartList(Long userId) {
        List<Cart> carts = lambdaQuery()
                .eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getCreateTime)
                .list();

        List<CartVO> voList = new ArrayList<>();
        for (Cart cart : carts) {
            CartVO vo = new CartVO();
            BeanUtil.copyProperties(cart, vo);

            // 查询商品信息
            Product product = productMapper.selectById(cart.getProductId());
            if (product != null) {
                vo.setProductName(product.getName());
                vo.setProductImage(product.getMainImage());
                vo.setPrice(product.getPrice());
                vo.setStock(product.getStock());
            }

            // 查询SKU信息
            if (cart.getSkuId() != null && cart.getSkuId() > 0) {
                ProductSku sku = skuMapper.selectById(cart.getSkuId());
                if (sku != null) {
                    vo.setPrice(sku.getPrice());
                    vo.setStock(sku.getStock());
                    vo.setSkuSpecs(sku.getSpecs() != null ? sku.getSpecs().toString() : "");
                }
            }

            voList.add(vo);
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addToCart(Long userId, Long productId, Long skuId, Integer quantity) {
        // 检查是否已存在
        Cart existCart = lambdaQuery()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, productId)
                .eq(skuId != null && skuId > 0, Cart::getSkuId, skuId)
                .one();

        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + quantity);
            updateById(existCart);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setSkuId(skuId);
            cart.setQuantity(quantity);
            cart.setChecked(1);
            save(cart);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuantity(Long cartId, Long userId, Integer quantity) {
        lambdaUpdate()
                .eq(Cart::getId, cartId)
                .eq(Cart::getUserId, userId)
                .set(Cart::getQuantity, quantity)
                .update();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCart(List<Long> cartIds, Long userId) {
        lambdaUpdate()
                .in(Cart::getId, cartIds)
                .eq(Cart::getUserId, userId)
                .remove();
    }
}

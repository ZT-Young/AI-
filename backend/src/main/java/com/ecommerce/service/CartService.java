package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.entity.Cart;
import com.ecommerce.vo.CartVO;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService extends IService<Cart> {

    /**
     * 获取购物车列表
     */
    List<CartVO> getCartList(Long userId);

    /**
     * 添加购物车
     */
    void addToCart(Long userId, Long productId, Long skuId, Integer quantity);

    /**
     * 更新购物车数量
     */
    void updateQuantity(Long cartId, Long userId, Integer quantity);

    /**
     * 删除购物车
     */
    void deleteCart(List<Long> cartIds, Long userId);
}

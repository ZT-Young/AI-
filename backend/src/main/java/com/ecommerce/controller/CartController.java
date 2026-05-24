package com.ecommerce.controller;

import com.ecommerce.common.Result;
import com.ecommerce.service.CartService;
import com.ecommerce.vo.CartVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 */
@Tag(name = "购物车管理")
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @Operation(summary = "购物车列表")
    @GetMapping("/list")
    public Result<List<CartVO>> getCartList() {
        try {
            Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
            return Result.success(cartService.getCartList(userId));
        } catch (Exception e) {
            return Result.success(List.of());
        }
    }

    @Operation(summary = "添加购物车")
    @PostMapping("/add")
    public Result<Void> addToCart(@RequestParam Long productId, @RequestParam Long skuId,
                                  @RequestParam(defaultValue = "1") Integer quantity) {
        try {
            Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
            cartService.addToCart(userId, productId, skuId, quantity);
            return Result.success();
        } catch (cn.dev33.satoken.exception.NotLoginException e) {
            return Result.error(401, "请先登录");
        }
    }

    @Operation(summary = "更新数量")
    @PutMapping("/{id}/quantity")
    public Result<Void> updateQuantity(@PathVariable Long id, @RequestParam Integer quantity) {
        try {
            Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
            cartService.updateQuantity(id, userId, quantity);
            return Result.success();
        } catch (cn.dev33.satoken.exception.NotLoginException e) {
            return Result.error(401, "请先登录");
        }
    }

    @Operation(summary = "删除购物车")
    @DeleteMapping("/delete")
    public Result<Void> deleteCart(@RequestBody List<Long> ids) {
        try {
            Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
            cartService.deleteCart(ids, userId);
            return Result.success();
        } catch (cn.dev33.satoken.exception.NotLoginException e) {
            return Result.error(401, "请先登录");
        }
    }
}

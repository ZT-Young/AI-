package com.ecommerce.controller;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.entity.Merchant;
import com.ecommerce.entity.Order;
import com.ecommerce.service.MerchantService;
import com.ecommerce.service.OrderService;
import com.ecommerce.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商家控制器
 */
@Tag(name = "商家管理")
@RestController
@RequestMapping("/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;
    private final OrderService orderService;

    @Operation(summary = "商家入驻申请")
    @PostMapping("/apply")
    public Result<Void> apply(@RequestBody Merchant merchant) {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        merchant.setUserId(userId);
        merchantService.apply(merchant);
        return Result.success();
    }

    @Operation(summary = "获取商家信息")
    @GetMapping("/info")
    public Result<Merchant> getMerchantInfo() {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        Merchant merchant = merchantService.lambdaQuery().eq(Merchant::getUserId, userId).one();
        return Result.success(merchant);
    }

    @Operation(summary = "商家订单列表")
    @GetMapping("/orders")
    public Result<PageResult<OrderVO>> getMerchantOrders(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        Merchant merchant = merchantService.lambdaQuery().eq(Merchant::getUserId, userId).one();
        if (merchant == null) {
            return Result.error("商家不存在");
        }
        return Result.success(orderService.getMerchantOrderList(merchant.getId(), status, pageNum, pageSize));
    }

    @Operation(summary = "订单发货")
    @PostMapping("/orders/{orderId}/deliver")
    public Result<Void> deliverOrder(@PathVariable Long orderId,
                                      @RequestParam String company,
                                      @RequestParam String trackingNo) {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        Merchant merchant = merchantService.lambdaQuery().eq(Merchant::getUserId, userId).one();
        if (merchant == null) {
            return Result.error("商家不存在");
        }
        orderService.deliverOrder(orderId, merchant.getId(), company, trackingNo);
        return Result.success();
    }
}

package com.ecommerce.controller;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.OrderCreateDTO;
import com.ecommerce.service.OrderService;
import com.ecommerce.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 */
@Tag(name = "订单管理")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "创建订单")
    @PostMapping("/create")
    public Result<OrderVO> createOrder(@Valid @RequestBody OrderCreateDTO dto) {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        return Result.success(orderService.createOrder(userId, dto));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> getOrderDetail(@PathVariable Long id) {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        return Result.success(orderService.getOrderDetail(id, userId));
    }

    @Operation(summary = "用户订单列表")
    @GetMapping("/list")
    public Result<PageResult<OrderVO>> getUserOrderList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        return Result.success(orderService.getUserOrderList(userId, status, pageNum, pageSize));
    }

    @Operation(summary = "取消订单")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id, @RequestParam(required = false) String reason) {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        orderService.cancelOrder(id, userId, reason);
        return Result.success();
    }

    @Operation(summary = "确认收货")
    @PostMapping("/{id}/confirm")
    public Result<Void> confirmReceive(@PathVariable Long id) {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        orderService.confirmReceive(id, userId);
        return Result.success();
    }
}

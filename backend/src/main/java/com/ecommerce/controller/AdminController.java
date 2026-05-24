package com.ecommerce.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.entity.*;
import com.ecommerce.repository.UserMapper;
import com.ecommerce.repository.OrderMapper;
import com.ecommerce.repository.CsSessionMapper;
import com.ecommerce.repository.CsKnowledgeMapper;
import com.ecommerce.service.MerchantService;
import com.ecommerce.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 管理端控制器
 */
@Tag(name = "管理后台")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final MerchantService merchantService;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final CsSessionMapper csSessionMapper;

    @Operation(summary = "用户列表")
    @GetMapping("/users")
    public Result<PageResult<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(userService.getUserList(pageNum, pageSize, keyword));
    }

    @Operation(summary = "商家列表")
    @GetMapping("/merchants")
    public Result<PageResult<Merchant>> getMerchantList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        var page = merchantService.lambdaQuery()
                .eq(status != null, Merchant::getStatus, status)
                .orderByDesc(Merchant::getCreateTime)
                .page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize));
        return Result.success(new PageResult<>(page.getTotal(), page.getRecords(), pageNum, pageSize));
    }

    @Operation(summary = "审核商家")
    @PostMapping("/merchants/{id}/audit")
    public Result<Void> auditMerchant(@PathVariable Long id,
                                       @RequestParam Integer status,
                                       @RequestParam(required = false) String remark) {
        merchantService.audit(id, status, remark);
        return Result.success();
    }

    @Operation(summary = "禁用/启用用户")
    @PostMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.lambdaUpdate()
                .eq(User::getId, id)
                .set(User::getStatus, status)
                .update();
        return Result.success();
    }

    @Operation(summary = "仪表盘统计")
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboard() {
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        Map<String, Object> data = new HashMap<>();

        // 今日新增用户
        long todayUsers = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .between(User::getCreateTime, todayStart, todayEnd));
        data.put("todayUsers", todayUsers);

        // 今日订单数
        long todayOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .between(Order::getCreateTime, todayStart, todayEnd));
        data.put("todayOrders", todayOrders);

        // 今日销售额 (simplified - just count orders for now)
        long todaySalesOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .between(Order::getCreateTime, todayStart, todayEnd)
                .eq(Order::getStatus, 3));
        data.put("todaySales", todaySalesOrders);

        // 今日客服咨询量
        long todayCs = csSessionMapper.selectCount(new LambdaQueryWrapper<CsSession>()
                .between(CsSession::getCreateTime, todayStart, todayEnd));
        data.put("todayCs", todayCs);

        // 总用户数
        long totalUsers = userMapper.selectCount(null);
        data.put("totalUsers", totalUsers);

        // 总订单数
        long totalOrders = orderMapper.selectCount(null);
        data.put("totalOrders", totalOrders);

        // 待审核商家数
        long pendingMerchants = merchantService.count(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getStatus, 0));
        data.put("pendingMerchants", pendingMerchants);

        return Result.success(data);
    }

    @Operation(summary = "销售趋势(近7天)")
    @GetMapping("/sales-trend")
    public Result<Map<String, Object>> getSalesTrend() {
        Map<String, Object> data = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Long> salesAmount = new ArrayList<>();
        List<Long> orderCounts = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);

            dates.add(date.format(formatter));

            // 当日订单数
            long count = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .between(Order::getCreateTime, dayStart, dayEnd));
            orderCounts.add(count);

            // 当日完成订单数(作为销售额的替代)
            long completedCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .between(Order::getCreateTime, dayStart, dayEnd)
                    .eq(Order::getStatus, 3));
            salesAmount.add(completedCount * 100); // 模拟金额
        }

        data.put("dates", dates);
        data.put("salesAmount", salesAmount);
        data.put("orderCounts", orderCounts);

        return Result.success(data);
    }

    @Operation(summary = "订单列表")
    @GetMapping("/orders")
    public Result<PageResult<Order>> getOrderList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        var page = orderMapper.selectPage(
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize),
                wrapper);
        return Result.success(new PageResult<>(page.getTotal(), page.getRecords(), pageNum, pageSize));
    }
}

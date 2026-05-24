package com.ecommerce.controller;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.entity.WorkOrder;
import com.ecommerce.service.WorkOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 工单控制器
 */
@Tag(name = "工单管理")
@RestController
@RequestMapping("/work-order")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @Operation(summary = "创建工单")
    @PostMapping("/create")
    public Result<WorkOrder> createWorkOrder(@RequestBody WorkOrder workOrder) {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        workOrder.setUserId(userId);
        return Result.success(workOrderService.createWorkOrder(workOrder));
    }

    @Operation(summary = "工单详情")
    @GetMapping("/{id}")
    public Result<WorkOrder> getWorkOrder(@PathVariable Long id) {
        return Result.success(workOrderService.getById(id));
    }

    @Operation(summary = "用户工单列表")
    @GetMapping("/list")
    public Result<PageResult<WorkOrder>> getWorkOrderList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        return Result.success(workOrderService.getWorkOrderList(userId, status, pageNum, pageSize));
    }

    @Operation(summary = "处理工单")
    @PostMapping("/{id}/process")
    public Result<Void> processWorkOrder(@PathVariable Long id,
                                          @RequestParam Long assigneeId,
                                          @RequestParam String processNote) {
        workOrderService.processWorkOrder(id, assigneeId, processNote);
        return Result.success();
    }

    @Operation(summary = "关闭工单")
    @PostMapping("/{id}/close")
    public Result<Void> closeWorkOrder(@PathVariable Long id, @RequestParam String closeReason) {
        workOrderService.closeWorkOrder(id, closeReason);
        return Result.success();
    }
}

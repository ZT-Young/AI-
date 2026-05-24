package com.ecommerce.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.WorkOrder;
import com.ecommerce.entity.WorkOrderLog;
import com.ecommerce.repository.WorkOrderLogMapper;
import com.ecommerce.repository.WorkOrderMapper;
import com.ecommerce.service.WorkOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 工单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderServiceImpl extends ServiceImpl<WorkOrderMapper, WorkOrder> implements WorkOrderService {

    private final WorkOrderLogMapper workOrderLogMapper;
    private static final ConcurrentHashMap<String, Object> cache = new ConcurrentHashMap<>();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrder createWorkOrder(WorkOrder workOrder) {
        workOrder.setOrderNo(generateWorkOrderNo());
        workOrder.setStatus(0); // 待处理
        workOrder.setDeadline(LocalDateTime.now().plusHours(24)); // 24小时SLA
        save(workOrder);

        // 记录日志
        saveLog(workOrder.getId(), workOrder.getUserId(), 1, "创建工单", "创建工单: " + workOrder.getTitle());

        // 发送通知
        sendNotification(workOrder);

        return workOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processWorkOrder(Long workOrderId, Long assigneeId, String processNote) {
        WorkOrder workOrder = getById(workOrderId);
        if (workOrder == null) {
            return;
        }

        workOrder.setStatus(1); // 处理中
        workOrder.setAssigneeId(assigneeId);
        workOrder.setProcessNote(processNote);
        updateById(workOrder);

        saveLog(workOrderId, assigneeId, 2, "开始处理", processNote);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeWorkOrder(Long workOrderId, String closeReason) {
        WorkOrder workOrder = getById(workOrderId);
        if (workOrder == null) {
            return;
        }

        workOrder.setStatus(3); // 已关闭
        workOrder.setCloseReason(closeReason);
        updateById(workOrder);

        saveLog(workOrderId, workOrder.getAssigneeId(), 2, "关闭工单", closeReason);
    }

    @Override
    public PageResult<WorkOrder> getWorkOrderList(Long userId, Integer status, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(WorkOrder::getUserId, userId);
        }
        if (status != null) {
            wrapper.eq(WorkOrder::getStatus, status);
        }
        wrapper.orderByDesc(WorkOrder::getCreateTime);

        Page<WorkOrder> page = page(new Page<>(pageNum, pageSize), wrapper);
        return new PageResult<>(page.getTotal(), page.getRecords(), pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkSlaTimeout() {
        // 查询超时未处理的工单
        List<WorkOrder> timeoutOrders = lambdaQuery()
                .in(WorkOrder::getStatus, 0, 1)
                .lt(WorkOrder::getDeadline, LocalDateTime.now())
                .list();

        for (WorkOrder order : timeoutOrders) {
            // 升级优先级
            if (order.getPriority() < 4) {
                order.setPriority(order.getPriority() + 1);
                order.setDeadline(LocalDateTime.now().plusHours(12)); // 延长12小时
                updateById(order);

                saveLog(order.getId(), 0L, 3, "SLA超时", "工单超时，优先级已升级");

                log.warn("工单SLA超时: {}", order.getOrderNo());
            }
        }
    }

    private void saveLog(Long workOrderId, Long operatorId, Integer operatorType, String action, String content) {
        WorkOrderLog logEntry = new WorkOrderLog();
        logEntry.setWorkOrderId(workOrderId);
        logEntry.setOperatorId(operatorId);
        logEntry.setOperatorType(operatorType);
        logEntry.setAction(action);
        logEntry.setContent(content);
        workOrderLogMapper.insert(logEntry);
    }

    private void sendNotification(WorkOrder workOrder) {
        // 通知工单创建（日志记录，无需Redis pub/sub）
        log.info("工单通知: 工单ID={}, 订单号={}", workOrder.getId(), workOrder.getOrderNo());
    }

    private String generateWorkOrderNo() {
        return "WO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + IdUtil.getSnowflakeNextIdStr().substring(0, 6);
    }
}

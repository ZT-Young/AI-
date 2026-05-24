package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.entity.WorkOrder;

/**
 * 工单服务接口
 */
public interface WorkOrderService extends IService<WorkOrder> {

    /**
     * 创建工单
     */
    WorkOrder createWorkOrder(WorkOrder workOrder);

    /**
     * 处理工单
     */
    void processWorkOrder(Long workOrderId, Long assigneeId, String processNote);

    /**
     * 关闭工单
     */
    void closeWorkOrder(Long workOrderId, String closeReason);

    /**
     * 获取工单列表
     */
    PageResult<WorkOrder> getWorkOrderList(Long userId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * SLA超时预警检查
     */
    void checkSlaTimeout();
}

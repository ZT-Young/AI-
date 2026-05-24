package com.ecommerce.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.entity.WorkOrderLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工单流转记录Mapper
 */
@Mapper
public interface WorkOrderLogMapper extends BaseMapper<WorkOrderLog> {
}

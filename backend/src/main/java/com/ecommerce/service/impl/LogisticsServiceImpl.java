package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.Logistics;
import com.ecommerce.repository.LogisticsMapper;
import com.ecommerce.service.LogisticsService;
import org.springframework.stereotype.Service;

/**
 * 物流服务实现
 */
@Service
public class LogisticsServiceImpl extends ServiceImpl<LogisticsMapper, Logistics> implements LogisticsService {
}

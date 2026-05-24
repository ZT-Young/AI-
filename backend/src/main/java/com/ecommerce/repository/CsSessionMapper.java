package com.ecommerce.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.entity.CsSession;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客服会话Mapper
 */
@Mapper
public interface CsSessionMapper extends BaseMapper<CsSession> {
}

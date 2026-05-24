package com.ecommerce.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.entity.CsMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客服消息Mapper
 */
@Mapper
public interface CsMessageMapper extends BaseMapper<CsMessage> {
}

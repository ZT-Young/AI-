package com.ecommerce.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.entity.CsKnowledge;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客服知识库Mapper
 */
@Mapper
public interface CsKnowledgeMapper extends BaseMapper<CsKnowledge> {
}

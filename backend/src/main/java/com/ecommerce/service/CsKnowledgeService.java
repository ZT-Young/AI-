package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.entity.CsKnowledge;

import java.util.List;

/**
 * 客服知识库服务接口
 */
public interface CsKnowledgeService extends IService<CsKnowledge> {

    /**
     * 搜索知识库
     */
    List<CsKnowledge> searchKnowledge(String query);

    /**
     * 批量导入知识库
     */
    void batchImport(List<CsKnowledge> knowledgeList);

    /**
     * 标注问答效果
     */
    void markUseful(Long id, boolean useful);
}

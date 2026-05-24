package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.CsKnowledge;
import com.ecommerce.repository.CsKnowledgeMapper;
import com.ecommerce.service.CsKnowledgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 客服知识库服务实现
 */
@Service
@RequiredArgsConstructor
public class CsKnowledgeServiceImpl extends ServiceImpl<CsKnowledgeMapper, CsKnowledge> implements CsKnowledgeService {

    private static final ConcurrentHashMap<String, Object> cache = new ConcurrentHashMap<>();

    @Override
    public List<CsKnowledge> searchKnowledge(String query) {
        // 先从缓存中查找
        String cacheKey = "cs:knowledge:search:" + query.hashCode();
        List<CsKnowledge> cached = (List<CsKnowledge>) cache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 从数据库中模糊搜索
        LambdaQueryWrapper<CsKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CsKnowledge::getStatus, 1);
        wrapper.and(w -> w
                .like(CsKnowledge::getQuestion, query)
                .or()
                .like(CsKnowledge::getKeywords, query)
        );
        wrapper.orderByDesc(CsKnowledge::getHitCount);
        wrapper.last("LIMIT 5");

        List<CsKnowledge> result = list(wrapper);

        // 缓存结果
        if (!result.isEmpty()) {
            cache.put(cacheKey, result);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchImport(List<CsKnowledge> knowledgeList) {
        saveBatch(knowledgeList);
        // 清除相关缓存
        clearKnowledgeCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markUseful(Long id, boolean useful) {
        CsKnowledge knowledge = getById(id);
        if (knowledge != null) {
            if (useful) {
                knowledge.setUsefulCount(knowledge.getUsefulCount() + 1);
            }
            updateById(knowledge);
        }
    }

    private void clearKnowledgeCache() {
        // 清除知识库相关缓存
        cache.keySet().removeIf(key -> key.startsWith("cs:knowledge:"));
    }
}

package com.ecommerce.ai;

import com.ecommerce.entity.CsMessage;

import java.util.List;

/**
 * AI服务接口
 */
public interface AiService {

    /**
     * AI对话
     * @param sessionId 会话ID
     * @param userMessage 用户消息
     * @param history 历史消息
     * @return AI回复
     */
    String chat(Long sessionId, String userMessage, List<CsMessage> history);

    /**
     * 意图识别
     * @param message 用户消息
     * @return 意图类型
     */
    String detectIntent(String message);

    /**
     * 敏感词过滤
     * @param message 原始消息
     * @return 过滤后消息
     */
    String filterSensitiveWords(String message);

    /**
     * 生成会话摘要
     * @param messages 消息列表
     * @return 摘要
     */
    String generateSummary(List<CsMessage> messages);

    /**
     * 自动会话总结
     * @param sessionId 会话ID
     * @return 总结
     */
    String autoSummarize(Long sessionId);
}

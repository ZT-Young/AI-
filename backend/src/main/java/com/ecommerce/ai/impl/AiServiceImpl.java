package com.ecommerce.ai.impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ecommerce.ai.AiService;
import com.ecommerce.entity.CsKnowledge;
import com.ecommerce.entity.CsMessage;
import com.ecommerce.service.CsKnowledgeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * AI服务实现 - 支持豆包/通义千问大模型
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final CsKnowledgeService knowledgeService;
    private static final ConcurrentHashMap<String, Object> cache = new ConcurrentHashMap<>();
    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    @Value("${ai.doubao.enabled:true}")
    private boolean doubaoEnabled;

    @Value("${ai.doubao.api-key:}")
    private String doubaoApiKey;

    @Value("${ai.doubao.api-url:}")
    private String doubaoApiUrl;

    @Value("${ai.doubao.model-id:}")
    private String doubaoModelId;

    @Value("${ai.qwen.enabled:false}")
    private boolean qwenEnabled;

    @Value("${ai.qwen.api-key:}")
    private String qwenApiKey;

    @Value("${ai.qwen.api-url:}")
    private String qwenApiUrl;

    @Value("${ai.qwen.model-id:}")
    private String qwenModelId;

    // 敏感词列表
    private static final Set<String> SENSITIVE_WORDS = new HashSet<>(Arrays.asList(
            "赌博", "色情", "暴力", "毒品", "诈骗", "洗钱", "枪支", "弹药"
    ));

    // 意图关键词映射
    private static final Map<String, List<String>> INTENT_KEYWORDS = new HashMap<>() {{
        put("query_order", Arrays.asList("订单", "物流", "快递", "发货", "到哪了", "查询", "什么时候到", "几天到"));
        put("refund", Arrays.asList("退款", "退货", "退钱", "不要了", "取消订单", "退换"));
        put("product", Arrays.asList("商品", "价格", "库存", "有货", "尺码", "颜色", "大小", "材质"));
        put("coupon", Arrays.asList("优惠券", "折扣", "满减", "促销", "活动", "优惠", "便宜"));
        put("invoice", Arrays.asList("发票", "开票", "报销"));
        put("address", Arrays.asList("地址", "修改地址", "收货地址", "换地址"));
        put("complaint", Arrays.asList("投诉", "举报", "差评", "不满", "态度差"));
        put("human", Arrays.asList("人工", "客服", "转人工", "真人", "人工客服"));
    }};

    // 预设回复（本地知识库）
    private static final Map<String, String> PRESET_REPLIES = new HashMap<>() {{
        put("query_order", "您好！查询订单请按以下步骤操作：\n1. 进入[我的订单]页面\n2. 找到对应订单查看详情\n3. 如需查询物流，点击[查看物流]\n\n如您有订单号，也可以直接告诉我，我帮您查询。");
        put("refund", "您好！申请退款/退货请按以下步骤：\n1. 进入[我的订单]\n2. 找到需要退款的订单\n3. 点击[申请售后]\n4. 选择退款原因并提交\n\n我们会在1-3个工作日内处理您的申请。");
        put("product", "您好！关于商品咨询：\n1. 您可以在商品详情页查看价格、库存、规格等信息\n2. 如有疑问，可以直接告诉我商品名称，我帮您查询\n\n请问您想了解哪件商品的信息？");
        put("coupon", "您好！优惠券相关：\n1. 进入[领券中心]查看可用优惠券\n2. 部分优惠券需要满足条件才能使用\n3. 每张优惠券有使用有效期\n\n请问您想了解哪类优惠券？");
        put("invoice", "您好！开具发票请按以下步骤：\n1. 订单完成后，进入订单详情\n2. 点击[申请发票]\n3. 选择发票类型并填写信息\n\n我们支持电子发票，会发送到您的邮箱。");
        put("address", "您好！修改收货地址：\n1. 进入[我的]页面\n2. 点击[收货地址]\n3. 可以新增、编辑或删除地址\n\n如订单已发货，地址无法修改，请联系物流协商。");
        put("complaint", "您好！非常抱歉给您带来不好的体验。\n您的反馈我们非常重视，已记录您的投诉内容。\n我们会尽快安排专人处理，并在24小时内给您回复。\n\n请问还有什么可以帮助您的？");
        put("greeting", "您好！欢迎来到我们的电商平台，我是智能客服小智。请问有什么可以帮您的？");
        put("thanks", "不客气！如果还有其他问题，随时可以问我。祝您购物愉快！");
        put("bye", "感谢您的咨询，祝您生活愉快！如有需要，随时联系我们。");
    }};

    @Override
    public String chat(Long sessionId, String userMessage, List<CsMessage> history) {
        // 1. 敏感词过滤
        String filteredMessage = filterSensitiveWords(userMessage);
        if (!filteredMessage.equals(userMessage)) {
            return "抱歉，您的消息中包含敏感内容，请修改后重试。";
        }

        // 2. 意图识别
        String intent = detectIntent(userMessage);

        // 3. 转人工客服判断
        if ("human".equals(intent)) {
            return "TRANSFER_TO_HUMAN";
        }

        // 4. 优先使用本地预设回复
        String presetReply = getPresetReply(intent, userMessage);
        if (presetReply != null) {
            return presetReply;
        }

        // 5. RAG知识库检索
        try {
            String knowledgeContext = retrieveKnowledge(userMessage);
            if (knowledgeContext != null && !knowledgeContext.isEmpty()) {
                return generateKnowledgeReply(knowledgeContext, userMessage);
            }
        } catch (Exception e) {
            log.warn("知识库检索失败: ", e);
        }

        // 6. 调用大模型（如果配置了）
        try {
            String systemPrompt = buildSystemPrompt("", intent);
            String response = callLlmApi(systemPrompt, userMessage, history);
            return response;
        } catch (Exception e) {
            log.warn("AI大模型调用失败，使用默认回复: ", e);
            return getDefaultReply(intent);
        }
    }

    /**
     * 获取预设回复
     */
    private String getPresetReply(String intent, String userMessage) {
        // 检查问候语
        if (userMessage.matches(".*(?:你好|您好|hi|hello|嗨|在吗|在不在).*")) {
            return PRESET_REPLIES.get("greeting");
        }
        // 检查感谢
        if (userMessage.matches(".*(?:谢谢|感谢|多谢|thanks|thank you).*")) {
            return PRESET_REPLIES.get("thanks");
        }
        // 检查告别
        if (userMessage.matches(".*(?:再见|拜拜|bye|byebye|走了).*")) {
            return PRESET_REPLIES.get("bye");
        }
        // 检查意图预设回复
        return PRESET_REPLIES.get(intent);
    }

    /**
     * 基于知识库生成回复
     */
    private String generateKnowledgeReply(String knowledgeContext, String userMessage) {
        StringBuilder reply = new StringBuilder();
        reply.append("您好！根据您的问题，为您找到以下信息：\n\n");

        // 解析知识库内容
        String[] lines = knowledgeContext.split("\n");
        for (String line : lines) {
            if (line.startsWith("答案:")) {
                String answer = line.substring(3).trim();
                reply.append(answer).append("\n\n");
            }
        }

        reply.append("如果以上信息不能解决您的问题，请告诉我更详细的情况，或输入[转人工]联系人工客服。");
        return reply.toString();
    }

    /**
     * 获取默认回复
     */
    private String getDefaultReply(String intent) {
        switch (intent) {
            case "query_order":
                return "您好！请在我的订单中查看订单状态和物流信息。如有问题，请告诉我您的订单号。";
            case "refund":
                return "您好！请在订单详情页点击申请售后进行退款/退货操作。";
            case "product":
                return "您好！请问您想了解哪件商品的信息？可以告诉我商品名称或编号。";
            case "coupon":
                return "您好！请在领券中心查看可用优惠券。";
            case "invoice":
                return "您好！订单完成后可在订单详情页申请电子发票。";
            case "address":
                return "您好！请在我的收货地址中管理您的收货地址。";
            case "complaint":
                return "您好！非常抱歉给您带来不便，已记录您的反馈，我们会尽快处理。";
            default:
                return "您好！我是智能客服小智，请问有什么可以帮您的？\n\n您可以咨询：\n- 商品信息\n- 订单查询\n- 退款退货\n- 优惠券\n- 发票开具\n\n如需人工客服，请输入转人工。";
        }
    }

    @Override
    public String detectIntent(String message) {
        for (Map.Entry<String, List<String>> entry : INTENT_KEYWORDS.entrySet()) {
            for (String keyword : entry.getValue()) {
                if (message.contains(keyword)) {
                    return entry.getKey();
                }
            }
        }
        return "general";
    }

    @Override
    public String filterSensitiveWords(String message) {
        String filtered = message;
        for (String word : SENSITIVE_WORDS) {
            if (filtered.contains(word)) {
                filtered = filtered.replace(word, "***");
            }
        }
        return filtered;
    }

    @Override
    public String generateSummary(List<CsMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return "";
        }

        StringBuilder conversation = new StringBuilder();
        for (CsMessage msg : messages) {
            String sender = msg.getSenderType() == 1 ? "用户" : (msg.getSenderType() == 2 ? "AI客服" : "人工客服");
            conversation.append(sender).append(": ").append(msg.getContent()).append("\n");
        }

        try {
            String prompt = "请用一句话总结以下客服对话的主要内容和结果：\n" + conversation;
            return callLlmApi("你是一个对话摘要助手，请简洁地总结对话内容。", prompt, new ArrayList<>());
        } catch (Exception e) {
            log.error("生成摘要失败: ", e);
            return "对话摘要生成失败";
        }
    }

    @Override
    public String autoSummarize(Long sessionId) {
        // 从缓存或数据库获取会话消息
        String cacheKey = "cs:session:messages:" + sessionId;
        List<CsMessage> messages = (List<CsMessage>) cache.get(cacheKey);
        if (messages == null || messages.isEmpty()) {
            return "";
        }
        return generateSummary(messages);
    }

    /**
     * RAG知识库检索
     */
    private String retrieveKnowledge(String query) {
        // 从知识库中检索相关问答
        List<CsKnowledge> knowledgeList = knowledgeService.searchKnowledge(query);

        if (knowledgeList.isEmpty()) {
            return "";
        }

        StringBuilder context = new StringBuilder();
        context.append("以下是相关知识库内容，请参考回答用户问题：\n\n");
        for (CsKnowledge knowledge : knowledgeList) {
            context.append("问题: ").append(knowledge.getQuestion()).append("\n");
            context.append("答案: ").append(knowledge.getAnswer()).append("\n\n");

            // 更新命中次数
            knowledge.setHitCount(knowledge.getHitCount() + 1);
            knowledgeService.updateById(knowledge);
        }

        return context.toString();
    }

    /**
     * 构建系统Prompt
     */
    private String buildSystemPrompt(String knowledgeContext, String intent) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的电商智能客服助手，名叫小智。你的职责是帮助用户解答购物相关问题。\n\n");
        prompt.append("## 角色设定\n");
        prompt.append("- 你是平台的官方客服，态度友好、专业、耐心\n");
        prompt.append("- 回答要简洁明了，避免过长的回复\n");
        prompt.append("- 如果无法确定答案，建议用户联系人工客服\n");
        prompt.append("- 涉及用户隐私信息时，提醒用户注意信息安全\n\n");

        prompt.append("## 能力范围\n");
        prompt.append("- 商品咨询：价格、库存、规格、活动等\n");
        prompt.append("- 订单服务：查询订单、物流跟踪、取消订单等\n");
        prompt.append("- 售后服务：退款、退货、换货申请\n");
        prompt.append("- 账户服务：地址管理、发票开具、优惠券等\n");
        prompt.append("- 投诉建议：记录并转交处理\n\n");

        if (knowledgeContext != null && !knowledgeContext.isEmpty()) {
            prompt.append("## 知识库参考\n");
            prompt.append(knowledgeContext).append("\n");
        }

        // 根据意图添加特定指令
        prompt.append("## 当前意图: ").append(intent).append("\n");
        switch (intent) {
            case "query_order" -> prompt.append("用户想要查询订单，请引导用户提供订单号或在订单页面查看。\n");
            case "refund" -> prompt.append("用户想要退款/退货，请引导用户在订单详情页申请售后。\n");
            case "product" -> prompt.append("用户咨询商品信息，请根据知识库回答或建议查看商品详情页。\n");
            case "coupon" -> prompt.append("用户咨询优惠券相关，请告知领券中心或当前活动信息。\n");
            case "invoice" -> prompt.append("用户需要开发票，请引导在订单完成后申请电子发票。\n");
            case "address" -> prompt.append("用户需要修改地址，请引导在收货地址管理中修改。\n");
            case "complaint" -> prompt.append("用户要投诉，请认真记录并表示会转交相关部门处理。\n");
        }

        prompt.append("\n请根据以上信息，用友好专业的语气回答用户问题。");

        return prompt.toString();
    }

    /**
     * 调用大模型API
     */
    private String callLlmApi(String systemPrompt, String userMessage, List<CsMessage> history) throws IOException {
        if (doubaoEnabled) {
            return callDoubaoApi(systemPrompt, userMessage, history);
        } else if (qwenEnabled) {
            return callQwenApi(systemPrompt, userMessage, history);
        }
        throw new RuntimeException("未配置AI大模型");
    }

    /**
     * 调用豆包API
     */
    private String callDoubaoApi(String systemPrompt, String userMessage, List<CsMessage> history) throws IOException {
        JSONArray messages = new JSONArray();

        // 系统提示
        JSONObject systemMsg = new JSONObject();
        systemMsg.set("role", "system");
        systemMsg.set("content", systemPrompt);
        messages.add(systemMsg);

        // 历史消息
        if (history != null) {
            for (CsMessage msg : history) {
                JSONObject msgObj = new JSONObject();
                msgObj.set("role", msg.getSenderType() == 1 ? "user" : "assistant");
                msgObj.set("content", msg.getContent());
                messages.add(msgObj);
            }
        }

        // 当前用户消息
        JSONObject userMsg = new JSONObject();
        userMsg.set("role", "user");
        userMsg.set("content", userMessage);
        messages.add(userMsg);

        // 构建请求
        JSONObject requestBody = new JSONObject();
        requestBody.set("model", doubaoModelId);
        requestBody.set("messages", messages);
        requestBody.set("temperature", 0.7);
        requestBody.set("max_tokens", 1000);

        Request request = new Request.Builder()
                .url(doubaoApiUrl)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + doubaoApiKey)
                .post(RequestBody.create(
                        requestBody.toString(),
                        MediaType.parse("application/json")
                ))
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new RuntimeException("API调用失败: " + response.code());
            }

            String responseBody = response.body().string();
            JSONObject result = JSONUtil.parseObj(responseBody);
            return result.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getStr("content");
        }
    }

    /**
     * 调用通义千问API
     */
    private String callQwenApi(String systemPrompt, String userMessage, List<CsMessage> history) throws IOException {
        JSONObject input = new JSONObject();

        JSONArray messages = new JSONArray();

        // 系统提示
        JSONObject systemMsg = new JSONObject();
        systemMsg.set("role", "system");
        systemMsg.set("content", systemPrompt);
        messages.add(systemMsg);

        // 历史消息
        if (history != null) {
            for (CsMessage msg : history) {
                JSONObject msgObj = new JSONObject();
                msgObj.set("role", msg.getSenderType() == 1 ? "user" : "assistant");
                msgObj.set("content", msg.getContent());
                messages.add(msgObj);
            }
        }

        // 当前用户消息
        JSONObject userMsg = new JSONObject();
        userMsg.set("role", "user");
        userMsg.set("content", userMessage);
        messages.add(userMsg);

        input.set("messages", messages);

        JSONObject requestBody = new JSONObject();
        requestBody.set("model", qwenModelId);
        requestBody.set("input", input);
        requestBody.set("parameters", new JSONObject()
                .set("temperature", 0.7)
                .set("max_tokens", 1000));

        Request request = new Request.Builder()
                .url(qwenApiUrl)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + qwenApiKey)
                .post(RequestBody.create(
                        requestBody.toString(),
                        MediaType.parse("application/json")
                ))
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new RuntimeException("API调用失败: " + response.code());
            }

            String responseBody = response.body().string();
            JSONObject result = JSONUtil.parseObj(responseBody);
            return result.getJSONObject("output")
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getStr("content");
        }
    }
}

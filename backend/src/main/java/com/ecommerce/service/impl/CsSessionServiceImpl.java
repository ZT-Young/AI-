package com.ecommerce.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.ai.AiService;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.CsMessageDTO;
import com.ecommerce.entity.CsMessage;
import com.ecommerce.entity.CsSession;
import com.ecommerce.entity.User;
import com.ecommerce.repository.CsMessageMapper;
import com.ecommerce.repository.CsSessionMapper;
import com.ecommerce.service.CsSessionService;
import com.ecommerce.service.UserService;
import com.ecommerce.vo.CsMessageVO;
import com.ecommerce.vo.CsSessionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 客服会话服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CsSessionServiceImpl extends ServiceImpl<CsSessionMapper, CsSession> implements CsSessionService {

    private final CsMessageMapper messageMapper;
    private final AiService aiService;
    private final UserService userService;
    private static final ConcurrentHashMap<String, Object> cache = new ConcurrentHashMap<>();
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CsSessionVO createSession(Long userId, Long merchantId, String source, String orderNo) {
        // 检查是否有进行中的会话
        CsSession existSession = lambdaQuery()
                .eq(CsSession::getUserId, userId)
                .eq(CsSession::getStatus, 0)
                .eq(merchantId != null, CsSession::getMerchantId, merchantId)
                .one();

        if (existSession != null) {
            return getSessionDetail(existSession.getId());
        }

        // 创建新会话
        CsSession session = new CsSession();
        session.setSessionNo(generateSessionNo());
        session.setUserId(userId);
        session.setMerchantId(merchantId);
        session.setType(1); // 默认机器人接待
        session.setStatus(0);
        session.setSource(source);
        session.setOrderNo(orderNo);
        session.setStartTime(LocalDateTime.now());
        save(session);

        // 发送欢迎消息
        CsMessage welcomeMsg = new CsMessage();
        welcomeMsg.setSessionId(session.getId());
        welcomeMsg.setSenderType(2); // 机器人
        welcomeMsg.setContent("您好！我是智能客服小智，很高兴为您服务。请问有什么可以帮您？");
        welcomeMsg.setContentType(1);
        welcomeMsg.setIsRead(0);
        messageMapper.insert(welcomeMsg);

        // 缓存会话消息
        cacheMessage(session.getId(), welcomeMsg);

        return getSessionDetail(session.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CsMessageVO sendMessage(Long sessionId, Long userId, CsMessageDTO dto) {
        CsSession session = getById(sessionId);
        if (session == null) {
            throw new RuntimeException("会话不存在");
        }
        if (session.getStatus() == 1) {
            throw new RuntimeException("会话已结束");
        }

        // 保存用户消息
        CsMessage userMsg = new CsMessage();
        userMsg.setSessionId(sessionId);
        userMsg.setSenderType(1); // 用户
        userMsg.setSenderId(userId);
        userMsg.setContent(dto.getContent());
        userMsg.setContentType(dto.getContentType());
        userMsg.setIsRead(0);
        messageMapper.insert(userMsg);

        // 缓存消息
        cacheMessage(sessionId, userMsg);

        // 推送消息给客服(如果是人工会话)
        if (session.getType() == 2 && session.getStaffId() != null) {
            messagingTemplate.convertAndSendToUser(
                    session.getStaffId().toString(),
                    "/queue/messages",
                    convertToVO(userMsg)
            );
        }

        // 如果是机器人会话，调用AI回复
        if (session.getType() == 1) {
            processAiReply(session, userMsg);
        }

        return convertToVO(userMsg);
    }

    /**
     * 处理AI回复
     */
    private void processAiReply(CsSession session, CsMessage userMsg) {
        try {
            // 获取历史消息
            List<CsMessage> history = getCachedMessages(session.getId());

            // 调用AI
            String aiReply = aiService.chat(session.getId(), userMsg.getContent(), history);

            // 判断是否需要转人工
            if ("TRANSFER_TO_HUMAN".equals(aiReply)) {
                // 发送转人工提示
                CsMessage systemMsg = new CsMessage();
                systemMsg.setSessionId(session.getId());
                systemMsg.setSenderType(5); // 系统消息
                systemMsg.setContent("正在为您转接人工客服，请稍候...");
                systemMsg.setContentType(5);
                messageMapper.insert(systemMsg);

                // 标记需要转人工
                session.setType(2); // 转为人工会话
                updateById(session);

                // 通知客服有新会话
                notifyStaff(session);
                return;
            }

            // 保存AI回复
            CsMessage aiMsg = new CsMessage();
            aiMsg.setSessionId(session.getId());
            aiMsg.setSenderType(2); // 机器人
            aiMsg.setContent(aiReply);
            aiMsg.setContentType(1);
            aiMsg.setIsRead(0);
            messageMapper.insert(aiMsg);

            // 缓存消息
            cacheMessage(session.getId(), aiMsg);

        } catch (Exception e) {
            log.error("AI回复失败: ", e);

            // 发送默认回复
            CsMessage errorMsg = new CsMessage();
            errorMsg.setSessionId(session.getId());
            errorMsg.setSenderType(2);
            errorMsg.setContent("您好！请问有什么可以帮您的？");
            errorMsg.setContentType(1);
            errorMsg.setIsRead(0);
            messageMapper.insert(errorMsg);
        }
    }

    @Override
    public CsSessionVO getSessionDetail(Long sessionId) {
        CsSession session = getById(sessionId);
        if (session == null) {
            return null;
        }

        CsSessionVO vo = BeanUtil.copyProperties(session, CsSessionVO.class);

        // 用户信息
        User user = userService.getById(session.getUserId());
        if (user != null) {
            vo.setUserName(user.getNickname());
            vo.setUserAvatar(user.getAvatar());
        }

        // 消息列表
        List<CsMessage> messages = messageMapper.selectList(
                new LambdaQueryWrapper<CsMessage>()
                        .eq(CsMessage::getSessionId, sessionId)
                        .orderByAsc(CsMessage::getCreateTime)
        );
        vo.setMessages(messages.stream().map(this::convertToVO).collect(Collectors.toList()));

        // 未读消息数
        Long unreadCount = messageMapper.selectCount(
                new LambdaQueryWrapper<CsMessage>()
                        .eq(CsMessage::getSessionId, sessionId)
                        .eq(CsMessage::getIsRead, 0)
                        .ne(CsMessage::getSenderType, 1)
        );
        vo.setUnreadCount(unreadCount.intValue());

        return vo;
    }

    @Override
    public List<CsSessionVO> getUserSessions(Long userId) {
        List<CsSession> sessions = lambdaQuery()
                .eq(CsSession::getUserId, userId)
                .orderByDesc(CsSession::getUpdateTime)
                .list();

        return sessions.stream()
                .map(session -> getSessionDetail(session.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public PageResult<CsSessionVO> getStaffSessions(Long staffId, Integer status, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<CsSession> wrapper = new LambdaQueryWrapper<>();
        if (staffId != null) {
            wrapper.eq(CsSession::getStaffId, staffId);
        }
        if (status != null) {
            wrapper.eq(CsSession::getStatus, status);
        }
        wrapper.orderByDesc(CsSession::getUpdateTime);

        Page<CsSession> page = page(new Page<>(pageNum, pageSize), wrapper);
        List<CsSessionVO> voList = page.getRecords().stream()
                .map(session -> getSessionDetail(session.getId()))
                .collect(Collectors.toList());

        return new PageResult<>(page.getTotal(), voList, pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endSession(Long sessionId, Integer satisfaction) {
        CsSession session = getById(sessionId);
        if (session == null) {
            return;
        }

        session.setStatus(1);
        session.setEndTime(LocalDateTime.now());
        session.setSatisfaction(satisfaction);

        // 生成会话摘要
        String summary = aiService.autoSummarize(sessionId);
        session.setSummary(summary);

        updateById(session);

        // 发送结束消息
        CsMessage endMsg = new CsMessage();
        endMsg.setSessionId(sessionId);
        endMsg.setSenderType(5);
        endMsg.setContent("会话已结束，感谢您的咨询。");
        endMsg.setContentType(5);
        messageMapper.insert(endMsg);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CsSessionVO transferToHuman(Long sessionId, Long staffId) {
        CsSession session = getById(sessionId);
        if (session == null) {
            return null;
        }

        session.setType(2);
        session.setStaffId(staffId);
        updateById(session);

        // 发送转接消息
        CsMessage transferMsg = new CsMessage();
        transferMsg.setSessionId(sessionId);
        transferMsg.setSenderType(5);
        transferMsg.setContent("已为您转接人工客服。");
        transferMsg.setContentType(5);
        messageMapper.insert(transferMsg);

        return getSessionDetail(sessionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CsMessageVO staffSendMessage(Long sessionId, Long staffId, CsMessageDTO dto) {
        CsSession session = getById(sessionId);
        if (session == null || !session.getStaffId().equals(staffId)) {
            throw new RuntimeException("会话不存在或无权限");
        }

        CsMessage message = new CsMessage();
        message.setSessionId(sessionId);
        message.setSenderType(3); // 人工客服
        message.setSenderId(staffId);
        message.setContent(dto.getContent());
        message.setContentType(dto.getContentType());
        message.setIsRead(0);
        messageMapper.insert(message);

        // 推送消息给用户
        messagingTemplate.convertAndSendToUser(
                session.getUserId().toString(),
                "/queue/messages",
                convertToVO(message)
        );

        return convertToVO(message);
    }

    /**
     * 通知客服有新会话
     */
    private void notifyStaff(CsSession session) {
        // 通过WebSocket通知客服
        messagingTemplate.convertAndSend("/topic/new-session", session.getId());
    }

    /**
     * 缓存消息
     */
    private void cacheMessage(Long sessionId, CsMessage message) {
        String cacheKey = "cs:session:messages:" + sessionId;
        List<CsMessage> messages = getCachedMessages(sessionId);
        messages.add(message);
        // 只保留最近20条
        if (messages.size() > 20) {
            messages = new ArrayList<>(messages.subList(messages.size() - 20, messages.size()));
        }
        cache.put(cacheKey, messages);
    }

    /**
     * 获取缓存的消息
     */
    private List<CsMessage> getCachedMessages(Long sessionId) {
        String cacheKey = "cs:session:messages:" + sessionId;
        List<CsMessage> messages = (List<CsMessage>) cache.get(cacheKey);
        if (messages == null) {
            messages = new ArrayList<>();
        }
        return messages;
    }

    private CsMessageVO convertToVO(CsMessage message) {
        CsMessageVO vo = BeanUtil.copyProperties(message, CsMessageVO.class);
        if (message.getSenderId() != null) {
            User user = userService.getById(message.getSenderId());
            if (user != null) {
                vo.setSenderName(user.getNickname());
                vo.setSenderAvatar(user.getAvatar());
            }
        }
        return vo;
    }

    private String generateSessionNo() {
        return "CS" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + IdUtil.getSnowflakeNextIdStr().substring(0, 6);
    }
}

package com.ecommerce.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.CsMessageDTO;
import com.ecommerce.entity.CsSession;
import com.ecommerce.vo.CsMessageVO;
import com.ecommerce.vo.CsSessionVO;

import java.util.List;

/**
 * 客服会话服务接口
 */
public interface CsSessionService extends IService<CsSession> {

    /**
     * 创建会话(用户端)
     */
    CsSessionVO createSession(Long userId, Long merchantId, String source, String orderNo);

    /**
     * 发送消息
     */
    CsMessageVO sendMessage(Long sessionId, Long userId, CsMessageDTO dto);

    /**
     * 获取会话详情
     */
    CsSessionVO getSessionDetail(Long sessionId);

    /**
     * 用户会话列表
     */
    List<CsSessionVO> getUserSessions(Long userId);

    /**
     * 客服会话列表
     */
    PageResult<CsSessionVO> getStaffSessions(Long staffId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 结束会话
     */
    void endSession(Long sessionId, Integer satisfaction);

    /**
     * 转接人工
     */
    CsSessionVO transferToHuman(Long sessionId, Long staffId);

    /**
     * 客服发送消息
     */
    CsMessageVO staffSendMessage(Long sessionId, Long staffId, CsMessageDTO dto);
}

package com.ecommerce.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.entity.CsQuickReply;
import com.ecommerce.repository.CsQuickReplyMapper;
import com.ecommerce.service.CsQuickReplyService;
import org.springframework.stereotype.Service;

/**
 * 快捷回复服务实现
 */
@Service
public class CsQuickReplyServiceImpl extends ServiceImpl<CsQuickReplyMapper, CsQuickReply> implements CsQuickReplyService {
}

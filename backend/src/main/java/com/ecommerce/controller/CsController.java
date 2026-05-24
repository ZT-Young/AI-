package com.ecommerce.controller;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.CsMessageDTO;
import com.ecommerce.service.CsSessionService;
import com.ecommerce.vo.CsMessageVO;
import com.ecommerce.vo.CsSessionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客服控制器
 */
@Tag(name = "客服系统")
@RestController
@RequestMapping("/cs")
@RequiredArgsConstructor
public class CsController {

    private final CsSessionService sessionService;

    @Operation(summary = "创建会话")
    @PostMapping("/session/create")
    public Result<CsSessionVO> createSession(
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String orderNo) {
        Long userId = 0L;
        try {
            userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        } catch (Exception e) {
            userId = System.currentTimeMillis() % 100000;
        }
        return Result.success(sessionService.createSession(userId, merchantId, source, orderNo));
    }

    @Operation(summary = "发送消息")
    @PostMapping("/message/send")
    public Result<CsMessageVO> sendMessage(@Valid @RequestBody CsMessageDTO dto) {
        Long userId = 0L;
        try {
            userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        } catch (Exception e) {
            userId = System.currentTimeMillis() % 100000;
        }
        return Result.success(sessionService.sendMessage(dto.getSessionId(), userId, dto));
    }

    @Operation(summary = "会话详情")
    @GetMapping("/session/{id}")
    public Result<CsSessionVO> getSessionDetail(@PathVariable Long id) {
        return Result.success(sessionService.getSessionDetail(id));
    }

    @Operation(summary = "用户会话列表")
    @GetMapping("/sessions")
    public Result<List<CsSessionVO>> getUserSessions() {
        Long userId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        return Result.success(sessionService.getUserSessions(userId));
    }

    @Operation(summary = "结束会话")
    @PostMapping("/session/{id}/end")
    public Result<Void> endSession(@PathVariable Long id,
                                    @RequestParam(required = false) Integer satisfaction) {
        sessionService.endSession(id, satisfaction);
        return Result.success();
    }
}

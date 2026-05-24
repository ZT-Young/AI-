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
 * 客服工作台控制器
 */
@Tag(name = "客服工作台")
@RestController
@RequestMapping("/cs/staff")
@RequiredArgsConstructor
public class CsStaffController {

    private final CsSessionService sessionService;

    @Operation(summary = "客服会话列表")
    @GetMapping("/sessions")
    public Result<PageResult<CsSessionVO>> getStaffSessions(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long staffId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        return Result.success(sessionService.getStaffSessions(staffId, status, pageNum, pageSize));
    }

    @Operation(summary = "客服发送消息")
    @PostMapping("/message/send")
    public Result<CsMessageVO> staffSendMessage(@Valid @RequestBody CsMessageDTO dto) {
        Long staffId = Long.parseLong(cn.dev33.satoken.stp.StpUtil.getLoginId().toString());
        return Result.success(sessionService.staffSendMessage(dto.getSessionId(), staffId, dto));
    }

    @Operation(summary = "转接会话")
    @PostMapping("/session/{id}/transfer")
    public Result<CsSessionVO> transferSession(@PathVariable Long id, @RequestParam Long toStaffId) {
        return Result.success(sessionService.transferToHuman(id, toStaffId));
    }

    @Operation(summary = "结束会话")
    @PostMapping("/session/{id}/end")
    public Result<Void> endSession(@PathVariable Long id) {
        sessionService.endSession(id, null);
        return Result.success();
    }
}

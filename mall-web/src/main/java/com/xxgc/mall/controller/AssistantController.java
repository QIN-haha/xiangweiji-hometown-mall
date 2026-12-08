package com.xxgc.mall.controller;

import com.xxgc.mall.common.ApiResponse;
import com.xxgc.mall.domain.dto.AssistantChatDTO;
import com.xxgc.mall.domain.regional.AssistantAnswer;
import com.xxgc.mall.service.RegionalAssistantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 悬浮乡味助手的公开问答接口。
 *
 * @author 秦建业
 */
@Tag(name = "乡味小助手")
@Validated
@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    @Resource
    private RegionalAssistantService assistantService;

    @Operation(summary = "结合省份风物与高德餐厅进行智能问答")
    @PostMapping("/chat")
    public ApiResponse<AssistantAnswer> chat(@Valid @RequestBody AssistantChatDTO dto) {
        return ApiResponse.ok(assistantService.chat(dto.getProvince(), dto.getMessage()));
    }

    @Operation(summary = "流式返回乡味助手回答，首个片段快速到达")
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@Valid @RequestBody AssistantChatDTO dto) {
        return assistantService.chatStream(dto.getProvince(), dto.getMessage());
    }
}

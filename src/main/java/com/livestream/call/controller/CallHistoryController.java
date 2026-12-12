package com.livestream.call.controller;

import com.livestream.call.dto.response.CallHistoryResponse;
import com.livestream.call.service.CallHistoryService;
import com.livestream.common.response.ApiResponse;
import com.livestream.common.utils.PaginationUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}call-history")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CallHistoryController {

    CallHistoryService callHistoryService;

    @GetMapping("/my")
    ApiResponse<List<CallHistoryResponse>> getMyCallHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        Page<CallHistoryResponse> pageData = callHistoryService.getMyCallHistory(page, limit);
        return ApiResponse.<List<CallHistoryResponse>>builder()
                .result(pageData.getContent())
                .page(PaginationUtil.buildPageCustom(pageData, page))
                .build();
    }

    @GetMapping("/chat/{chatId}")
    ApiResponse<List<CallHistoryResponse>> getCallHistoryByChat(
            @PathVariable int chatId,
            @RequestParam(defaultValue = "0") int chatType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        Page<CallHistoryResponse> pageData = callHistoryService.getCallHistoryByChat(chatId, chatType, page, limit);
        return ApiResponse.<List<CallHistoryResponse>>builder()
                .result(pageData.getContent())
                .page(PaginationUtil.buildPageCustom(pageData, page))
                .build();
    }

    @GetMapping("/active")
    ApiResponse<CallHistoryResponse> getActiveCall(
            @RequestParam int chatId,
            @RequestParam(defaultValue = "1") int chatType) {
        return ApiResponse.<CallHistoryResponse>builder()
                .result(callHistoryService.getActiveCall(chatId, chatType))
                .build();
    }
}

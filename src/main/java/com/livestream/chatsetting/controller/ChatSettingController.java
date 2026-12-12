package com.livestream.chatsetting.controller;

import com.livestream.chatsetting.dto.ChatSettingRequest;
import com.livestream.chatsetting.dto.ChatSettingResponse;
import com.livestream.chatsetting.service.ChatSettingService;
import com.livestream.common.response.ApiResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${api.prefix}chat-settings")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatSettingController {
    ChatSettingService chatSettingService;

    @GetMapping
    ApiResponse<ChatSettingResponse> get(@RequestParam long chatId, @RequestParam int chatType) {
        return ApiResponse.<ChatSettingResponse>builder().result(chatSettingService.get(chatId, chatType)).build();
    }

    @PutMapping
    ApiResponse<ChatSettingResponse> upsert(@RequestBody ChatSettingRequest request) {
        return ApiResponse.<ChatSettingResponse>builder().result(chatSettingService.upsert(request)).build();
    }
}

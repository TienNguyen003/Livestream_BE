package com.livestream.chatfile.controller;

import com.livestream.chatfile.dto.request.ChatFilesRequest;
import com.livestream.chatfile.dto.response.ChatFilesResponse;
import com.livestream.chatfile.service.ChatFilesService;
import com.livestream.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}chat-file")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatFilesController {
    ChatFilesService chatService;

    @PostMapping
    ApiResponse<ChatFilesResponse> create(@RequestBody @Valid ChatFilesRequest request) {
        return ApiResponse.<ChatFilesResponse>builder()
                .result(chatService.create(request))
                .build();
    }

    @GetMapping("/get")
    ApiResponse<List<ChatFilesResponse>> getAll(@RequestParam int status) {
        return ApiResponse.<List<ChatFilesResponse>>builder()
                .result(chatService.getAll(status))
                .build();
    }

    @GetMapping("/by")
    ApiResponse<List<ChatFilesResponse>> getBy(@RequestParam long chatId, @RequestParam int status) {
        return ApiResponse.<List<ChatFilesResponse>>builder()
                .result(chatService.get(chatId, status))
                .build();
    }

    @PutMapping()
    ApiResponse<ChatFilesResponse> update(@RequestBody @Valid ChatFilesRequest request, @RequestParam int id) {
        return ApiResponse.<ChatFilesResponse>builder()
                .result(chatService.update(request, id))
                .build();
    }

    @DeleteMapping
    ApiResponse<String> delete(@RequestParam(name = "id", required = false) int id) {
        chatService.delete(id);
        return ApiResponse.<String>builder()
                .result("File has been deleted")
                .build();
    }
}

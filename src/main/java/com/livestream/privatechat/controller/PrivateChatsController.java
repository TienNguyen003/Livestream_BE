package com.livestream.privatechat.controller;

import com.livestream.common.response.ApiResponse;
import com.livestream.privatechat.dto.request.PrivateChatsRequest;
import com.livestream.privatechat.dto.response.PrivateChatsResponse;
import com.livestream.privatechat.service.PrivateChatsService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}chat-private")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PrivateChatsController {
    PrivateChatsService chatService;

    @PostMapping
    ApiResponse<PrivateChatsResponse> create(@RequestBody @Valid PrivateChatsRequest request) {
        return ApiResponse.<PrivateChatsResponse>builder()
                .result(chatService.create(request))
                .build();
    }

    @GetMapping("/get")
    ApiResponse<PrivateChatsResponse> getAll(@RequestParam long chatId) {
        return ApiResponse.<PrivateChatsResponse>builder()
                .result(chatService.getByChatId((int) chatId))
                .build();
    }

    @GetMapping("/by")
    ApiResponse<List<PrivateChatsResponse>> getBy(@RequestParam(required = false) Integer status,
            @RequestParam("idUser") int idUser) {
        return ApiResponse.<List<PrivateChatsResponse>>builder()
                .result(chatService.get(idUser, status))
                .build();
    }

    @PutMapping()
    ApiResponse<PrivateChatsResponse> update(@RequestBody @Valid PrivateChatsRequest request, @RequestParam int id) {
        return ApiResponse.<PrivateChatsResponse>builder()
                .result(chatService.update(request, id))
                .build();
    }

    @DeleteMapping
    ApiResponse<String> delete(@RequestParam(name = "id", required = false) int id) {
        chatService.delete(id);
        return ApiResponse.<String>builder()
                .result("Private chat has been deleted")
                .build();
    }
}

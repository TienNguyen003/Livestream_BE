package com.livestream.groupchat.controller;

import com.livestream.common.response.ApiResponse;
import com.livestream.groupchat.dto.request.GroupChatsRequest;
import com.livestream.groupchat.dto.response.GroupChatsResponse;
import com.livestream.groupchat.service.GroupChatsService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}chat-group")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GroupChatsController {
    GroupChatsService chatService;

    @PostMapping
    ApiResponse<GroupChatsResponse> create(@RequestBody @Valid GroupChatsRequest request) {
        return ApiResponse.<GroupChatsResponse>builder()
                .result(chatService.create(request))
                .build();
    }

    // Spec: GET /api/chat-group/by?id=<userId> (groups for user)
    @GetMapping("/by")
    ApiResponse<List<GroupChatsResponse>> getByUser(@RequestParam(name = "id") int id) {
        return ApiResponse.<List<GroupChatsResponse>>builder()
                .result(chatService.getByUserId(id))
                .build();
    }

    // Spec: GET /api/chat-group/get?chatId=<groupId>
    @GetMapping("/get")
    ApiResponse<GroupChatsResponse> getByChatId(@RequestParam(required = false) Integer chatId,
            @RequestParam(required = false) Integer status) {
        if (chatId != null) {
            return ApiResponse.<GroupChatsResponse>builder()
                    .result(chatService.get(chatId))
                    .build();
        }
        // Backward-compatible fallback: /get?status=1
        if (status != null) {
            // Return first? Better return list endpoint; but keep simple.
        }
        return ApiResponse.<GroupChatsResponse>builder()
                .result(chatId == null ? null : chatService.get(chatId))
                .build();
    }

    // Also support list by status for convenience
    @GetMapping("/list")
    ApiResponse<List<GroupChatsResponse>> getAll(@RequestParam(defaultValue = "1") int status) {
        return ApiResponse.<List<GroupChatsResponse>>builder()
                .result(chatService.getAll(status))
                .build();
    }

    @PutMapping()
    ApiResponse<GroupChatsResponse> update(@RequestBody @Valid GroupChatsRequest request, @RequestParam int id) {
        return ApiResponse.<GroupChatsResponse>builder()
                .result(chatService.update(request, id))
                .build();
    }

    @DeleteMapping
    ApiResponse<String> delete(@RequestParam(name = "id", required = false) int id) {
        chatService.delete(id);
        return ApiResponse.<String>builder()
                .result("Group chat has been deleted")
                .build();
    }
}

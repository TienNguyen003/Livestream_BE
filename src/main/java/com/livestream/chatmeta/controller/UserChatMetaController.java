package com.livestream.chatmeta.controller;

import com.livestream.chatmeta.dto.request.UserChatMetaRequest;
import com.livestream.chatmeta.dto.response.UserChatMetaResponse;
import com.livestream.chatmeta.service.UserChatMetaService;
import com.livestream.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}chat-meta")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserChatMetaController {
    UserChatMetaService metaService;
    SimpMessagingTemplate messagingTemplate;

    @PostMapping
    ApiResponse<String> create(@RequestBody @Valid UserChatMetaRequest request) {
        metaService.create(request);
        messagingTemplate.convertAndSend("/topic/chat-meta", "tien");
        return ApiResponse.<String>builder()
                .result("Create success")
                .build();
    }

    @GetMapping("/get")
    ApiResponse<List<UserChatMetaResponse>> getAll() {
        return ApiResponse.<List<UserChatMetaResponse>>builder()
                .result(metaService.getAll())
                .build();
    }

    @GetMapping("/by")
    ApiResponse<List<UserChatMetaResponse>> getBy(@RequestParam(required = false) Long chatId,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) Integer chatType) {
        return ApiResponse.<List<UserChatMetaResponse>>builder()
                .result(metaService.get(chatId, userId, chatType))
                .build();
    }

    @PutMapping()
    ApiResponse<String> updateChatMeta(@RequestBody @Valid UserChatMetaRequest request,
            @RequestParam(required = false) String id) {
        Integer parsedId = null;
        if (id != null && !id.isBlank() && !"undefined".equalsIgnoreCase(id) && !"null".equalsIgnoreCase(id)) {
            try {
                parsedId = Integer.parseInt(id);
            } catch (NumberFormatException ignored) {
                parsedId = null;
            }
        }

        if (parsedId != null) {
            metaService.update(request, parsedId);
        } else {
            // FE sometimes calls PUT without a valid meta id; upsert by chatId + userId.
            metaService.create(request);
        }

        messagingTemplate.convertAndSend("/topic/chat-meta", "tien");
        return ApiResponse.<String>builder()
                .result("Update success")
                .build();
    }

    @DeleteMapping
    ApiResponse<String> delete(@RequestParam(name = "id", required = false) int id) {
        metaService.delete(id);
        return ApiResponse.<String>builder()
                .result("User chat meta has been deleted")
                .build();
    }
}

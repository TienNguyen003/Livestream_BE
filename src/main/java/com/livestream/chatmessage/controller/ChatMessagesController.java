package com.livestream.chatmessage.controller;

import com.livestream.chatmessage.dto.request.ChatMessagesRequest;
import com.livestream.chatmessage.dto.response.ChatMessagesResponse;
import com.livestream.chatmessage.service.ChatMessagesService;
import com.livestream.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}chat-message")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatMessagesController {
    ChatMessagesService chatService;
    SimpMessagingTemplate messagingTemplate;

    @PostMapping
    ApiResponse<String> create(@RequestBody @Valid ChatMessagesRequest request) {
        chatService.create(request);
        messagingTemplate.convertAndSend("/topic/send-chat", "tien");
        return ApiResponse.<String>builder()
                .result("Success")
                .build();
    }

    @GetMapping("/get")
    ApiResponse<List<ChatMessagesResponse>> getAll(@RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long chatId,
            @RequestParam(required = false) Integer chatType) {
        if (chatId != null) {
            return ApiResponse.<List<ChatMessagesResponse>>builder()
                    .result(chatService.get(status != null ? String.valueOf(status) : null, chatId, chatType))
                    .build();
        }
        return ApiResponse.<List<ChatMessagesResponse>>builder()
                .result(chatService.getAll(status != null ? status : 1))
                .build();
    }

    @GetMapping("/by")
    ApiResponse<List<ChatMessagesResponse>> getBy(@RequestParam(required = false) String status,
            @RequestParam long chatId,
            @RequestParam(required = false) Integer chatType) {
        return ApiResponse.<List<ChatMessagesResponse>>builder()
                .result(chatService.get(status, chatId, chatType))
                .build();
    }

    @GetMapping("/is_pined")
    ApiResponse<String> updatePined(@RequestParam int status, @RequestParam long chatId, @RequestParam int id,
            @RequestParam int type) {
        String result = chatService.updatePinned(chatId, status, id, type);
        messagingTemplate.convertAndSend("/topic/send-chat", "tien");
        return ApiResponse.<String>builder()
                .result(result)
                .build();
    }

    @GetMapping("/pinned")
    ApiResponse<List<ChatMessagesResponse>> getPinned(@RequestParam long chatId,
            @RequestParam(required = false) Integer chatType) {
        return ApiResponse.<List<ChatMessagesResponse>>builder()
                .result(chatService.getPinned(chatId, chatType))
                .build();
    }

    @GetMapping("/search")
    ApiResponse<List<ChatMessagesResponse>> search(@RequestParam long chatId,
            @RequestParam(required = false) Integer chatType,
            @RequestParam(name = "q") String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        List<ChatMessagesResponse> all = chatService.search(chatId, chatType, q);
        int from = Math.max((page - 1) * limit, 0);
        int to = Math.min(from + limit, all.size());
        List<ChatMessagesResponse> items = from >= all.size() ? List.of() : all.subList(from, to);
        return ApiResponse.<List<ChatMessagesResponse>>builder()
                .result(items)
                .build();
    }

    @PutMapping()
    ApiResponse<String> update(@RequestParam String messageText, @RequestParam int id) {
        chatService.update(messageText, id);
        messagingTemplate.convertAndSend("/topic/send-chat", "tien");
        return ApiResponse.<String>builder()
                .result("Success")
                .build();
    }

    @DeleteMapping
    ApiResponse<String> delete(@RequestParam(name = "id", required = false) int id) {
        chatService.delete(id);
        messagingTemplate.convertAndSend("/topic/send-chat", "tien");
        return ApiResponse.<String>builder()
                .result("Message has been deleted")
                .build();
    }
}

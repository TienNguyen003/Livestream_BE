package com.livestream.chat.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.livestream.chat.dto.request.ChatMessageRequest;
import com.livestream.common.response.ApiResponse;
import com.livestream.chat.dto.response.ChatCommentResponse;
import com.livestream.common.websocket.ChatMessage;
import com.livestream.user.entity.Users;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.user.repository.UserRepository;
import com.livestream.chat.service.ChatService;
import com.livestream.common.utils.PaginationUtil;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("${api.prefix}chat")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatController {
        ChatService chatService;
        UserRepository userRepository;

        private Users currentUser() {
                var context = SecurityContextHolder.getContext();
                String name = context.getAuthentication().getName();
                return userRepository.findByUsername(name)
                                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        }

        @PostMapping
        ApiResponse<ChatMessage> sendMessage(@Valid @RequestBody ChatMessageRequest request) {
                Users user = currentUser();
                return ApiResponse.<ChatMessage>builder()
                                .result(chatService.sendMessage(user.getId(), request.getLivestreamId(),
                                                request.getMessage()))
                                .build();
        }

        @GetMapping("/livestream/{livestreamId}")
        ApiResponse<List<ChatCommentResponse>> getChatMessages(
                        @PathVariable int livestreamId,
                        @RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "20") int limit) {
                Pageable pageable = PageRequest.of(page - 1, limit);
                Page<ChatCommentResponse> result = chatService.getMessages(livestreamId, pageable);
                return ApiResponse.<List<ChatCommentResponse>>builder()
                                .result(result.getContent())
                                .page(PaginationUtil.buildPageCustom(result, page))
                                .build();
        }

        @GetMapping("/livestream/{livestreamId}/pinned")
        ApiResponse<List<ChatCommentResponse>> getPinnedMessages(@PathVariable int livestreamId) {
                return ApiResponse.<List<ChatCommentResponse>>builder()
                                .result(chatService.getPinnedMessages(livestreamId))
                                .build();
        }

        @PutMapping("/{id}/pin")
        ApiResponse<ChatMessage> pinMessage(@PathVariable int id) {
                return ApiResponse.<ChatMessage>builder()
                                .result(chatService.pinMessage(currentUser().getId(), id))
                                .build();
        }

        @PutMapping("/{id}/unpin")
        ApiResponse<ChatMessage> unpinMessage(@PathVariable int id) {
                return ApiResponse.<ChatMessage>builder()
                                .result(chatService.unpinMessage(currentUser().getId(), id))
                                .build();
        }

        @DeleteMapping("/{id}")
        ApiResponse<ChatMessage> deleteMessage(@PathVariable int id) {
                return ApiResponse.<ChatMessage>builder()
                                .result(chatService.deleteMessage(currentUser().getId(), id))
                                .build();
        }
}


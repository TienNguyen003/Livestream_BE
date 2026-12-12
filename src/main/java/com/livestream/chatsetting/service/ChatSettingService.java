package com.livestream.chatsetting.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.livestream.chatsetting.dto.ChatSettingRequest;
import com.livestream.chatsetting.dto.ChatSettingResponse;
import com.livestream.chatsetting.entity.ChatSetting;
import com.livestream.chatsetting.repository.ChatSettingRepository;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.user.entity.Users;
import com.livestream.user.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatSettingService {
    ChatSettingRepository chatSettingRepository;
    UserRepository userRepository;
    ObjectMapper objectMapper = new ObjectMapper();

    public ChatSettingResponse get(long chatId, int chatType) {
        Users me = currentUser();
        ChatSetting setting = chatSettingRepository.findByUserIdAndChatIdAndChatType(me.getId(), chatId, chatType)
                .orElse(ChatSetting.builder().userId(me.getId()).chatId(chatId).chatType(chatType).build());
        return toResponse(setting);
    }

    public ChatSettingResponse upsert(ChatSettingRequest request) {
        if (request.getChatId() == null || request.getChatType() == null) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
        Users me = currentUser();
        ChatSetting setting = chatSettingRepository.findByUserIdAndChatIdAndChatType(me.getId(), request.getChatId(), request.getChatType())
                .orElse(ChatSetting.builder().userId(me.getId()).chatId(request.getChatId()).chatType(request.getChatType()).build());
        if (request.getMuted() != null) setting.setMuted(request.getMuted());
        if (request.getThemeColor() != null) setting.setThemeColor(request.getThemeColor());
        if (request.getQuickEmoji() != null) setting.setQuickEmoji(request.getQuickEmoji());
        if (request.getNickname() != null) setting.setNickname(request.getNickname());
        if (request.getPinnedMessageIds() != null) setting.setPinnedMessageIds(writeIds(request.getPinnedMessageIds()));
        chatSettingRepository.save(setting);
        return toResponse(setting);
    }

    private ChatSettingResponse toResponse(ChatSetting s) {
        return ChatSettingResponse.builder()
                .chatId(s.getChatId())
                .chatType(s.getChatType())
                .muted(s.isMuted())
                .themeColor(s.getThemeColor())
                .quickEmoji(s.getQuickEmoji())
                .nickname(s.getNickname())
                .pinnedMessageIds(readIds(s.getPinnedMessageIds()))
                .build();
    }

    private List<Integer> readIds(String json) {
        if (json == null || json.isBlank()) return List.of();
        try { return objectMapper.readValue(json, new TypeReference<List<Integer>>(){}); } catch (Exception e) { return List.of(); }
    }

    private String writeIds(List<Integer> ids) {
        try { return objectMapper.writeValueAsString(ids); } catch (Exception e) { return "[]"; }
    }

    private Users currentUser() {
        var ctx = SecurityContextHolder.getContext();
        if (ctx == null || ctx.getAuthentication() == null) throw new AppException(ErrorCode.UNAUTHENTICATED);
        return userRepository.findByUsername(ctx.getAuthentication().getName())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }
}

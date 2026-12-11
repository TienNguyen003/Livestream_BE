package com.livestream.call.service;

import com.livestream.call.dto.response.CallHistoryResponse;
import com.livestream.call.entity.CallHistory;
import com.livestream.call.mapper.CallHistoryMapper;
import com.livestream.call.repository.CallHistoryRepository;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.privatechat.repository.PrivateChatsRepository;
import com.livestream.user.entity.Users;
import com.livestream.user.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CallHistoryService {

    CallHistoryRepository callHistoryRepository;
    UserRepository userRepository;
    PrivateChatsRepository privateChatsRepository;
    CallHistoryMapper callHistoryMapper;

    public Page<CallHistoryResponse> getMyCallHistory(int page, int limit) {
        Users me = getCurrentUser();
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit);
        return callHistoryRepository.findByUserId(me.getId(), pageable).map(callHistoryMapper::toResponse);
    }

    public Page<CallHistoryResponse> getCallHistoryByChat(int chatId, int chatType, int page, int limit) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit);
        return callHistoryRepository.findByChat(chatId, chatType, pageable).map(callHistoryMapper::toResponse);
    }

    @Transactional
    public void recordSignal(Map<String, Object> payload, String fromUserIdStr) {
        if (payload == null) return;
        String type = String.valueOf(payload.get("type"));
        String to = payload.get("to") != null ? String.valueOf(payload.get("to")) : null;
        if (fromUserIdStr == null || to == null) return;

        Integer fromId = parseInt(fromUserIdStr);
        Integer toId = parseInt(to);
        if (fromId == null || toId == null) return;

        switch (type) {
            case "offer" -> handleOffer(fromId, toId, payload);
            case "answer" -> handleAnswer(fromId, toId);
            case "reject" -> handleSimpleStatus(fromId, toId, "REJECTED");
            case "busy" -> handleSimpleStatus(fromId, toId, "BUSY");
            case "hangup" -> handleHangup(fromId, toId);
            default -> {
                // ignore other signal types (candidate etc.)
            }
        }
    }

    private void handleOffer(int callerId, int calleeId, Map<String, Object> payload) {
        Users caller = userRepository.findById(callerId).orElse(null);
        Users callee = userRepository.findById(calleeId).orElse(null);
        if (caller == null || callee == null) return;

        boolean isVideo = Boolean.TRUE.equals(payload.get("isVideo"))
                || "true".equalsIgnoreCase(String.valueOf(payload.get("isVideo")));

        Integer chatId = resolvePrivateChatId(callerId, calleeId);

        CallHistory history = CallHistory.builder()
                .caller(caller)
                .callee(callee)
                .chatId(chatId)
                .chatType(chatId != null ? 0 : null)
                .isVideo(isVideo)
                .status("RINGING")
                .startedAt(LocalDateTime.now())
                .build();
        callHistoryRepository.save(history);
    }

    private Integer resolvePrivateChatId(int userA, int userB) {
        try {
            return privateChatsRepository.findExistingChat(userA, userB)
                    .map(c -> c.getId())
                    .orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    private void handleAnswer(int fromId, int toId) {
        // from = callee who answered, to = caller
        callHistoryRepository.findLatestRingingBetween(fromId, toId).ifPresent(call -> {
            call.setStatus("ACCEPTED");
            call.setAnsweredAt(LocalDateTime.now());
            callHistoryRepository.save(call);
        });
    }

    private void handleSimpleStatus(int fromId, int toId, String status) {
        callHistoryRepository.findLatestRingingBetween(fromId, toId).ifPresent(call -> {
            call.setStatus(status);
            call.setEndedAt(LocalDateTime.now());
            callHistoryRepository.save(call);
        });
    }

    private void handleHangup(int fromId, int toId) {
        callHistoryRepository.findLatestActiveBetween(fromId, toId).ifPresent(call -> {
            LocalDateTime now = LocalDateTime.now();
            if ("ACCEPTED".equals(call.getStatus())) {
                call.setStatus("ENDED");
                call.setEndedAt(now);
                if (call.getAnsweredAt() != null) {
                    call.setDurationSeconds((int) Math.max(0, Duration.between(call.getAnsweredAt(), now).getSeconds()));
                }
            } else if ("RINGING".equals(call.getStatus())) {
                // Caller hung up before answer => CANCELLED; callee hung up => MISSED.
                if (call.getCaller() != null && call.getCaller().getId() == fromId) {
                    call.setStatus("CANCELLED");
                } else {
                    call.setStatus("MISSED");
                }
                call.setEndedAt(now);
            }
            callHistoryRepository.save(call);
        });
    }

    private Users getCurrentUser() {
        var context = SecurityContextHolder.getContext();
        if (context == null || context.getAuthentication() == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        String username = context.getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    @Transactional
    @Scheduled(fixedDelay = 15000)
    public void markExpiredRingingCallsAsMissed() {
        LocalDateTime cutoff = LocalDateTime.now().minusSeconds(45);
        List<CallHistory> expired = callHistoryRepository.findExpiredRinging(cutoff);
        for (CallHistory call : expired) {
            call.setStatus("MISSED");
            call.setEndedAt(LocalDateTime.now());
            callHistoryRepository.save(call);
        }
    }

    private Integer parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return null;
        }
    }
}

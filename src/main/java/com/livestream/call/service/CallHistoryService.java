package com.livestream.call.service;

import com.livestream.call.dto.response.CallHistoryResponse;
import com.livestream.call.entity.CallHistory;
import com.livestream.call.entity.CallParticipant;
import com.livestream.call.mapper.CallHistoryMapper;
import com.livestream.call.repository.CallHistoryRepository;
import com.livestream.call.repository.CallParticipantRepository;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.groupchat.repository.GroupMembersRepository;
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
    CallParticipantRepository callParticipantRepository;
    UserRepository userRepository;
    PrivateChatsRepository privateChatsRepository;
    GroupMembersRepository groupMembersRepository;
    CallHistoryMapper callHistoryMapper;

    public Page<CallHistoryResponse> getMyCallHistory(int page, int limit) {
        Users me = getCurrentUser();
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit);
        return callHistoryRepository.findByUserId(me.getId(), pageable).map(this::toResponseWithParticipants);
    }

    public Page<CallHistoryResponse> getCallHistoryByChat(int chatId, int chatType, int page, int limit) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit);
        return callHistoryRepository.findByChat(chatId, chatType, pageable).map(this::toResponseWithParticipants);
    }

    public CallHistoryResponse getActiveCall(int chatId, int chatType) {
        return callHistoryRepository.findActiveByChat(chatId, chatType).stream()
                .findFirst()
                .map(this::toResponseWithParticipants)
                .orElse(null);
    }

    private CallHistoryResponse toResponseWithParticipants(CallHistory call) {
        CallHistoryResponse response = callHistoryMapper.toResponse(call);
        List<com.livestream.call.dto.response.CallParticipantResponse> participants = callParticipantRepository.findByCallHistoryId(call.getId())
                .stream()
                .map(p -> com.livestream.call.dto.response.CallParticipantResponse.builder()
                        .userId(p.getUser() != null ? p.getUser().getId() : null)
                        .name(p.getUser() != null ? p.getUser().getName() : null)
                        .avatar(p.getUser() != null ? p.getUser().getUrlImage() : null)
                        .status(p.getStatus())
                        .joinedAt(p.getJoinedAt())
                        .leftAt(p.getLeftAt())
                        .build())
                .toList();
        response.setParticipants(participants);
        return response;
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

    @Transactional
    public void recordGroupSignal(Map<String, Object> payload, String fromUserIdStr, int groupId) {
        if (payload == null || fromUserIdStr == null) return;
        String type = String.valueOf(payload.get("type"));
        Integer fromId = parseInt(fromUserIdStr);
        if (fromId == null) return;

        if ("offer".equals(type)) {
            // If there is already an active group call, do not create a new one.
            CallHistory active = callHistoryRepository.findActiveByChat(groupId, 1).stream().findFirst().orElse(null);
            if (active != null) {
                return;
            }
            Users caller = userRepository.findById(fromId).orElse(null);
            if (caller == null) return;
            boolean isVideo = Boolean.TRUE.equals(payload.get("isVideo"))
                    || "true".equalsIgnoreCase(String.valueOf(payload.get("isVideo")));
            CallHistory history = CallHistory.builder()
                    .caller(caller)
                    .callee(null)
                    .chatId(groupId)
                    .chatType(1)
                    .isVideo(isVideo)
                    .status("RINGING")
                    .startedAt(LocalDateTime.now())
                    .build();
            history = callHistoryRepository.save(history);

            // Create per-member statuses (missed call / join tracking)
            for (var member : groupMembersRepository.findByGroupChatId(groupId)) {
                Users user = userRepository.findById(member.getUserId()).orElse(null);
                if (user == null) continue;
                String pStatus = (user.getId() == fromId) ? "JOINED" : "RINGING";
                CallParticipant participant = CallParticipant.builder()
                        .callHistory(history)
                        .user(user)
                        .status(pStatus)
                        .joinedAt(user.getId() == fromId ? LocalDateTime.now() : null)
                        .build();
                callParticipantRepository.save(participant);
            }
            return;
        }

        CallHistory call = callHistoryRepository.findActiveByChat(groupId, 1).stream().findFirst().orElse(null);
        if (call == null) {
            // No active call. For non-offer signals, ignore to avoid mutating old history.
            return;
        }
        LocalDateTime now = LocalDateTime.now();

        if ("answer".equals(type) || "join".equals(type)) {
            if ("RINGING".equals(call.getStatus())) {
                call.setStatus("ACCEPTED");
                call.setAnsweredAt(now);
                callHistoryRepository.save(call);
            }
            upsertParticipant(call, fromId, "JOINED", now, null);
            return;
        }

        if ("reject".equals(type)) {
            upsertParticipant(call, fromId, "REJECTED", null, now);
            maybeFinalizeGroupCall(call, false);
            return;
        }

        if ("busy".equals(type)) {
            upsertParticipant(call, fromId, "BUSY", null, now);
            maybeFinalizeGroupCall(call, false);
            return;
        }

        if ("leave".equals(type) || "hangup".equals(type)) {
            // Leave affects only this participant; do not end the whole group call if others remain.
            upsertParticipant(call, fromId, "LEFT", null, now);
            maybeFinalizeGroupCall(call, false);
            return;
        }

        if ("end".equals(type)) {
            // Explicit end of the whole group call.
            upsertParticipant(call, fromId, "LEFT", null, now);
            maybeFinalizeGroupCall(call, true);
        }
    }

    private void upsertParticipant(CallHistory call, int userId, String status, LocalDateTime joinedAt, LocalDateTime leftAt) {
        Users user = userRepository.findById(userId).orElse(null);
        if (user == null) return;
        CallParticipant participant = callParticipantRepository.findByCallHistoryIdAndUserId(call.getId(), userId)
                .orElse(CallParticipant.builder().callHistory(call).user(user).build());
        participant.setStatus(status);
        if ("JOINED".equals(status)) {
            participant.setJoinedAt(joinedAt != null ? joinedAt : LocalDateTime.now());
            participant.setLeftAt(null); // rejoin clears previous leave
        } else {
            if (joinedAt != null) participant.setJoinedAt(joinedAt);
            if (leftAt != null) participant.setLeftAt(leftAt);
        }
        callParticipantRepository.save(participant);
    }

    private void maybeFinalizeGroupCall(CallHistory call, boolean forceEnd) {
        List<CallParticipant> participants = callParticipantRepository.findByCallHistoryId(call.getId());
        if (participants.isEmpty()) return;

        boolean anyJoinedActive = participants.stream().anyMatch(p -> "JOINED".equals(p.getStatus()));
        boolean anyRinging = participants.stream().anyMatch(p -> "RINGING".equals(p.getStatus()) || "INVITED".equals(p.getStatus()));
        boolean someoneWasJoined = participants.stream().anyMatch(p -> p.getJoinedAt() != null);

        if (forceEnd) {
            LocalDateTime now = LocalDateTime.now();
            for (CallParticipant p : participants) {
                if ("RINGING".equals(p.getStatus()) || "INVITED".equals(p.getStatus())) {
                    p.setStatus("MISSED");
                    p.setLeftAt(now);
                    callParticipantRepository.save(p);
                } else if ("JOINED".equals(p.getStatus())) {
                    p.setStatus("LEFT");
                    p.setLeftAt(now);
                    callParticipantRepository.save(p);
                }
            }
            finalizeCall(call, someoneWasJoined || anyJoinedActive ? "ENDED" : "CANCELLED");
            return;
        }

        // If anyone is still actively joined, group call continues.
        if (anyJoinedActive) {
            if ("RINGING".equals(call.getStatus())) {
                call.setStatus("ACCEPTED");
                if (call.getAnsweredAt() == null) call.setAnsweredAt(LocalDateTime.now());
                callHistoryRepository.save(call);
            }
            return;
        }

        // No active joined participants.
        if (someoneWasJoined) {
            // Everyone who joined has left. Pending ringing members should be marked missed and call ended.
            if (anyRinging) {
                LocalDateTime now = LocalDateTime.now();
                for (CallParticipant p : participants) {
                    if ("RINGING".equals(p.getStatus()) || "INVITED".equals(p.getStatus())) {
                        p.setStatus("MISSED");
                        p.setLeftAt(now);
                        callParticipantRepository.save(p);
                    }
                }
            }
            finalizeCall(call, "ENDED");
            return;
        }

        // Nobody ever joined.
        if (anyRinging) {
            // Still ringing. Only cancel whole call if caller left before anyone ever joined.
            Integer callerId = call.getCaller() != null ? call.getCaller().getId() : null;
            boolean callerLeft = callerId != null && participants.stream()
                    .anyMatch(p -> p.getUser() != null && p.getUser().getId() == callerId && "LEFT".equals(p.getStatus()));
            if (callerLeft) {
                LocalDateTime now = LocalDateTime.now();
                for (CallParticipant p : participants) {
                    if ("RINGING".equals(p.getStatus()) || "INVITED".equals(p.getStatus())) {
                        p.setStatus("MISSED");
                        p.setLeftAt(now);
                        callParticipantRepository.save(p);
                    }
                }
                finalizeCall(call, "CANCELLED");
            }
            return;
        }

        // No joined and no ringing.
        String status = participants.stream().anyMatch(p -> "REJECTED".equals(p.getStatus())) ? "REJECTED"
                : participants.stream().anyMatch(p -> "BUSY".equals(p.getStatus())) ? "BUSY"
                : participants.stream().anyMatch(p -> "MISSED".equals(p.getStatus())) ? "MISSED"
                : "CANCELLED";
        finalizeCall(call, status);
    }

    private void finalizeCall(CallHistory call, String status) {
        if ("ENDED".equals(call.getStatus()) || "MISSED".equals(call.getStatus()) || "CANCELLED".equals(call.getStatus()) || "REJECTED".equals(call.getStatus())) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        call.setStatus(status);
        call.setEndedAt(now);
        if (call.getAnsweredAt() != null) {
            call.setDurationSeconds((int) Math.max(0, Duration.between(call.getAnsweredAt(), now).getSeconds()));
        }
        callHistoryRepository.save(call);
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
            if (call.getChatType() != null && call.getChatType() == 1) {
                // Group call: mark ringing participants as missed, then finalize.
                List<CallParticipant> participants = callParticipantRepository.findByCallHistoryId(call.getId());
                LocalDateTime now = LocalDateTime.now();
                for (CallParticipant p : participants) {
                    if ("RINGING".equals(p.getStatus()) || "INVITED".equals(p.getStatus())) {
                        p.setStatus("MISSED");
                        p.setLeftAt(now);
                        callParticipantRepository.save(p);
                    }
                }
                if (participants.isEmpty()) {
                    call.setStatus("MISSED");
                    call.setEndedAt(now);
                    callHistoryRepository.save(call);
                } else {
                    maybeFinalizeGroupCall(call, false);
                    // if still ringing (e.g. someone joined), don't force miss the whole call
                    if ("RINGING".equals(call.getStatus())) {
                        // has joined participants? then accepted; else missed
                        boolean anyJoined = participants.stream().anyMatch(p -> "JOINED".equals(p.getStatus()) || p.getJoinedAt() != null);
                        if (!anyJoined) {
                            call.setStatus("MISSED");
                            call.setEndedAt(now);
                            callHistoryRepository.save(call);
                        }
                    }
                }
            } else {
                call.setStatus("MISSED");
                call.setEndedAt(LocalDateTime.now());
                callHistoryRepository.save(call);
            }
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

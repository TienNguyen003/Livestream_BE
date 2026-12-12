package com.livestream.common.websocket;

import com.livestream.call.service.CallHistoryService;
import com.livestream.chat.service.ChatService;
import com.livestream.groupchat.repository.GroupMembersRepository;
import com.livestream.livestream.repository.LivestreamRepository;
import com.livestream.user.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WebSocketController {
    SimpMessagingTemplate messagingTemplate;
    com.livestream.chat.service.ChatService chatService;
    com.livestream.user.repository.UserRepository userRepository;
    com.livestream.livestream.repository.LivestreamRepository livestreamRepository;
    CallHistoryService callHistoryService;
    GroupMembersRepository groupMembersRepository;

    /**
     * Nhan tin nhan chat tu client, luu vao DB va broadcast lai cho ca room.
     * Destination gui: /send/chat/{livestreamId}
     */
    @MessageMapping("/chat/{livestreamId}")
    public void sendChatMessage(@DestinationVariable int livestreamId, ChatMessage message) {
        String username = resolveUsername(message);
        try {
            chatService.sendMessageByUsername(username, livestreamId, message.getMessage());
        } catch (com.livestream.common.exception.AppException ex) {
            // Gui loi rieng cho nguoi gui, khong broadcast
            ChatMessage error = ChatMessage.builder()
                    .livestreamId(livestreamId)
                    .type("ERROR")
                    .message(ex.getErrorCode() != null ? ex.getErrorCode().getMessage() : "Khong the gui tin nhan")
                    .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .build();
            if (username != null) {
                messagingTemplate.convertAndSendToUser(username, "/receive/chat/errors", error);
            }
        }
    }

    /**
     * Ghim / bo ghim / xoa tin nhan qua WebSocket.
     * Message type: PIN | UNPIN | DELETE, id = chat comment id.
     */
    @MessageMapping("/chat/{livestreamId}/moderate")
    public void moderateChatMessage(@DestinationVariable int livestreamId, ChatMessage message) {
        String username = resolveUsername(message);
        if (username == null) {
            return;
        }
        Integer userId = userRepository.findByUsername(username).map(u -> u.getId()).orElse(null);
        if (userId == null) {
            return;
        }
        try {
            if (ChatService.TYPE_PIN.equalsIgnoreCase(message.getType())) {
                chatService.pinMessage(userId, message.getId());
            } else if (ChatService.TYPE_UNPIN.equalsIgnoreCase(message.getType())) {
                chatService.unpinMessage(userId, message.getId());
            } else if (ChatService.TYPE_DELETE.equalsIgnoreCase(message.getType())) {
                chatService.deleteMessage(userId, message.getId());
            }
        } catch (com.livestream.common.exception.AppException ex) {
            ChatMessage error = ChatMessage.builder()
                    .livestreamId(livestreamId)
                    .id(message.getId())
                    .type("ERROR")
                    .message(ex.getErrorCode() != null ? ex.getErrorCode().getMessage() : "Khong co quyen")
                    .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .build();
            messagingTemplate.convertAndSendToUser(username, "/receive/chat/errors", error);
        }
    }

    @MessageMapping("/reaction/{livestreamId}")
    @SendTo("/receive/reaction/{livestreamId}")
    public ReactionMessage sendReaction(@DestinationVariable int livestreamId, ReactionMessage reaction) {
        reaction.setLivestreamId(livestreamId);
        if (reaction.getUsername() == null) {
            reaction.setUsername(resolveUsername(null));
        }
        reaction.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return reaction;
    }

    // Method to broadcast livestream status updates
    public void broadcastLivestreamStatus(LivestreamStatus status) {
        messagingTemplate.convertAndSend("/receive/livestream/status", status);
    }

    // Method to update viewer count
    public void updateViewerCount(int livestreamId, int viewersCount) {
        messagingTemplate.convertAndSend(
                "/receive/livestream/" + livestreamId + "/viewers",
                viewersCount);
    }

    /**
     * Cho phep viewer tham gia room: tang viewersCount va broadcast.
     */
    @MessageMapping("/livestream/{livestreamId}/join")
    public void joinLivestream(@DestinationVariable int livestreamId) {
        livestreamRepository.findById(livestreamId).ifPresent(livestream -> {
            int viewers = livestream.getViewersCount() + 1;
            livestream.setViewersCount(viewers);
            livestreamRepository.save(livestream);
            updateViewerCount(livestreamId, viewers);
        });
    }

    @MessageMapping("/livestream/{livestreamId}/leave")
    public void leaveLivestream(@DestinationVariable int livestreamId) {
        livestreamRepository.findById(livestreamId).ifPresent(livestream -> {
            int viewers = Math.max(0, livestream.getViewersCount() - 1);
            livestream.setViewersCount(viewers);
            livestreamRepository.save(livestream);
            updateViewerCount(livestreamId, viewers);
        });
    }

    /**
     * WebRTC signaling pass-through (1-1 call).
     * FE send: /app/signal/{targetId}
     * FE subscribe: /topic/signal/{userId}
     */
    @MessageMapping("/signal/{targetId}")
    public void signal(@DestinationVariable String targetId,
                       @Payload Map<String, Object> payload,
                       Principal principal) {
        if (payload == null || targetId == null || targetId.isBlank()) {
            return;
        }

        Map<String, Object> message = new HashMap<>(payload);

        // If authenticated, trust server-side identity for "from".
        if (principal != null && principal.getName() != null && !principal.getName().isBlank()) {
            userRepository.findByUsername(principal.getName()).ifPresent(user -> {
                message.put("from", String.valueOf(user.getId()));
                if ("offer".equals(String.valueOf(message.get("type")))) {
                    message.putIfAbsent("fromName", user.getName() != null ? user.getName() : user.getUsername());
                    message.putIfAbsent("fromAvatar", user.getUrlImage());
                }
            });
        } else if ("offer".equals(String.valueOf(message.get("type")))) {
            // Best-effort enrichment when auth is not attached (legacy clients).
            Object from = message.get("from");
            if (from != null) {
                try {
                    int fromId = Integer.parseInt(String.valueOf(from));
                    userRepository.findById(fromId).ifPresent(user -> {
                        message.putIfAbsent("fromName", user.getName() != null ? user.getName() : user.getUsername());
                        message.putIfAbsent("fromAvatar", user.getUrlImage());
                    });
                } catch (NumberFormatException ignored) {
                    // ignore invalid from id
                }
            }
        }

        try {
            Object from = message.get("from");
            callHistoryService.recordSignal(message, from != null ? String.valueOf(from) : null);
        } catch (Exception ignored) {
            // Do not block signaling if history persistence fails.
        }

        messagingTemplate.convertAndSend("/topic/signal/" + targetId, (Object) message);
    }

    /**
     * Group call signaling (basic fan-out).
     * FE send: /app/signal/group/{groupId}
     * Server forwards to each member's /topic/signal/{memberId} (except sender).
     */
    @MessageMapping("/signal/group/{groupId}")
    public void groupSignal(@DestinationVariable int groupId,
                            @Payload Map<String, Object> payload,
                            Principal principal) {
        if (payload == null) {
            return;
        }

        Map<String, Object> message = new HashMap<>(payload);
        message.put("groupId", groupId);
        message.put("chatType", 1);
        message.put("chatId", groupId);

        final Integer[] senderIdHolder = new Integer[1];
        if (principal != null && principal.getName() != null && !principal.getName().isBlank()) {
            userRepository.findByUsername(principal.getName()).ifPresent(user -> {
                senderIdHolder[0] = user.getId();
                message.put("from", String.valueOf(user.getId()));
                if ("offer".equals(String.valueOf(message.get("type")))) {
                    message.putIfAbsent("fromName", user.getName() != null ? user.getName() : user.getUsername());
                    message.putIfAbsent("fromAvatar", user.getUrlImage());
                }
            });
        } else {
            Object from = message.get("from");
            if (from != null) {
                try {
                    senderIdHolder[0] = Integer.parseInt(String.valueOf(from));
                } catch (NumberFormatException ignored) {
                }
            }
        }

        try {
            Object from = message.get("from");
            callHistoryService.recordGroupSignal(message, from != null ? String.valueOf(from) : null, groupId);
        } catch (Exception ignored) {
            // Do not block signaling if history persistence fails.
        }

        Integer senderId = senderIdHolder[0];
        groupMembersRepository.findByGroupChatId(groupId).forEach(member -> {
            if (senderId != null && member.getUserId() == senderId) {
                return;
            }
            messagingTemplate.convertAndSend("/topic/signal/" + member.getUserId(), (Object) message);
        });
    }

    private String resolveUsername(ChatMessage message) {
        if (message != null && message.getUsername() != null && !message.getUsername().isBlank()) {
            return message.getUsername();
        }
        return ChatService.currentUsername();
    }
}


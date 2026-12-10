package com.livestream.common.websocket;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatMessage {
    String username;
    String avatar;
    String message;
    int livestreamId;
    int id;
    int userId;
    boolean isPinned;
    String type; // CHAT, PIN, UNPIN, DELETE, SYSTEM

    String timestamp;
}

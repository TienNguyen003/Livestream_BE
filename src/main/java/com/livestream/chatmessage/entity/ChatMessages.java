package com.livestream.chatmessage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "private_chat_messages")
public class ChatMessages {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    long chatId;

    String senderId;

    @Column(columnDefinition = "TEXT")
    String messageText;

    LocalDateTime sentAt;

    LocalDateTime updatedAt;

    // 0 is private chat, 1 is group chat
    int chatType;

    // 0 is text, 1 is image/gif, 2 is links
    int type;

    // 1 is reply, 2 is forward
    int isForward;

    // id tin nhan goc
    long receiver_id;

    // 0 is not pin, 1 is pin
    int isPined;

    int status;
}

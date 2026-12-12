package com.livestream.chatsetting.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "chat_setting", uniqueConstraints = {
        @UniqueConstraint(name = "uk_chat_setting_user_chat", columnNames = {"user_id", "chat_id", "chat_type"})
})
public class ChatSetting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @Column(name = "user_id")
    int userId;

    @Column(name = "chat_id")
    long chatId;

    @Column(name = "chat_type")
    int chatType; // 0 private, 1 group

    boolean muted;
    String themeColor;
    String quickEmoji;
    String nickname;

    @Column(columnDefinition = "TEXT")
    String pinnedMessageIds; // JSON array string
}

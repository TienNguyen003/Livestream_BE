package com.livestream.chat.entity;

import com.livestream.livestream.entity.Livestream;
import com.livestream.user.entity.Users;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "chat_comment")
public class ChatComment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne
    @JoinColumn(name = "livestream_id")
    Livestream livestream;

    @ManyToOne
    @JoinColumn(name = "user_id")
    Users user;

    @Column(columnDefinition = "TEXT")
    String message;

    LocalDateTime createdAt;

    @Builder.Default
    boolean isPinned = false;

}

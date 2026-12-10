package com.livestream.privatechat.entity;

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
public class PrivateChats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne
    @JoinColumn(name = "user_one_id")
    Users userOneId;

    @ManyToOne
    @JoinColumn(name = "user_two_id")
    Users userTwoId;

    LocalDateTime createdAt;

    LocalDateTime updatedAt;

    // 0 not pinned, 1 pinned
    int isPinned;

    int status;
}

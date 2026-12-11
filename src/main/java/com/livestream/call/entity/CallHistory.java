package com.livestream.call.entity;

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
@Table(name = "call_history")
public class CallHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne
    @JoinColumn(name = "caller_id")
    Users caller;

    @ManyToOne
    @JoinColumn(name = "callee_id")
    Users callee;

    Integer chatId;
    Integer chatType; // 0 = private

    boolean isVideo;

    @Column(length = 30)
    String status; // RINGING, ACCEPTED, REJECTED, BUSY, MISSED, CANCELLED, ENDED

    LocalDateTime startedAt;
    LocalDateTime answeredAt;
    LocalDateTime endedAt;
    Integer durationSeconds;
}

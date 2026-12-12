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
@Table(name = "call_participant")
public class CallParticipant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne
    @JoinColumn(name = "call_history_id")
    CallHistory callHistory;

    @ManyToOne
    @JoinColumn(name = "user_id")
    Users user;

    @Column(length = 30)
    String status; // INVITED, RINGING, JOINED, LEFT, REJECTED, MISSED, BUSY

    LocalDateTime joinedAt;
    LocalDateTime leftAt;
}

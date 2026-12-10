package com.livestream.follower.entity;

import com.livestream.channel.entity.Channel;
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
@Table(name = "followers")
public class Follower {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne
    @JoinColumn(name = "follower_id")
    Users follower;

    @ManyToOne
    @JoinColumn(name = "channel_id")
    Channel channel;

    @Transient // ❗ rất quan trọng (không map DB)
    String livestreamTitle;

    @Transient
    String thumbnailUrl;

    @Transient
    String viewersCount;

    @Transient
    int livestreamID;

    LocalDateTime createdAt;
}

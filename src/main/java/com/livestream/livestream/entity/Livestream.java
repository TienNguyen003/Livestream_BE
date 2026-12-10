package com.livestream.livestream.entity;

import com.livestream.channel.entity.Channel;
import com.livestream.category.entity.Category;
import com.livestream.tag.entity.Tag;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "livestreams")
public class Livestream {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne
    @JoinColumn(name = "channel_id")
    Channel channel;

    @ManyToOne
    @JoinColumn(name = "category_id")
    Category category;

    String title;

    @Column(columnDefinition = "TEXT")
    String description;

    int viewersCount;

    String status;

    LocalDateTime startedAt;

    LocalDateTime endedAt;

    String streamUrl;

    String thumbnailUrl;

    String visibility; // PUBLIC, UNLISTED, PRIVATE

    LocalDateTime scheduledStartTime;

    @ManyToMany
    @JoinTable(name = "livestream_tags", joinColumns = @JoinColumn(name = "livestream_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
    Set<Tag> tags;

    // Chat Restrictions
    @Builder.Default
    @Column(nullable = false)
    int slowModeSeconds = 0; // 0 = disabled

    @Builder.Default
    @Column(nullable = false)
    boolean followersOnlyMode = false;

    @Builder.Default
    @Column(nullable = false)
    boolean subscribersOnlyMode = false;

    @Builder.Default
    @Column(nullable = false)
    boolean emotesOnlyMode = false;
}

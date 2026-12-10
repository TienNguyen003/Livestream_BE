package com.livestream.video.dto.response;

import java.time.LocalDateTime;
import java.util.Set;

import com.livestream.category.dto.response.CategoryResponse;
import com.livestream.channel.dto.response.ChannelResponse;
import com.livestream.tag.entity.Tag;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class VideoResponse {
    int id;

    ChannelResponse channel;

    CategoryResponse category;

    String title;

    String description;

    int views;

    int likes;

    int dislikes;

    String duration;

    String videoUrl;

    String thumbnailUrl;

    LocalDateTime uploadedAt;

    Set<Tag> tags;
}

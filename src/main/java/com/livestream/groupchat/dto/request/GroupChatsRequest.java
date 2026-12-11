package com.livestream.groupchat.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GroupChatsRequest {
    // FE may send "name" or "groupName"
    String name;
    String groupName;

    // owner id (string/int from FE)
    String ownerId;

    String urlImage;

    // FE may send userIds or memberIds
    List<String> userIds;
    List<String> memberIds;

    LocalDateTime createdAt;

    LocalDateTime updatedAt;

    @Builder.Default
    Integer status = 1;
}

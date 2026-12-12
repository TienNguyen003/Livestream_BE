package com.livestream.groupchat.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GroupMemberResponse {
    int id;
    String username;
    String urlImage;
    String role;
}

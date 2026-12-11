package com.livestream.groupchat.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GroupChatMemberResponse {
    int id;

    int userId;

    int groupChatId;
}

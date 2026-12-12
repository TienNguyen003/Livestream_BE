package com.livestream.chatsetting.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatSettingRequest {
    Long chatId;
    Integer chatType;
    Boolean muted;
    String themeColor;
    String quickEmoji;
    String nickname;
    List<Integer> pinnedMessageIds;
}

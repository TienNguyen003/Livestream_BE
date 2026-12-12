package com.livestream.call.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CallHistoryResponse {
    int id;
    Integer chatId;
    Integer chatType;
    Integer callerId;
    String callerName;
    String callerAvatar;
    Integer calleeId;
    String calleeName;
    String calleeAvatar;
    boolean isVideo;
    String status;
    LocalDateTime startedAt;
    LocalDateTime answeredAt;
    LocalDateTime endedAt;
    Integer durationSeconds;
    List<CallParticipantResponse> participants;
}

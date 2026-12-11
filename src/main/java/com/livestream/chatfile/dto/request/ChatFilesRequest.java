package com.livestream.chatfile.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatFilesRequest {
    long chatId;

    String fileName;

    String fileUrl;

    String fileType;

    LocalDateTime uploadedAt;

    String uploadedBy;

    @Builder.Default
    Integer chatType = 0;

    @Builder.Default
    Integer status = 1;
}

package com.livestream.chataction.entity;
import jakarta.persistence.*; import lombok.*; import lombok.experimental.FieldDefaults;
import java.time.LocalDateTime;
@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder @FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name="chat_report")
public class ChatReport { @Id @GeneratedValue(strategy = GenerationType.IDENTITY) int id; int reporterId; long chatId; int chatType; String reason; LocalDateTime createdAt; }

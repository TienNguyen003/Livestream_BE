package com.livestream.chataction.entity;
import jakarta.persistence.*; import lombok.*; import lombok.experimental.FieldDefaults;
@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder @FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name="chat_archive")
public class ChatArchive { @Id @GeneratedValue(strategy = GenerationType.IDENTITY) int id; int userId; long chatId; int chatType; boolean active; }

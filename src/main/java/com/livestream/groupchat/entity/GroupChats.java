package com.livestream.groupchat.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GroupChats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    String groupName;

    Integer ownerId;

    String urlImage;

    LocalDateTime createdAt;

    LocalDateTime updatedAt;

    int status;
}

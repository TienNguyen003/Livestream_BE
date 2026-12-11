package com.livestream.messageread.repository;

import com.livestream.messageread.entity.MessagesRead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessagesReadRepository extends JpaRepository<MessagesRead, Integer> {
    @Query("SELECT r FROM MessagesRead r WHERE" +
            "(:chatId IS NULL OR r.chatId = :chatId) AND" +
            "(:chatType IS NULL OR r.chatType = :chatType) AND" +
            "(:userId IS NULL OR r.userId = :userId)")
    List<MessagesRead> findByChatIdAndChatTypeAndUserId(long chatId, int chatType, String userId);
}

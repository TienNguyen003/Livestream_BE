package com.livestream.chatmessage.repository;

import com.livestream.chatmessage.entity.ChatMessages;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatMessagesRepository extends JpaRepository<ChatMessages, Integer> {

    @Query("SELECT r FROM ChatMessages r WHERE " +
            "(:chatId IS NULL OR r.chatId = :chatId) AND " +
            "(:status IS NULL OR r.status = :status) AND " +
            "(:chatType IS NULL OR r.chatType = :chatType)")
    List<ChatMessages> findByChatIdAndStatus(long chatId, Integer status, Integer chatType);

    @Query("SELECT r FROM ChatMessages r WHERE (:status IS NULL OR r.status = :status)")
    List<ChatMessages> findByStt(int status);

    @Query("SELECT count(r) FROM ChatMessages r WHERE" +
            "(:chatId IS NULL OR r.chatId = :chatId) AND" +
            "(:isPined IS NULL OR r.isPined = :isPined) AND" +
            "(:status IS NULL OR r.status = :status)")
    int countMessageIsPin(long chatId, int status, int isPined);

    Optional<ChatMessages> findTopByChatIdAndChatTypeAndStatusOrderBySentAtDesc(long chatId, int chatType, int status);
}

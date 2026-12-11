package com.livestream.chatmeta.repository;

import com.livestream.chatmeta.entity.UserChatMeta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserChatMetaRepository extends JpaRepository<UserChatMeta, Integer> {
    UserChatMeta findByChatIdAndUserId(long chatId, String userId);

    UserChatMeta findByChatIdAndUserIdAndChatType(long chatId, String userId, int chatType);

    @Query("SELECT r FROM UserChatMeta r WHERE " +
            "(:userId IS NULL OR r.userId = :userId) AND " +
            "(:chatType IS NULL OR r.chatType = :chatType) AND " +
            "(:chatId IS NULL OR r.chatId = :chatId)")
    List<UserChatMeta> findByChatId(Long chatId, String userId, Integer chatType);
}

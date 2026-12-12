package com.livestream.chatsetting.repository;

import com.livestream.chatsetting.entity.ChatSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChatSettingRepository extends JpaRepository<ChatSetting, Integer> {
    Optional<ChatSetting> findByUserIdAndChatIdAndChatType(int userId, long chatId, int chatType);
}

package com.livestream.chataction.repository;
import com.livestream.chataction.entity.ChatArchive; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface ChatArchiveRepository extends JpaRepository<ChatArchive,Integer>{ Optional<ChatArchive> findByUserIdAndChatIdAndChatType(int userId,long chatId,int chatType); }

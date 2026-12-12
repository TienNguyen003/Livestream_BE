package com.livestream.chataction.repository;
import com.livestream.chataction.entity.ChatBlock; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface ChatBlockRepository extends JpaRepository<ChatBlock,Integer>{ Optional<ChatBlock> findByUserIdAndChatIdAndChatType(int userId,long chatId,int chatType); }

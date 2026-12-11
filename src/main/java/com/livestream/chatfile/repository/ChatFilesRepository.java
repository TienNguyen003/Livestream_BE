package com.livestream.chatfile.repository;

import com.livestream.chatfile.entity.ChatFiles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatFilesRepository extends JpaRepository<ChatFiles, Integer> {
    @Query("SELECT r FROM ChatFiles r WHERE (:status IS NULL OR r.status = :status)")
    List<ChatFiles> findByStt(int status);

    @Query("SELECT r FROM ChatFiles r WHERE " +
            "(:chatId IS NULL OR r.chatId = :chatId) AND " +
            "(:status IS NULL OR r.status = :status)")
    List<ChatFiles> findByChatId(long chatId, int status);
}

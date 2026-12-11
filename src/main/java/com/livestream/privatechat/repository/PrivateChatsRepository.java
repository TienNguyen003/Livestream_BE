package com.livestream.privatechat.repository;

import com.livestream.privatechat.entity.PrivateChats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrivateChatsRepository extends JpaRepository<PrivateChats, Integer> {

    @Query("SELECT r FROM PrivateChats r WHERE " +
            "(r.userOneId.id = :userId OR r.userTwoId.id = :userId) AND " +
            "(:status IS NULL OR r.status = :status)")
    List<PrivateChats> findByUserId(int userId, Integer status);

    @Query("SELECT r FROM PrivateChats r WHERE " +
            "((r.userOneId.id = :userOneId AND r.userTwoId.id = :userTwoId) OR " +
            "(r.userOneId.id = :userTwoId AND r.userTwoId.id = :userOneId))")
    Optional<PrivateChats> findExistingChat(int userOneId, int userTwoId);
}

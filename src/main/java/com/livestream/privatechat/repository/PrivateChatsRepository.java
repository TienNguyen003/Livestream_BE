package com.livestream.privatechat.repository;

import com.livestream.privatechat.entity.PrivateChats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrivateChatsRepository extends JpaRepository<PrivateChats, Integer> {

    @Query("SELECT r FROM PrivateChats r WHERE " +
            "(r.userOneId.id = :userId OR r.userTwoId.id = :userId) AND " +
            "(:status IS NULL OR r.status = :status)")
    List<PrivateChats> findByUserId(int userId, int status);
}

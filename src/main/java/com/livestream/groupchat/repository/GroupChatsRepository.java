package com.livestream.groupchat.repository;

import com.livestream.groupchat.entity.GroupChats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupChatsRepository extends JpaRepository<GroupChats, Integer> {
    @Query("SELECT r FROM GroupChats r WHERE (:status IS NULL OR r.status = :status)")
    List<GroupChats> findByStt(int status);
}

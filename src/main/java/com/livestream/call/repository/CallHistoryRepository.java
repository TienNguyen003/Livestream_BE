package com.livestream.call.repository;

import com.livestream.call.entity.CallHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CallHistoryRepository extends JpaRepository<CallHistory, Integer> {

    @Query(
            value = "SELECT DISTINCT c FROM CallHistory c LEFT JOIN com.livestream.call.entity.CallParticipant p ON p.callHistory = c WHERE c.caller.id = :userId OR c.callee.id = :userId OR p.user.id = :userId ORDER BY c.startedAt DESC",
            countQuery = "SELECT COUNT(DISTINCT c) FROM CallHistory c LEFT JOIN com.livestream.call.entity.CallParticipant p ON p.callHistory = c WHERE c.caller.id = :userId OR c.callee.id = :userId OR p.user.id = :userId")
    Page<CallHistory> findByUserId(@Param("userId") int userId, Pageable pageable);

    @Query("SELECT c FROM CallHistory c WHERE c.chatId = :chatId AND c.chatType = :chatType ORDER BY c.startedAt DESC")
    Page<CallHistory> findByChat(@Param("chatId") int chatId, @Param("chatType") int chatType, Pageable pageable);

    @Query("SELECT c FROM CallHistory c WHERE ((c.caller.id = :userA AND c.callee.id = :userB) OR (c.caller.id = :userB AND c.callee.id = :userA)) AND c.status = 'RINGING' ORDER BY c.startedAt DESC")
    Optional<CallHistory> findLatestRingingBetween(@Param("userA") int userA, @Param("userB") int userB);

    @Query("SELECT c FROM CallHistory c WHERE ((c.caller.id = :userA AND c.callee.id = :userB) OR (c.caller.id = :userB AND c.callee.id = :userA)) AND c.status IN ('RINGING','ACCEPTED') ORDER BY c.startedAt DESC")
    Optional<CallHistory> findLatestActiveBetween(@Param("userA") int userA, @Param("userB") int userB);

    @Query("SELECT c FROM CallHistory c WHERE c.status = 'RINGING' AND c.startedAt < :cutoff")
    List<CallHistory> findExpiredRinging(@Param("cutoff") LocalDateTime cutoff);

    @Query("SELECT c FROM CallHistory c WHERE c.chatId = :chatId AND c.chatType = :chatType AND c.status IN ('RINGING','ACCEPTED') ORDER BY c.startedAt DESC")
    List<CallHistory> findActiveByChat(@Param("chatId") int chatId, @Param("chatType") int chatType);
}

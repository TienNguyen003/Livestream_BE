package com.livestream.call.repository;

import com.livestream.call.entity.CallParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CallParticipantRepository extends JpaRepository<CallParticipant, Integer> {
    List<CallParticipant> findByCallHistoryId(int callHistoryId);
    Optional<CallParticipant> findByCallHistoryIdAndUserId(int callHistoryId, int userId);
}

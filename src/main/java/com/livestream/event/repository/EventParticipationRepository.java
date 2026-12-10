package com.livestream.event.repository;

import com.livestream.event.entity.EventParticipation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EventParticipationRepository extends JpaRepository<EventParticipation, Integer> {
    Optional<EventParticipation> findByEventIdAndUserId(int eventId, int userId);
}

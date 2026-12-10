package com.livestream.usersession.repository;

import com.livestream.usersession.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Integer> {
    UserSession findByUserId(String userId);
}

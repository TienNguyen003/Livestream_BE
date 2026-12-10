package com.livestream.follower.repository;

import com.livestream.follower.entity.Follower;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FollowerRepository extends JpaRepository<Follower, Integer> {
    Page<Follower> findByFollowerId(int followerId, Pageable pageable);

    Page<Follower> findByChannelId(int channelId, Pageable pageable);

    java.util.List<Follower> findByChannelId(int channelId);

    Optional<Follower> findByFollowerIdAndChannelId(int followerId, int channelId);
    long countByChannelId(int channelId);


    boolean existsByFollowerIdAndChannelId(int followerId, int channelId);
}

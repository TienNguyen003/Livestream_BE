package com.livestream.clip.repository;

import com.livestream.clip.entity.Clip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClipRepository extends JpaRepository<Clip, Integer> {
    Page<Clip> findByLivestreamId(int livestreamId, Pageable pageable);

    Page<Clip> findByChannelId(int channelId, Pageable pageable);

    Page<Clip> findByChannelIdAndStatus(int channelId, String status, Pageable pageable);

    Page<Clip> findByStatus(String status, Pageable pageable);
}

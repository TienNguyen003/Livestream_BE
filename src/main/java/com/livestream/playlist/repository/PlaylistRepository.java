package com.livestream.playlist.repository;

import com.livestream.playlist.entity.Playlist;
import com.livestream.playlist.entity.PlaylistVisibility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Integer> {
    Page<Playlist> findByChannelIdAndVisibility(int channelId, PlaylistVisibility visibility, Pageable pageable);

    Page<Playlist> findByChannelId(int channelId, Pageable pageable);

    Page<Playlist> findByVisibility(PlaylistVisibility visibility, Pageable pageable);
}

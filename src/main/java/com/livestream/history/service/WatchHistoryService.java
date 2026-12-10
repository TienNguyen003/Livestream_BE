package com.livestream.history.service;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.livestream.history.dto.request.WatchHistoryRequest;
import com.livestream.history.dto.response.WatchHistoryResponse;
import com.livestream.history.entity.WatchHistory;
import com.livestream.livestream.entity.Livestream;
import com.livestream.user.entity.Users;
import com.livestream.video.entity.Video;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.history.mapper.WatchHistoryMapper;
import com.livestream.history.repository.WatchHistoryRepository;
import com.livestream.livestream.repository.LivestreamRepository;
import com.livestream.user.repository.UserRepository;
import com.livestream.video.repository.VideoRepository;
import com.livestream.common.utils.SpecificationBuilder;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WatchHistoryService {
    WatchHistoryRepository watchHistoryRepository;
    LivestreamRepository livestreamRepository;
    VideoRepository videoRepository;
    UserRepository userRepository;
    WatchHistoryMapper watchHistoryMapper;
    SpecificationBuilder predicateBuilder;

    public WatchHistoryResponse addWatchHistory(WatchHistoryRequest request) {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        Users user = userRepository.findByUsername(name)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        WatchHistory watchHistory;

        if (request.getVideoId() != null) {
            Video video = videoRepository.findById(request.getVideoId())
                    .orElseThrow(() -> new AppException(ErrorCode.VIDEO_NOT_EXISTED));
            watchHistory = watchHistoryRepository.findByUserIdAndVideoId(user.getId(), video.getId())
                    .orElseGet(() -> WatchHistory.builder().user(user).video(video).build());
        } else if (request.getLivestreamId() != null) {
            Livestream livestream = livestreamRepository.findById(request.getLivestreamId())
                    .orElseThrow(() -> new AppException(ErrorCode.LIVESTREAM_NOT_EXISTED));
            watchHistory = watchHistoryRepository.findByUserIdAndLivestreamId(user.getId(), livestream.getId())
                    .orElseGet(() -> WatchHistory.builder().user(user).livestream(livestream).build());
        } else {
            throw new AppException(ErrorCode.WATCH_HISTORY_NOT_EXISTED);
        }

        watchHistory.setWatchedAt(LocalDateTime.now());
        watchHistory.setLastViewedAt(LocalDateTime.now());
        watchHistory.setProgressSeconds(request.getProgressSeconds());
        watchHistory.setDurationSeconds(request.getDurationSeconds());
        watchHistory.setCompleted(Boolean.TRUE.equals(request.getCompleted()));

        return watchHistoryMapper.toWatchHistoryResponse(watchHistoryRepository.save(watchHistory));
    }

    public Page<WatchHistoryResponse> getMyWatchHistory(Map<String, Object> params, Pageable pageable) {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        Users user = userRepository.findByUsername(name)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Specification<WatchHistory> predicate = predicateBuilder.buildPredicate(params, WatchHistory.class);
        Specification<WatchHistory> userFilter = (root, query, cb) -> cb.equal(root.get("user").get("id"),
                user.getId());

        return watchHistoryRepository.findAll(Specification.where(userFilter).and(predicate), pageable)
                .map(watchHistoryMapper::toWatchHistoryResponse);
    }

    public void deleteWatchHistory(int id) {
        if (!watchHistoryRepository.existsById(id)) {
            throw new AppException(ErrorCode.WATCH_HISTORY_NOT_EXISTED);
        }
        watchHistoryRepository.deleteById(id);
    }

    public void clearWatchHistory() {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        Users user = userRepository.findByUsername(name)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        watchHistoryRepository.deleteByUserId(user.getId());
    }
}

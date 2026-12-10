package com.livestream.video.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.livestream.video.dto.request.VideoCreationRequest;
import com.livestream.video.dto.request.VideoUpdateRequest;
import com.livestream.video.dto.response.VideoResponse;
import com.livestream.category.entity.Category;
import com.livestream.channel.entity.Channel;
import com.livestream.tag.entity.Tag;
import com.livestream.user.entity.Users;
import com.livestream.video.entity.Video;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.video.mapper.VideoMapper;
import com.livestream.category.repository.CategoryRepository;
import com.livestream.channel.repository.ChannelRepository;
import com.livestream.tag.repository.TagRepository;
import com.livestream.user.repository.UserRepository;
import com.livestream.video.repository.VideoRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VideoService {
    VideoRepository videoRepository;
    UserRepository userRepository;
    ChannelRepository channelRepository;
    CategoryRepository categoryRepository;
    TagRepository tagRepository;
    VideoMapper videoMapper;

    public VideoResponse createVideo(VideoCreationRequest request) {
        Channel channel = channelRepository.findById(request.getChannelId())
                .orElseThrow(() -> new AppException(ErrorCode.CHANNEL_NOT_EXISTED));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_EXISTED));

        Video video = videoMapper.toVideo(request);
        video.setChannel(channel);
        video.setCategory(category);
        video.setViews(0);
        video.setUploadedAt(LocalDateTime.now());

        // Add tags if provided
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            Set<Tag> tags = request.getTagIds().stream()
                    .map(tagId -> tagRepository.findById(tagId)
                            .orElseThrow(() -> new AppException(ErrorCode.TAG_NOT_EXISTED)))
                    .collect(Collectors.toSet());
            video.setTags(tags);
        } else {
            video.setTags(new HashSet<>());
        }

        return videoMapper.toVideoResponse(videoRepository.save(video));
    }

    public VideoResponse updateVideo(int id, VideoUpdateRequest request) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.VIDEO_NOT_EXISTED));

        videoMapper.updateVideo(video, request);

        // Update tags if provided
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            Set<Tag> tags = request.getTagIds().stream()
                    .map(tagId -> tagRepository.findById(tagId)
                            .orElseThrow(() -> new AppException(ErrorCode.TAG_NOT_EXISTED)))
                    .collect(Collectors.toSet());
            video.setTags(tags);
        }

        return videoMapper.toVideoResponse(videoRepository.save(video));
    }

    public VideoResponse incrementViewCount(int id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.VIDEO_NOT_EXISTED));
        video.setViews(video.getViews() + 1);
        return videoMapper.toVideoResponse(videoRepository.save(video));
    }

    public VideoResponse incrementLikeCount(int id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.VIDEO_NOT_EXISTED));
        video.setLikes(video.getLikes() + 1);
        return videoMapper.toVideoResponse(videoRepository.save(video));
    }

    public VideoResponse incrementDislikeCount(int id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.VIDEO_NOT_EXISTED));
        video.setDislikes(video.getDislikes() + 1);
        return videoMapper.toVideoResponse(videoRepository.save(video));
    }

    public VideoResponse getVideo(int id) {
        return videoMapper.toVideoResponse(
                videoRepository.findById(id)
                        .orElseThrow(() -> new AppException(ErrorCode.VIDEO_NOT_EXISTED)));
    }

    public Page<VideoResponse> getAllVideos(String keyWord, Pageable pageable) {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        Users user = userRepository.findByUsername(name)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if (keyWord.equals("trending")) {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
            return videoRepository.findTrendingVideos(cutoffDate, pageable)
                    .map(videoMapper::toVideoResponse);
        } else if (keyWord.equals("new")) {
            return videoRepository.findAllByOrderByUploadedAtDesc(pageable)
                    .map(videoMapper::toVideoResponse);
        } else if (keyWord.equals("following")) {
            return videoRepository.findAllByFollowerId(user.getId(), pageable)
                    .map(videoMapper::toVideoResponse);
        } else {
            return videoRepository.findAll(pageable)
                    .map(videoMapper::toVideoResponse);
        }
    }

    public Page<VideoResponse> getVideosByChannel(int channelId, Pageable pageable) {
        return videoRepository.findByChannelId(channelId, pageable)
                .map(videoMapper::toVideoResponse);
    }

    public Page<VideoResponse> getVideosByCategory(int categoryId, Pageable pageable) {
        return videoRepository.findByCategoryId(categoryId, pageable)
                .map(videoMapper::toVideoResponse);
    }

    public void deleteVideo(int id) {
        if (!videoRepository.existsById(id)) {
            throw new AppException(ErrorCode.VIDEO_NOT_EXISTED);
        }
        videoRepository.deleteById(id);
    }
}

package com.livestream.clip.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.livestream.clip.dto.request.ClipCreationRequest;
import com.livestream.clip.dto.response.ClipResponse;
import com.livestream.clip.entity.Clip;
import com.livestream.livestream.entity.Livestream;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.clip.mapper.ClipMapper;
import com.livestream.clip.repository.ClipRepository;
import com.livestream.livestream.repository.LivestreamRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClipService {
    ClipRepository clipRepository;
    LivestreamRepository livestreamRepository;
    ClipMapper clipMapper;

    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_READY = "READY";
    public static final String STATUS_FAILED = "FAILED";

    public ClipResponse createClip(ClipCreationRequest request) {
        Livestream livestream = livestreamRepository.findById(request.getLivestreamId())
                .orElseThrow(() -> new AppException(ErrorCode.LIVESTREAM_NOT_EXISTED));

        Clip clip = clipMapper.toClip(request);
        clip.setLivestream(livestream);
        clip.setChannel(livestream.getChannel());

        if (clip.getStatus() == null || clip.getStatus().isBlank()) {
            clip.setStatus(
                    clip.getVideoUrl() != null && !clip.getVideoUrl().isBlank() ? STATUS_READY : STATUS_PROCESSING);
        }

        return clipMapper.toClipResponse(clipRepository.save(clip));
    }

    /**
     * Cap nhat trang thai xu ly clip. Dung cho media worker / webhook cua he
     * thong transcoding khi clip xu ly xong (READY / FAILED).
     */
    public ClipResponse updateClipStatus(int id, String status, String videoUrl, String thumbnailUrl) {
        Clip clip = clipRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CLIP_NOT_EXISTED));

        if (status != null && !status.isBlank()) {
            clip.setStatus(status.toUpperCase());
        }
        if (videoUrl != null && !videoUrl.isBlank()) {
            clip.setVideoUrl(videoUrl);
        }
        if (thumbnailUrl != null && !thumbnailUrl.isBlank()) {
            clip.setThumbnailUrl(thumbnailUrl);
        }

        return clipMapper.toClipResponse(clipRepository.save(clip));
    }

    public Page<ClipResponse> getClipsByChannelAndStatus(int channelId, String status, Pageable pageable) {
        return clipRepository.findByChannelIdAndStatus(channelId, status, pageable)
                .map(clipMapper::toClipResponse);
    }

    public ClipResponse getClip(int id) {
        return clipMapper.toClipResponse(
                clipRepository.findById(id)
                        .orElseThrow(() -> new AppException(ErrorCode.CLIP_NOT_EXISTED)));
    }

    public Page<ClipResponse> getAllClips(Pageable pageable) {
        return clipRepository.findAll(pageable)
                .map(clipMapper::toClipResponse);
    }

    public Page<ClipResponse> getClipsByLivestream(int livestreamId, Pageable pageable) {
        return clipRepository.findByLivestreamId(livestreamId, pageable)
                .map(clipMapper::toClipResponse);
    }

    public Page<ClipResponse> getClipsByChannel(int channelId, Pageable pageable) {
        return clipRepository.findByChannelId(channelId, pageable)
                .map(clipMapper::toClipResponse);
    }

    public void deleteClip(int id) {
        if (!clipRepository.existsById(id)) {
            throw new AppException(ErrorCode.CLIP_NOT_EXISTED);
        }
        clipRepository.deleteById(id);
    }
}

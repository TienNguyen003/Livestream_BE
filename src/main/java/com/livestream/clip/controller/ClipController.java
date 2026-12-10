package com.livestream.clip.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.livestream.clip.dto.request.ClipCreationRequest;
import com.livestream.common.response.ApiResponse;
import com.livestream.clip.dto.response.ClipResponse;
import com.livestream.clip.service.ClipService;
import com.livestream.common.utils.PaginationUtil;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import jakarta.validation.Valid;

@RestController
@RequestMapping("${api.prefix}clips")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClipController {
    ClipService clipService;

    @PostMapping
    ApiResponse<ClipResponse> createClip(@Valid @RequestBody ClipCreationRequest request) {
        return ApiResponse.<ClipResponse>builder()
                .result(clipService.createClip(request))
                .build();
    }

    @GetMapping("/{id}")
    ApiResponse<ClipResponse> getClip(@PathVariable int id) {
        return ApiResponse.<ClipResponse>builder()
                .result(clipService.getClip(id))
                .build();
    }

    @GetMapping("/list")
    ApiResponse<List<ClipResponse>> getAllClips(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<ClipResponse> pageData = clipService.getAllClips(pageable);
        return ApiResponse.<List<ClipResponse>>builder()
                .result(pageData.getContent())
                .page(PaginationUtil.buildPageCustom(pageData, page))
                .build();
    }

    @GetMapping("/livestream/{livestreamId}")
    ApiResponse<Page<ClipResponse>> getClipsByLivestream(
            @PathVariable int livestreamId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return ApiResponse.<Page<ClipResponse>>builder()
                .result(clipService.getClipsByLivestream(livestreamId, pageable))
                .build();
    }

    @GetMapping("/channel/{channelId}")
    ApiResponse<List<ClipResponse>> getClipsByChannel(
            @PathVariable int channelId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<ClipResponse> pageData = clipService.getClipsByChannel(channelId, pageable);
        return ApiResponse.<List<ClipResponse>>builder()
                .result(pageData.getContent())
                .page(PaginationUtil.buildPageCustom(pageData, page))
                .build();
    }

    @DeleteMapping("/{id}")
    ApiResponse<Void> deleteClip(@PathVariable int id) {
        clipService.deleteClip(id);
        return ApiResponse.<Void>builder().build();
    }

    /**
     * Cap nhat trang thai xu ly clip (media worker / webhook transcoding).
     */
    @org.springframework.web.bind.annotation.PatchMapping("/{id}/status")
    ApiResponse<ClipResponse> updateClipStatus(
            @PathVariable int id,
            @RequestParam String status,
            @RequestParam(required = false) String videoUrl,
            @RequestParam(required = false) String thumbnailUrl) {
        return ApiResponse.<ClipResponse>builder()
                .result(clipService.updateClipStatus(id, status, videoUrl, thumbnailUrl))
                .build();
    }

    @GetMapping("/channel/{channelId}/status/{status}")
    ApiResponse<List<ClipResponse>> getClipsByChannelAndStatus(
            @PathVariable int channelId,
            @PathVariable String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<ClipResponse> pageData = clipService.getClipsByChannelAndStatus(channelId, status, pageable);
        return ApiResponse.<List<ClipResponse>>builder()
                .result(pageData.getContent())
                .page(PaginationUtil.buildPageCustom(pageData, page))
                .build();
    }
}

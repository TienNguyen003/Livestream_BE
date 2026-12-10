package com.livestream.livestream.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.livestream.livestream.dto.request.LivestreamCreationRequest;
import com.livestream.livestream.dto.request.LivestreamUpdateRequest;
import com.livestream.common.response.ApiResponse;
import com.livestream.livestream.dto.response.LivestreamResponse;
import com.livestream.livestream.service.LivestreamService;
import com.livestream.common.utils.PaginationUtil;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("${api.prefix}livestreams")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LivestreamController {
        LivestreamService livestreamService;

        @PostMapping
        ApiResponse<LivestreamResponse> createLivestream(@Valid @RequestBody LivestreamCreationRequest request) {
                return ApiResponse.<LivestreamResponse>builder()
                                .result(livestreamService.createLivestream(request))
                                .build();
        }

        @PutMapping("/{id}")
        ApiResponse<LivestreamResponse> updateLivestream(
                        @PathVariable int id,
                        @Valid @RequestBody LivestreamUpdateRequest request) {
                return ApiResponse.<LivestreamResponse>builder()
                                .result(livestreamService.updateLivestream(id, request))
                                .build();
        }

        @GetMapping("/{id}")
        ApiResponse<LivestreamResponse> getLivestream(@PathVariable int id) {
                return ApiResponse.<LivestreamResponse>builder()
                                .result(livestreamService.getLivestream(id))
                                .build();
        }

        @GetMapping("/list")
        ApiResponse<List<LivestreamResponse>> getAllLivestreams(
                        @RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "20") int limit) {
                Pageable pageable = PageRequest.of(page - 1, limit);
                Page<LivestreamResponse> pageData = livestreamService.getAllLivestreams(pageable);
                return ApiResponse.<List<LivestreamResponse>>builder()
                                .result(pageData.getContent())
                                .page(PaginationUtil.buildPageCustom(pageData, page))
                                .build();
        }

        @GetMapping("/channel/{channelId}")
        ApiResponse<List<LivestreamResponse>> getLivestreamsByChannel(
                        @PathVariable int channelId,
                        @RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "20") int limit) {
                Pageable pageable = PageRequest.of(page - 1, limit);
                Page<LivestreamResponse> pageData = livestreamService.getLivestreamsByChannel(channelId, pageable);
                return ApiResponse.<List<LivestreamResponse>>builder()
                                .result(pageData.getContent())
                                .page(PaginationUtil.buildPageCustom(pageData, page))
                                .build();
        }

        @GetMapping("/status/{status}")
        ApiResponse<List<LivestreamResponse>> getLivestreamsByStatus(
                        @PathVariable String status,
                        @RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "20") int limit) {
                Pageable pageable = PageRequest.of(page - 1, limit);
                Page<LivestreamResponse> pageData = livestreamService.getLivestreamsByStatus(status, pageable);
                return ApiResponse.<List<LivestreamResponse>>builder()
                                .result(pageData.getContent())
                                .page(PaginationUtil.buildPageCustom(pageData, page))
                                .build();
        }

        @PostMapping("/{id}/start")
        ApiResponse<LivestreamResponse> startLivestream(@PathVariable int id) {
                return ApiResponse.<LivestreamResponse>builder()
                                .result(livestreamService.startLivestream(id))
                                .message("Bắt đầu phát trực tiếp thành công")
                                .build();
        }

        @PostMapping("/{id}/end")
        ApiResponse<LivestreamResponse> endLivestream(@PathVariable int id) {
                return ApiResponse.<LivestreamResponse>builder()
                                .result(livestreamService.endLivestream(id))
                                .message("Kết thúc phát trực tiếp thành công")
                                .build();
        }

        @GetMapping("/category/{categoryId}")
        ApiResponse<List<LivestreamResponse>> getLivestreamsByCategory(
                        @PathVariable int categoryId,
                        @RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "20") int limit) {
                Pageable pageable = PageRequest.of(page - 1, limit);
                Page<LivestreamResponse> pageData = livestreamService.getLivestreamsByCategory(categoryId, pageable);
                return ApiResponse.<List<LivestreamResponse>>builder()
                                .result(pageData.getContent())
                                .page(PaginationUtil.buildPageCustom(pageData, page))
                                .build();
        }

        @DeleteMapping("/{id}")
        ApiResponse<Void> deleteLivestream(@PathVariable int id) {
                livestreamService.deleteLivestream(id);
                return ApiResponse.<Void>builder().build();
        }
}

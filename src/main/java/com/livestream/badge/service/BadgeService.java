package com.livestream.badge.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.livestream.badge.dto.request.AssignBadgeRequest;
import com.livestream.badge.dto.request.BadgeRequest;
import com.livestream.badge.dto.request.UpdateUserBadgeRequest;
import com.livestream.badge.dto.response.BadgeResponse;
import com.livestream.badge.dto.response.UserBadgeResponse;
import com.livestream.badge.entity.Badge;
import com.livestream.badge.entity.UserBadge;
import com.livestream.user.entity.Users;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.badge.mapper.BadgeMapper;
import com.livestream.badge.mapper.UserBadgeMapper;
import com.livestream.badge.repository.BadgeRepository;
import com.livestream.badge.repository.UserBadgeRepository;
import com.livestream.user.repository.UserRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeService {
    BadgeRepository badgeRepository;
    UserBadgeRepository userBadgeRepository;
    UserRepository userRepository;
    BadgeMapper badgeMapper;
    UserBadgeMapper userBadgeMapper;

    public BadgeResponse createBadge(BadgeRequest request) {
        if (badgeRepository.findByName(request.getName()).isPresent()) {
            throw new AppException(ErrorCode.BADGE_EXISTED);
        }

        Badge badge = badgeMapper.toBadge(request);
        return badgeMapper.toBadgeResponse(badgeRepository.save(badge));
    }

    public BadgeResponse updateBadge(int id, BadgeRequest request) {
        Badge badge = badgeRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.BADGE_NOT_EXISTED));

        badgeMapper.updateBadge(badge, request);
        return badgeMapper.toBadgeResponse(badgeRepository.save(badge));
    }

    public BadgeResponse getBadge(int id) {
        return badgeMapper.toBadgeResponse(
                badgeRepository.findById(id)
                        .orElseThrow(() -> new AppException(ErrorCode.BADGE_NOT_EXISTED)));
    }

    public Page<BadgeResponse> getAllBadges(Pageable pageable) {
        return badgeRepository.findAll(pageable)
                .map(badgeMapper::toBadgeResponse);
    }

    public List<BadgeResponse> getAllBadges() {
        return badgeRepository.findAll().stream()
                .map(badgeMapper::toBadgeResponse)
                .toList();
    }

    public void deleteBadge(int id) {
        if (!badgeRepository.existsById(id)) {
            throw new AppException(ErrorCode.BADGE_NOT_EXISTED);
        }
        badgeRepository.deleteById(id);
    }

    public UserBadgeResponse assignBadgeToUser(AssignBadgeRequest request) {
        Users user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Badge badge = badgeRepository.findById(request.getBadgeId())
                .orElseThrow(() -> new AppException(ErrorCode.BADGE_NOT_EXISTED));

        UserBadge userBadge = UserBadge.builder()
                .user(user)
                .badge(badge)
                .assignedAt(LocalDateTime.now())
                .currentValue(0)
                .build();

        return userBadgeMapper.toUserBadgeResponse(userBadgeRepository.save(userBadge));
    }

    public List<UserBadgeResponse> getUserBadges(int userId) {
        if (!userRepository.existsById(userId)) {
            throw new AppException(ErrorCode.USER_NOT_EXISTED);
        }

        return userBadgeRepository.findByUserId(userId).stream()
                .map(userBadgeMapper::toUserBadgeResponse)
                .toList();
    }

    public UserBadgeResponse updateUserBadge(UpdateUserBadgeRequest request) {
        UserBadge userBadge = userBadgeRepository.findById(request.getUserBadgeId())
                .orElseThrow(() -> new AppException(ErrorCode.BADGE_NOT_EXISTED));

        // Update progress
        Integer newValue = userBadge.getCurrentValue();
        if (request.getSetValue() != null) {
            newValue = Math.max(0, request.getSetValue());
        } else if (request.getDeltaValue() != null) {
            int base = (newValue == null) ? 0 : newValue;
            newValue = Math.max(0, base + request.getDeltaValue());
        }

        if (newValue != null) {
            Integer target = userBadge.getBadge().getTargetValue();
            if (target != null) {
                newValue = Math.min(newValue, target);
            }
            userBadge.setCurrentValue(newValue);

            // Auto-complete when reaching target
            if (target != null && newValue >= target) {
                userBadge.setIsCompleted(true);
                if (userBadge.getCompletedAt() == null) {
                    userBadge.setCompletedAt(LocalDateTime.now());
                }
            }
        }

        // Explicit completion toggle
        if (request.getIsCompleted() != null) {
            boolean completed = request.getIsCompleted();
            userBadge.setIsCompleted(completed);
            userBadge.setCompletedAt(completed ? LocalDateTime.now() : null);
        }

        return userBadgeMapper.toUserBadgeResponse(userBadgeRepository.save(userBadge));
    }
}

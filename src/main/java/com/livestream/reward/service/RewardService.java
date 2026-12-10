package com.livestream.reward.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.livestream.reward.dto.request.MissionCreateRequest;
import com.livestream.reward.dto.request.MissionUpdateRequest;
import com.livestream.reward.dto.response.MissionResponse;
import com.livestream.reward.dto.response.UserRewardResponse;
import com.livestream.gift.entity.Gift;
import com.livestream.reward.entity.Mission;
import com.livestream.reward.entity.UserMissionProgress;
import com.livestream.reward.entity.UserReward;
import com.livestream.user.entity.Users;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.reward.mapper.MissionMapper;
import com.livestream.reward.mapper.UserRewardMapper;
import com.livestream.gift.repository.GiftRepository;
import com.livestream.reward.repository.MissionRepository;
import com.livestream.reward.repository.UserMissionProgressRepository;
import com.livestream.reward.repository.UserRewardRepository;
import com.livestream.user.repository.UserRepository;
import com.livestream.wallet.service.WalletService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RewardService {
    MissionRepository missionRepository;
    UserMissionProgressRepository progressRepository;
    UserRewardRepository userRewardRepository;
    UserRepository userRepository;
    GiftRepository giftRepository;
    MissionMapper missionMapper;
    UserRewardMapper userRewardMapper;
    WalletService walletService;

    public Page<MissionResponse> listMissions(Pageable pageable) {
        return missionRepository.findAll(pageable).map(missionMapper::toMissionResponse);
    }

    public Page<MissionResponse> getMyMissions(Pageable pageable) {
        Users user = getCurrentUser();
        return progressRepository.findByUserId(user.getId(), pageable)
                .map(progress -> {
                    MissionResponse response = missionMapper.toMissionResponse(progress.getMission());
                    response.setStatus(progress.getStatus());
                    response.setProgressValue(progress.getProgressValue());
                    response.setCompletedAt(progress.getCompletedAt());
                    response.setClaimedAt(progress.getClaimedAt());
                    return response;
                });
    }

    public UserRewardResponse claimMission(String code) {
        Users user = getCurrentUser();
        Mission mission = missionRepository.findByCode(code)
                .orElseThrow(() -> new AppException(ErrorCode.MISSION_NOT_FOUND));

        UserMissionProgress progress = progressRepository
                .findByUserIdAndMissionId(user.getId(), mission.getId())
                .orElse(UserMissionProgress.builder()
                        .user(user)
                        .mission(mission)
                        .progressValue(mission.getTargetValue())
                        .status("COMPLETED")
                        .lastUpdatedAt(LocalDateTime.now())
                        .completedAt(LocalDateTime.now())
                        .build());

        if ("CLAIMED".equals(progress.getStatus())) {
            throw new AppException(ErrorCode.MISSION_ALREADY_CLAIMED);
        }
        if (!"COMPLETED".equals(progress.getStatus())) {
            throw new AppException(ErrorCode.MISSION_NOT_COMPLETED);
        }

        progress.setStatus("CLAIMED");
        progress.setClaimedAt(LocalDateTime.now());
        progressRepository.save(progress);

        // Create user reward record
        UserReward reward = userRewardRepository.save(UserReward.builder()
                .user(user)
                .mission(mission)
                .coinAmount(mission.getRewardCoins() == null ? BigDecimal.ZERO : mission.getRewardCoins())
                .gift(mission.getRewardGift())
                .status("CLAIMED")
                .claimedAt(LocalDateTime.now())
                .build());

        // Credit wallet
        if (reward.getCoinAmount() != null && reward.getCoinAmount().compareTo(BigDecimal.ZERO) > 0) {
            walletService.credit(user, reward.getCoinAmount(), "REWARD", "Nhận thưởng nhiệm vụ: " + mission.getCode(),
                    "WALLET");
        }

        return userRewardMapper.toUserRewardResponse(reward);
    }

    public UserRewardResponse dailyCheckin() {
        return claimMission("DAILY_CHECKIN");
    }

    // Admin CRUD Operations
    public MissionResponse createMission(MissionCreateRequest request) {
        if (missionRepository.existsByCode(request.getCode())) {
            throw new AppException(ErrorCode.MISSION_EXISTED);
        }

        Mission mission = Mission.builder()
                .code(request.getCode())
                .title(request.getTitle())
                .description(request.getDescription())
                .actionType(request.getActionType())
                .targetValue(request.getTargetValue())
                .rewardCoins(request.getRewardCoins())
                .startAt(request.getStartAt())
                .endAt(request.getEndAt())
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        if (request.getRewardGiftId() != null) {
            Gift gift = giftRepository.findById(request.getRewardGiftId())
                    .orElseThrow(() -> new AppException(ErrorCode.GIFT_NOT_EXISTED));
            mission.setRewardGift(gift);
        }

        return missionMapper.toMissionResponse(missionRepository.save(mission));
    }

    public MissionResponse updateMission(Long id, MissionUpdateRequest request) {
        Mission mission = missionRepository.findById(id.intValue())
                .orElseThrow(() -> new AppException(ErrorCode.MISSION_NOT_FOUND));

        if (request.getTitle() != null) {
            mission.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            mission.setDescription(request.getDescription());
        }
        if (request.getActionType() != null) {
            mission.setActionType(request.getActionType());
        }
        if (request.getTargetValue() != null) {
            mission.setTargetValue(request.getTargetValue());
        }
        if (request.getRewardCoins() != null) {
            mission.setRewardCoins(request.getRewardCoins());
        }
        if (request.getStartAt() != null) {
            mission.setStartAt(request.getStartAt());
        }
        if (request.getEndAt() != null) {
            mission.setEndAt(request.getEndAt());
        }
        if (request.getActive() != null) {
            mission.setActive(request.getActive());
        }
        if (request.getRewardGiftId() != null) {
            Gift gift = giftRepository.findById(request.getRewardGiftId())
                    .orElseThrow(() -> new AppException(ErrorCode.GIFT_NOT_EXISTED));
            mission.setRewardGift(gift);
        }

        mission.setUpdatedAt(LocalDateTime.now());
        return missionMapper.toMissionResponse(missionRepository.save(mission));
    }

    public void deleteMission(Long id) {
        Mission mission = missionRepository.findById(id.intValue())
                .orElseThrow(() -> new AppException(ErrorCode.MISSION_NOT_FOUND));
        missionRepository.delete(mission);
    }

    private Users getCurrentUser() {
        var context = SecurityContextHolder.getContext();
        String username = context.getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }
}

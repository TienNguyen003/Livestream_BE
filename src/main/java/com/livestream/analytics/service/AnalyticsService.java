package com.livestream.analytics.service;

import com.livestream.analytics.dto.response.AnalyticsResponse;
import com.livestream.analytics.dto.response.DashboardResponse;
import com.livestream.analytics.entity.ChannelAnalytics;
import com.livestream.channel.entity.Channel;
import com.livestream.user.entity.Users;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.analytics.repository.ChannelAnalyticsRepository;
import com.livestream.channel.repository.ChannelRepository;
import com.livestream.user.repository.UserRepository;
import com.livestream.subscription.repository.SubscriptionRepository;
import com.livestream.follower.repository.FollowerRepository;
import com.livestream.livestream.repository.LivestreamRepository;
import com.livestream.video.repository.VideoRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import com.livestream.analytics.dto.response.StreamStatsResponse;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AnalyticsService {
    ChannelAnalyticsRepository analyticsRepository;
    ChannelRepository channelRepository;
    UserRepository userRepository;
    SubscriptionRepository subscriptionRepository;
    FollowerRepository followerRepository;
    LivestreamRepository livestreamRepository;
    VideoRepository videoRepository;

    public DashboardResponse getMyDashboard() {
        var context = SecurityContextHolder.getContext();
        String username = context.getAuthentication().getName();
        Users user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Channel channel = channelRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.CHANNEL_NOT_EXISTED));

        return buildDashboard(channel.getId());
    }

    public DashboardResponse getChannelDashboard(int channelId) {
        if (!channelRepository.existsById(channelId)) {
            throw new AppException(ErrorCode.CHANNEL_NOT_EXISTED);
        }
        return buildDashboard(channelId);
    }

    public List<AnalyticsResponse> getAnalytics(int channelId, LocalDate startDate, LocalDate endDate) {
        if (!channelRepository.existsById(channelId)) {
            throw new AppException(ErrorCode.CHANNEL_NOT_EXISTED);
        }

        return analyticsRepository.findByChannelIdAndDateBetweenOrderByDateAsc(channelId, startDate, endDate)
                .stream()
                .map(this::toAnalyticsResponse)
                .collect(Collectors.toList());
    }

    /**
     * Thong ke chi tiet tung buoi livestream (duration, viewer cao nhat da ghi
     * nhan, trang thai) dua tren bang livestreams thuc te.
     */
    public List<com.livestream.analytics.dto.response.StreamStatsResponse> getStreamBreakdown(int channelId) {
        if (!channelRepository.existsById(channelId)) {
            throw new AppException(ErrorCode.CHANNEL_NOT_EXISTED);
        }

        return livestreamRepository.findByChannelId(channelId).stream()
                .map(livestream -> {
                    long duration = 0;
                    if (livestream.getStartedAt() != null) {
                        java.time.LocalDateTime end = livestream.getEndedAt() != null
                                ? livestream.getEndedAt()
                                : java.time.LocalDateTime.now();
                        duration = java.time.Duration.between(livestream.getStartedAt(), end).getSeconds();
                    }
                    return com.livestream.analytics.dto.response.StreamStatsResponse.builder()
                            .livestreamId(livestream.getId())
                            .title(livestream.getTitle())
                            .status(livestream.getStatus())
                            .visibility(livestream.getVisibility())
                            .viewersCount(livestream.getViewersCount())
                            .startedAt(livestream.getStartedAt())
                            .endedAt(livestream.getEndedAt())
                            .scheduledStartTime(livestream.getScheduledStartTime())
                            .durationSeconds(duration)
                            .build();
                })
                .sorted((a, b) -> Long.compare(b.getDurationSeconds(), a.getDurationSeconds()))
                .collect(Collectors.toList());
    }

    private DashboardResponse buildDashboard(int channelId) {
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new AppException(ErrorCode.CHANNEL_NOT_EXISTED));

        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate lastMonthStart = monthStart.minusMonths(1);
        LocalDate lastMonthEnd = monthStart.minusDays(1);

        // Get today's analytics
        ChannelAnalytics todayAnalytics = analyticsRepository
                .findByChannelIdAndDate(channelId, today)
                .orElse(createEmptyAnalytics());

        // Get this month's analytics
        List<ChannelAnalytics> monthAnalytics = analyticsRepository
                .findByChannelIdAndDateBetweenOrderByDateAsc(channelId, monthStart, today);

        // Get last month's analytics for growth rate
        List<ChannelAnalytics> lastMonthAnalytics = analyticsRepository
                .findByChannelIdAndDateBetweenOrderByDateAsc(channelId, lastMonthStart, lastMonthEnd);

        // Calculate totals
        Double totalRevenue = analyticsRepository.getTotalRevenueByChannelId(channelId);
        Integer totalViews = analyticsRepository.getTotalViewsByChannelId(channelId);

        int monthViews = monthAnalytics.stream().mapToInt(ChannelAnalytics::getTotalViews).sum();
        int monthFollowers = monthAnalytics.stream().mapToInt(ChannelAnalytics::getTotalFollowers).sum();
        int monthSubscribers = monthAnalytics.stream().mapToInt(ChannelAnalytics::getTotalSubscribers).sum();
        double monthRevenue = monthAnalytics.stream().mapToDouble(ChannelAnalytics::getTotalRevenue).sum();

        int lastMonthViews = lastMonthAnalytics.stream().mapToInt(ChannelAnalytics::getTotalViews).sum();
        double lastMonthRevenue = lastMonthAnalytics.stream().mapToDouble(ChannelAnalytics::getTotalRevenue).sum();
        int lastMonthFollowers = lastMonthAnalytics.stream().mapToInt(ChannelAnalytics::getTotalFollowers).sum();

        // Calculate growth rates
        double viewsGrowthRate = calculateGrowthRate(monthViews, lastMonthViews);
        double revenueGrowthRate = calculateGrowthRate(monthRevenue, lastMonthRevenue);
        double followersGrowthRate = calculateGrowthRate(monthFollowers, lastMonthFollowers);

        long actualSubscribers = subscriptionRepository.countBySubscriptionPackage_Channel_Id(channelId);
        long actualFollowers = followerRepository.countByChannelId(channelId);
        long effectiveFollowers = actualFollowers > 0 ? actualFollowers : channel.getFollowersCount();

        String topVideoTitle = videoRepository.findFirstByChannelIdOrderByViewsDesc(channelId)
                .map(v -> v.getTitle())
                .orElse("Chưa có video nổi bật");

        String topLiveTitle = livestreamRepository.findFirstByChannelIdOrderByViewersCountDesc(channelId)
                .map(l -> l.getTitle())
                .orElse("Chưa có livestream");

        return DashboardResponse.builder()
                .totalFollowers((int) effectiveFollowers)
                .totalSubscribers((int) actualSubscribers)
                .totalViews(totalViews != null ? totalViews : monthViews)
                .totalRevenue(totalRevenue != null ? totalRevenue : monthRevenue)
                .todayViews(todayAnalytics.getTotalViews())
                .todayFollowers(todayAnalytics.getTotalFollowers())
                .todaySubscribers(todayAnalytics.getTotalSubscribers())
                .todayRevenue(todayAnalytics.getTotalRevenue())
                .monthViews(monthViews)
                .monthFollowers(monthFollowers)
                .monthSubscribers(monthSubscribers)
                .monthRevenue(monthRevenue)
                .viewsGrowthRate(viewsGrowthRate)
                .followersGrowthRate(followersGrowthRate)
                .revenueGrowthRate(revenueGrowthRate)
                .topVideo(topVideoTitle)
                .topLivestream(topLiveTitle)
                .build();
    }

    private double calculateGrowthRate(double current, double previous) {
        if (previous == 0)
            return 0.0;
        return ((current - previous) / previous) * 100;
    }

    private ChannelAnalytics createEmptyAnalytics() {
        return ChannelAnalytics.builder()
                .totalViews(0)
                .totalFollowers(0)
                .totalSubscribers(0)
                .totalRevenue(0.0)
                .peakConcurrentViewers(0)
                .totalStreamTime(0)
                .totalGiftsReceived(0)
                .averageWatchTime(0.0)
                .build();
    }

    private AnalyticsResponse toAnalyticsResponse(ChannelAnalytics analytics) {
        return AnalyticsResponse.builder()
                .date(analytics.getDate())
                .totalViews(analytics.getTotalViews())
                .totalFollowers(analytics.getTotalFollowers())
                .totalSubscribers(analytics.getTotalSubscribers())
                .totalRevenue(analytics.getTotalRevenue())
                .peakConcurrentViewers(analytics.getPeakConcurrentViewers())
                .totalStreamTime(analytics.getTotalStreamTime())
                .totalGiftsReceived(analytics.getTotalGiftsReceived())
                .averageWatchTime(analytics.getAverageWatchTime())
                .build();
    }
}

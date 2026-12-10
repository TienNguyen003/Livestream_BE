package com.livestream.subscription.dto.response;

import java.time.LocalDateTime;

import com.livestream.user.dto.response.UserResponse;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import com.livestream.channelsubpackage.dto.response.SubscriptionPackageResponse;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubscriptionResponse {
    int id;
    UserResponse user;
    SubscriptionPackageResponse subscriptionPackage;
    LocalDateTime startedAt;
    int months;
    String status;
    LocalDateTime nextBillingAt;
    LocalDateTime endedAt;
}

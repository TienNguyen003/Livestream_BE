package com.livestream.subscription.mapper;

import org.mapstruct.Mapper;

import com.livestream.subscription.dto.request.SubscriptionRequest;
import com.livestream.subscription.dto.response.SubscriptionResponse;
import com.livestream.subscription.entity.Subscription;
import com.livestream.user.mapper.UserMapper;
import com.livestream.channelsubpackage.mapper.SubscriptionPackageMapper;

@Mapper(componentModel = "spring", uses = { UserMapper.class, SubscriptionPackageMapper.class })
public interface SubscriptionMapper {
    Subscription toSubscription(SubscriptionRequest request);

    SubscriptionResponse toSubscriptionResponse(Subscription subscription);
}

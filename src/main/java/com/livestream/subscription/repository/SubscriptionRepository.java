package com.livestream.subscription.repository;

import com.livestream.subscription.entity.Subscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Integer> {
    Page<Subscription> findByUserId(int userId, Pageable pageable);

    Page<Subscription> findBySubscriptionPackage_Channel_Id(int channelId, Pageable pageable);

    Optional<Subscription> findByUserIdAndSubscriptionPackage_Id(int userId, int packageId);
    long countBySubscriptionPackage_Channel_Id(int channelId);


    Optional<Subscription> findByUserId(int userId, int channelId);
}

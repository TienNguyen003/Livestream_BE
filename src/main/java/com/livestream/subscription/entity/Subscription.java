package com.livestream.subscription.entity;

import java.time.LocalDateTime;

import com.livestream.user.entity.Users;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import com.livestream.channelsubpackage.entity.SubscriptionPackage;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "subscriptions")
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    Users user;

    @ManyToOne
    @JoinColumn(name = "package_id", nullable = false)
    SubscriptionPackage subscriptionPackage;

    LocalDateTime startedAt;

    int months;

    // ACTIVE, CANCELED, EXPIRED, PAST_DUE
    String status;

    @Column(nullable = false)
    @Builder.Default
    boolean autoRenew = true;

    LocalDateTime nextBillingAt;

    LocalDateTime endedAt;

    LocalDateTime createdAt;

    LocalDateTime updatedAt;
}

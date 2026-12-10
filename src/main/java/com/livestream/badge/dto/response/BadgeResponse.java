package com.livestream.badge.dto.response;

import com.livestream.badge.entity.BadgeCategory;
import com.livestream.badge.entity.BadgeRarity;
import com.livestream.gift.entity.Gift;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BadgeResponse {
    int id;

    String name;

    String iconUrl;

    String description;

    BadgeCategory category;

    BadgeRarity rarity;

    Integer targetValue;

    String color;

    Gift gift;
}

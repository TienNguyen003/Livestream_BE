package com.livestream.badge.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.livestream.badge.entity.BadgeCategory;
import com.livestream.badge.entity.BadgeRarity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BadgeRequest {
    @NotBlank
    @Size(max = 255)
    String name;

    @Size(max = 1024)
    String iconUrl;

    @Size(max = 5000)
    String description;

    @NotNull
    BadgeCategory category;

    @NotNull
    BadgeRarity rarity;

    Integer targetValue;

    @Size(max = 7)
    String color;

    @JsonProperty("gift_id")
    @NotNull
    @Positive
    int giftId;
}

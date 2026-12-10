package com.livestream.topuppackage.mapper;

import com.livestream.topuppackage.dto.request.TopUpPackageRequest;
import com.livestream.topuppackage.dto.response.TopUpPackageResponse;
import com.livestream.topuppackage.entity.TopUpPackage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TopUpPackageMapper {
    TopUpPackage toTopUpPackage(TopUpPackageRequest request);

    @Mapping(target = "totalCoins", expression = "java(topUpPackage.getBaseCoins().add(topUpPackage.getBonusCoins()))")
    TopUpPackageResponse toTopUpPackageResponse(TopUpPackage topUpPackage);

    void updateTopUpPackage(@MappingTarget TopUpPackage topUpPackage, TopUpPackageRequest request);
}

package com.livestream.wallet.mapper;

import com.livestream.wallet.dto.response.WalletResponse;
import com.livestream.wallet.entity.Wallet;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WalletMapper {
    WalletResponse toWalletResponse(Wallet wallet);
}

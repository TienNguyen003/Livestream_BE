package com.livestream.payment.mapper;

import com.livestream.payment.dto.response.TransactionResponse;
import com.livestream.payment.entity.Transaction;
import com.livestream.user.mapper.UserMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { UserMapper.class })
public interface TransactionMapper {
    TransactionResponse toTransactionResponse(Transaction transaction);
}

package com.livestream.wallet.service;

import com.livestream.wallet.dto.response.WalletResponse;
import com.livestream.payment.entity.Transaction;
import com.livestream.user.entity.Users;
import com.livestream.wallet.entity.Wallet;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.wallet.mapper.WalletMapper;
import com.livestream.payment.repository.TransactionRepository;
import com.livestream.user.repository.UserRepository;
import com.livestream.wallet.repository.WalletRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WalletService {
    WalletRepository walletRepository;
    UserRepository userRepository;
    TransactionRepository transactionRepository;
    WalletMapper walletMapper;

    public WalletResponse getMyWallet() {
        Users user = getCurrentUser();
        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseGet(() -> walletRepository.save(Wallet.builder()
                        .user(user)
                        .balance(BigDecimal.ZERO)
                        .lockedBalance(BigDecimal.ZERO)
                        .currency("Xu")
                        .updatedAt(LocalDateTime.now())
                        .build()));
        return walletMapper.toWalletResponse(wallet);
    }

    public void credit(Users user, BigDecimal amount, String type, String description, String paymentMethod) {
        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.WALLET_NOT_FOUND));
        wallet.setBalance(wallet.getBalance().add(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);

        

        transactionRepository.save(Transaction.builder()
                .user(user)
                .transactionType(type)
                .amount(amount.doubleValue())
                .currency(wallet.getCurrency())
                .paymentMethod(paymentMethod)
                .status("COMPLETED")
                .description(description)
                .createdAt(LocalDateTime.now())
                .completedAt(LocalDateTime.now())
                .build());
    }

    public void debit(Users user, BigDecimal amount, String type, String description, String paymentMethod, String referenceType, String referenceId) {
        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.WALLET_NOT_FOUND));
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_BALANCE);
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);

        transactionRepository.save(Transaction.builder()
                .user(user)
                .transactionType(type)
                .amount(amount.doubleValue())
                .currency(wallet.getCurrency())
                .paymentMethod(paymentMethod)
                .status("COMPLETED")
                .description(description)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .createdAt(LocalDateTime.now())
                .completedAt(LocalDateTime.now())
                .build());
    }

    private Users getCurrentUser() {
        var context = SecurityContextHolder.getContext();
        String username = context.getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }
}

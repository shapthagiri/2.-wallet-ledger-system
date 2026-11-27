package com.wallet.account;

import com.wallet.account.dto.WalletResponse;
import com.wallet.user.User;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private WalletAccountRepository walletAccountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void shouldReturnWalletWhenWalletExists() {

        // Arrange
        User user = new User(
                "test@example.com",
                "hashed-password"
        );

        WalletAccount wallet = new WalletAccount(user);
        UUID userId = user.getId();

        when(walletAccountRepository.findByUser_Id(userId))
                .thenReturn(Optional.of(wallet));

        // Act
        WalletResponse response = accountService.getMyWallet(userId);

        // Assert
        Assertions.assertEquals(wallet.getId(), response.walletId());
        Assertions.assertEquals(new BigDecimal("0.00"), response.balance());
        Assertions.assertEquals("INR", response.currency());
        Assertions.assertEquals("ACTIVE", response.status());
        Assertions.assertEquals(wallet.getCreatedAt(), response.createdAt());
    }

    @Test
    void shouldThrowExceptionWhenWalletDoesNotExist() {

        // Arrange
        UUID userId = UUID.randomUUID();

        when(walletAccountRepository.findByUser_Id(userId))
                .thenReturn(Optional.empty());

        // Act & Assert
        Assertions.assertThrows(
                WalletNotFoundException.class,
                () -> accountService.getMyWallet(userId)
        );
    }

}
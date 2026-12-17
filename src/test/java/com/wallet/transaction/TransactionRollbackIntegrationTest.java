
package com.wallet.transaction;

import com.wallet.account.WalletAccount;
import com.wallet.account.WalletAccountRepository;
import com.wallet.idempotency.IdempotencyOperation;
import com.wallet.idempotency.IdempotencyRecordRepository;
import com.wallet.transaction.dto.WithdrawRequest;
import com.wallet.user.UserService;
import com.wallet.user.dto.RegisterRequest;
import com.wallet.user.dto.RegisterResponse;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
class TransactionRollbackIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private WalletAccountRepository walletAccountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private IdempotencyRecordRepository idempotencyRecordRepository;

    @Container
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16")
                    .withDatabaseName("wallet_test")
                    .withUsername("test_user")
                    .withPassword("test_password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void shouldRollbackEntireWithdrawalWhenBalanceIsInsufficient() {

        // 1. Register a new user.
        String email = "rollback-" + UUID.randomUUID() + "@example.com";

        RegisterResponse registeredUser = userService.register(
                new RegisterRequest(email, "Test@12345")
        );

        UUID userId = registeredUser.id();

        // 2. Retrieve the newly created wallet.
        WalletAccount wallet = walletAccountRepository
                .findByUser_Id(userId)
                .orElseThrow();

        // Verify initial balance.
        assertEquals(
                0,
                wallet.getBalance().compareTo(BigDecimal.ZERO)
        );

        // 3. Prepare a withdrawal greater than the available balance.
        String key = "failed-withdrawal-" + UUID.randomUUID();

        WithdrawRequest request = new WithdrawRequest(
                new BigDecimal("500.00"),
                "Insufficient balance test"
        );

        // 4. Attempt the withdrawal.
        assertThrows(
                InsufficientBalanceException.class,
                () -> transactionService.withdraw(userId, key, request)
        );

        // 5. Verify wallet balance was not changed.
        WalletAccount walletAfterFailure = walletAccountRepository
                .findByUser_Id(userId)
                .orElseThrow();

        assertEquals(
                0,
                walletAfterFailure.getBalance().compareTo(BigDecimal.ZERO)
        );

        // 6. Verify no transaction was created.
        long transactionCount = transactionService
                .getMyTransactions(userId, 0, 10)
                .totalElements();

        assertEquals(0, transactionCount);

        // 7. Verify the idempotency record was rolled back.
        assertTrue(
                idempotencyRecordRepository
                        .findByUserIdAndOperationAndIdempotencyKey(
                                userId,
                                IdempotencyOperation.WITHDRAWAL,
                                key
                        )
                        .isEmpty()
        );
    }
}


package com.wallet.transaction;

import com.wallet.account.WalletAccount;
import com.wallet.account.WalletAccountRepository;
import com.wallet.transaction.dto.DepositRequest;
import com.wallet.transaction.dto.DepositResponse;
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
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
class TransactionConcurrencyIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private WalletAccountRepository walletAccountRepository;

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
    void shouldCreditWalletOnlyOnceForConcurrentDeposits() throws Exception {

        // 1. Register a real user and create their wallet.
        String email = "deposit-concurrency-" + UUID.randomUUID()
                + "@example.com";

        RegisterResponse registeredUser = userService.register(
                new RegisterRequest(email, "Test@12345")
        );

        UUID userId = registeredUser.id();

        // 2. Prepare the same deposit request for both threads.
        String idempotencyKey = "deposit-" + UUID.randomUUID();

        DepositRequest request = new DepositRequest(
                new BigDecimal("500.00"),
                "Concurrent deposit test"
        );

        // 3. Coordinate both requests to start together.
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {

            // 4. Submit the first deposit request.
            Future<DepositResponse> firstFuture = executor.submit(() -> {
                ready.countDown();
                await(start);

                return transactionService.deposit(
                        userId,
                        idempotencyKey,
                        request
                );
            });

            // 5. Submit the second deposit request.
            Future<DepositResponse> secondFuture = executor.submit(() -> {
                ready.countDown();
                await(start);

                return transactionService.deposit(
                        userId,
                        idempotencyKey,
                        request
                );
            });

            // 6. Wait until both threads are ready.
            assertTrue(
                    ready.await(10, TimeUnit.SECONDS),
                    "Both requests did not become ready"
            );

            // Release both threads.
            start.countDown();

            // 7. Wait for both deposits to finish.
            DepositResponse firstResponse =
                    firstFuture.get(30, TimeUnit.SECONDS);

            DepositResponse secondResponse =
                    secondFuture.get(30, TimeUnit.SECONDS);

            // 8. Verify both responses refer to the same transaction.
            assertNotNull(firstResponse.transactionId());

            assertEquals(
                    firstResponse.transactionId(),
                    secondResponse.transactionId()
            );

            assertEquals(
                    0,
                    firstResponse.walletBalance().compareTo(
                            new BigDecimal("500.00")
                    )
            );

            // 9. Verify the actual wallet balance in PostgreSQL.
            WalletAccount wallet = walletAccountRepository
                    .findByUser_Id(userId)
                    .orElseThrow();

            assertEquals(
                    0,
                    wallet.getBalance().compareTo(
                            new BigDecimal("500.00")
                    )
            );

            // 10. Verify only one transaction was persisted.
            long transactionCount = transactionService
                    .getMyTransactions(userId, 0, 10)
                    .totalElements();

            assertEquals(1, transactionCount);

        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting for latch");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        }
    }
}

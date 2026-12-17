
package com.wallet.idempotency;

import com.wallet.user.User;
import com.wallet.user.UserRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
class IdempotencyConcurrencyIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private IdempotencyService idempotencyService;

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

    // Response returned by our simulated business operation.
    record TestResponse(String transactionId, String amount) {}

    @Test
    void shouldExecuteBusinessOperationOnlyOnceForConcurrentRequests()
            throws Exception {

        // 1. Create a real user in PostgreSQL.
        String email = "concurrency-" + UUID.randomUUID() + "@example.com";

        User user = userRepository.saveAndFlush(
                new User(email, "test-password-hash")
        );

        UUID userId = user.getId();

        // 2. Prepare the same request details for both threads.
        String key = "concurrent-deposit-" + UUID.randomUUID();
        String requestHash = "same-request-hash";

        // 3. Track how many times the business operation executes.
        AtomicInteger executionCount = new AtomicInteger(0);

        // 4. Coordinate the two threads.
        CountDownLatch firstActionEntered = new CountDownLatch(1);
        CountDownLatch releaseFirstAction = new CountDownLatch(1);
        CountDownLatch secondRequestStarted = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {

            // 5. First request claims the key and pauses inside its action.
            Future<TestResponse> firstFuture = executor.submit(() ->
                    idempotencyService.execute(
                            userId,
                            IdempotencyOperation.DEPOSIT,
                            key,
                            requestHash,
                            200,
                            TestResponse.class,
                            () -> {
                                executionCount.incrementAndGet();

                                firstActionEntered.countDown();

                                await(releaseFirstAction);

                                return new TestResponse(
                                        "TXN-123",
                                        "500.00"
                                );
                            }
                    )
            );

            // Ensure the first request has entered its business operation.
            assertTrue(
                    firstActionEntered.await(10, TimeUnit.SECONDS),
                    "First request did not enter its action"
            );

            // 6. Start the second request using the same key.
            Future<TestResponse> secondFuture = executor.submit(() -> {

                secondRequestStarted.countDown();

                return idempotencyService.execute(
                        userId,
                        IdempotencyOperation.DEPOSIT,
                        key,
                        requestHash,
                        200,
                        TestResponse.class,
                        () -> {
                            executionCount.incrementAndGet();

                            return new TestResponse(
                                    "TXN-456",
                                    "500.00"
                            );
                        }
                );
            });

            assertTrue(
                    secondRequestStarted.await(10, TimeUnit.SECONDS),
                    "Second request did not start"
            );

            // 7. Allow the first request to finish and commit.
            releaseFirstAction.countDown();

            // 8. Wait for both requests to complete.
            TestResponse firstResponse =
                    firstFuture.get(15, TimeUnit.SECONDS);

            TestResponse secondResponse =
                    secondFuture.get(15, TimeUnit.SECONDS);

            // 9. Verify both requests received the same response.
            assertEquals(firstResponse, secondResponse);

            assertEquals("TXN-123", secondResponse.transactionId());

            // 10. Verify the business operation ran exactly once.
            assertEquals(1, executionCount.get());

        } finally {

            // Prevent a waiting thread from being left behind.
            releaseFirstAction.countDown();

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

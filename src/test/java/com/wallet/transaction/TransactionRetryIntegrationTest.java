
package com.wallet.transaction;

import com.jayway.jsonpath.JsonPath;
import com.wallet.account.WalletAccount;
import com.wallet.account.WalletAccountRepository;
import com.wallet.auth.dto.LoginRequest;
import com.wallet.user.dto.RegisterRequest;
import com.wallet.transaction.TransactionRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TransactionRetryIntegrationTest {

    @Container
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16")
                    .withDatabaseName("wallet_test")
                    .withUsername("test_user")
                    .withPassword("test_password");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WalletAccountRepository walletAccountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void shouldReplayDepositResponseWhenClientRetriesAfterSuccessfulCommit()
            throws Exception {

        // 1. Register a new user through the actual HTTP endpoint.
        String email = "retry-" + UUID.randomUUID() + "@example.com";
        String password = "Test@12345";

        String registrationJson = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        MvcResult registrationResult = mockMvc.perform(
                        post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(registrationJson)
                )
                .andExpect(status().isCreated())
                .andReturn();

        String registrationResponse =
                registrationResult.getResponse().getContentAsString();

        String userIdValue =
                JsonPath.read(registrationResponse, "$.id");

        UUID userId = UUID.fromString(userIdValue);

        // 2. Log in through the actual HTTP endpoint.
        String loginJson = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        MvcResult loginResult = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginJson)
                )
                .andExpect(status().isOk())
                .andReturn();

        String loginResponse =
                loginResult.getResponse().getContentAsString();

        String accessToken =
                JsonPath.read(loginResponse, "$.accessToken");

        assertNotNull(accessToken);

        // 3. Prepare the deposit request.
        String idempotencyKey = UUID.randomUUID().toString();

        String depositJson = """
                {
                    "amount": 500.00,
                    "description": "HTTP retry integration test"
                }
                """;

        // 4. First request: deposit ₹500.
        MvcResult firstResult = mockMvc.perform(
                        post("/api/v1/transactions/deposit")
                                .header(
                                        "Authorization",
                                        "Bearer " + accessToken
                                )
                                .header("Idempotency-Key", idempotencyKey)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(depositJson)
                )
                .andExpect(status().isOk())
                .andReturn();

        String firstResponse =
                firstResult.getResponse().getContentAsString();

        String firstTransactionId =
                JsonPath.read(firstResponse, "$.transactionId");

        // 5. Simulate a retry using the exact same request.
        MvcResult retryResult = mockMvc.perform(
                        post("/api/v1/transactions/deposit")
                                .header(
                                        "Authorization",
                                        "Bearer " + accessToken
                                )
                                .header("Idempotency-Key", idempotencyKey)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(depositJson)
                )
                .andExpect(status().isOk())
                .andReturn();

        String retryResponse =
                retryResult.getResponse().getContentAsString();

        String retryTransactionId =
                JsonPath.read(retryResponse, "$.transactionId");

        // 6. Both responses must refer to the same transaction.
        assertEquals(firstTransactionId, retryTransactionId);

        // 7. Verify the actual wallet balance in PostgreSQL.
        WalletAccount wallet = walletAccountRepository
                .findByUser_Id(userId)
                .orElseThrow();

        assertEquals(
                0,
                new BigDecimal("500.00").compareTo(wallet.getBalance())
        );

        // 8. Verify only one transaction was created.
        long transactionCount = transactionRepository
                .findByWallet_User_IdOrderByCreatedAtDesc(
                        userId,
                        PageRequest.of(0, 10)
                )
                .getTotalElements();

        assertEquals(1, transactionCount);
    }


    @Test
    void shouldRejectDifferentRequestWithSameIdempotencyKey()
            throws Exception {

        // 1. Register a new user.
        String email = "conflict-" + UUID.randomUUID() + "@example.com";
        String password = "Test@12345";

        String registrationJson = """
            {
                "email": "%s",
                "password": "%s"
            }
            """.formatted(email, password);

        MvcResult registrationResult = mockMvc.perform(
                        post("/api/v1/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(registrationJson)
                )
                .andExpect(status().isCreated())
                .andReturn();

        String registrationResponse =
                registrationResult.getResponse().getContentAsString();

        String userIdValue =
                JsonPath.read(registrationResponse, "$.id");

        UUID userId = UUID.fromString(userIdValue);

        // 2. Log in and obtain JWT.
        String loginJson = """
            {
                "email": "%s",
                "password": "%s"
            }
            """.formatted(email, password);

        MvcResult loginResult = mockMvc.perform(
                        post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginJson)
                )
                .andExpect(status().isOk())
                .andReturn();

        String loginResponse =
                loginResult.getResponse().getContentAsString();

        String accessToken =
                JsonPath.read(loginResponse, "$.accessToken");

        // 3. Generate one idempotency key.
        String idempotencyKey = UUID.randomUUID().toString();

        // 4. First request: deposit ₹500.
        String firstDepositJson = """
            {
                "amount": 500.00,
                "description": "Idempotency conflict test"
            }
            """;

        mockMvc.perform(
                        post("/api/v1/transactions/deposit")
                                .header("Authorization", "Bearer " + accessToken)
                                .header("Idempotency-Key", idempotencyKey)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(firstDepositJson)
                )
                .andExpect(status().isOk());

        // 5. Second request: same key, but deposit ₹1000.
        String secondDepositJson = """
            {
                "amount": 1000.00,
                "description": "Idempotency conflict test"
            }
            """;

        mockMvc.perform(
                        post("/api/v1/transactions/deposit")
                                .header("Authorization", "Bearer " + accessToken)
                                .header("Idempotency-Key", idempotencyKey)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(secondDepositJson)
                )
                .andExpect(status().isConflict());

        // 6. Verify wallet balance is still ₹500.
        WalletAccount wallet = walletAccountRepository
                .findByUser_Id(userId)
                .orElseThrow();

        assertEquals(
                0,
                new BigDecimal("500.00").compareTo(wallet.getBalance())
        );

        // 7. Verify only one transaction exists.
        long transactionCount = transactionRepository
                .findByWallet_User_IdOrderByCreatedAtDesc(
                        userId,
                        PageRequest.of(0, 10)
                )
                .getTotalElements();

        assertEquals(1, transactionCount);
    }

}

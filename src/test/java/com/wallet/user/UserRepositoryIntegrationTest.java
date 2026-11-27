
package com.wallet.user;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.transaction.TestTransaction;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.UUID;
import jakarta.persistence.EntityManager;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.wallet.account.WalletAccount;
import com.wallet.account.WalletAccountRepository;
import com.wallet.user.dto.RegisterRequest;
import com.wallet.user.dto.RegisterResponse;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
@SpringBootTest
class UserRepositoryIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private UserService userService;

    @MockitoSpyBean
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
    @Transactional
    void shouldSaveAndRetrieveUser() {

        // 1. Create a unique email for this test
        String email = "integration-" + UUID.randomUUID() + "@example.com";

        // 2. Create a User entity
        User user = new User(email, "test-password-hash");

        // 3. Save the user into PostgreSQL
        User savedUser = userRepository.saveAndFlush(user);
        entityManager.clear();

        // 4. Retrieve the user using email
        var foundUser = userRepository.findByEmail(email);

        // 5. Verify the result
        assertTrue(foundUser.isPresent());
        assertNotNull(savedUser.getId());
        assertEquals(savedUser.getId(), foundUser.get().getId());
        assertEquals(email, foundUser.get().getEmail());
    }


    @Test
    @Transactional
    void shouldRejectDuplicateEmailAtDatabaseLevel() {

        String email = "duplicate@example.com";

        // First user: should be saved successfully
        User firstUser = new User(email, "hash-one");
        userRepository.saveAndFlush(firstUser);

        // Second user: uses the same email
        User secondUser = new User(email, "hash-two");

        // Database should reject the duplicate email
        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(secondUser)
        );
    }

    @Test
    @Transactional
    void shouldRollbackUserInsertion() {

        String email = "rollback@example.com";

        User user = new User(email, "test-password-hash");

        // Save user inside the current transaction
        userRepository.saveAndFlush(user);

        // Verify the user exists within this transaction
        assertTrue(userRepository.findByEmail(email).isPresent());

        // Explicitly roll back the transaction
        TestTransaction.flagForRollback();
        TestTransaction.end();

        // Verify the user no longer exists
        assertTrue(userRepository.findByEmail(email).isEmpty());
    }

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void shouldCreateWalletWhenUserRegisters() {

        // Arrange: Prepare registration details
        String email = "wallet-" + UUID.randomUUID() + "@example.com";

        RegisterRequest request = new RegisterRequest(
                email,
                "Test@12345"
        );

        // Act: Execute the actual registration workflow
        RegisterResponse response = userService.register(request);

        // Force pending database changes to be executed
        entityManager.flush();

        // Clear the persistence context
        entityManager.clear();

        // Assert 1: Verify user was saved
        User savedUser = userRepository.findByEmail(email)
                .orElseThrow();

        assertEquals(response.id(), savedUser.getId());

        // Assert 2: Retrieve the wallet belonging to this user
        WalletAccount savedWallet = entityManager.createQuery(
                        "SELECT w FROM WalletAccount w WHERE w.user.id = :userId",
                        WalletAccount.class
                )
                .setParameter("userId", savedUser.getId())
                .getSingleResult();

        // Assert 3: Verify wallet details
        assertNotNull(savedWallet.getId());
        assertEquals(savedUser.getId(), savedWallet.getUser().getId());
        assertEquals("INR", savedWallet.getCurrency());
        assertEquals(0, savedWallet.getBalance().compareTo(
                new java.math.BigDecimal("0.00")
        ));
        assertEquals("ACTIVE", savedWallet.getStatus().name());
    }

    @Test
    void shouldRollbackUserRegistrationWhenWalletCreationFails() {

        // Arrange
        String email = "rollback-" + UUID.randomUUID() + "@example.com";

        RegisterRequest request = new RegisterRequest(
                email,
                "Test@12345"
        );

        long walletCountBefore = walletAccountRepository.count();

        // Simulate wallet persistence failure
        doThrow(new RuntimeException("Simulated wallet save failure"))
                .when(walletAccountRepository)
                .save(any(WalletAccount.class));

        // Act & Assert
        assertThrows(
                RuntimeException.class,
                () -> userService.register(request)
        );

        // Verify wallet creation was attempted
        verify(walletAccountRepository).save(any(WalletAccount.class));

        // Verify user registration was rolled back
        assertTrue(userRepository.findByEmail(email).isEmpty());

        // Verify no wallet was persisted
        assertEquals(walletCountBefore, walletAccountRepository.count());
    }
}

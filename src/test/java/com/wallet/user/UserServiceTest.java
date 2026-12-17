
package com.wallet.user;

import com.wallet.account.WalletAccount;
import com.wallet.account.WalletAccountRepository;
import com.wallet.common.exception.EmailAlreadyExistsException;
import com.wallet.user.dto.RegisterRequest;
import com.wallet.user.dto.RegisterResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.wallet.ledger.LedgerAccount;
import com.wallet.ledger.LedgerAccountRepository;
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private WalletAccountRepository walletAccountRepository;

    @InjectMocks
    private UserService userService;

    @Mock
    private LedgerAccountRepository ledgerAccountRepository;

    @Test
    void shouldRegisterUserSuccessfully() {

        // Arrange
        when(userRepository.existsByEmail("testuser@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Test@12345"))
                .thenReturn("mock-bcrypt-hash");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(walletAccountRepository.save(any(WalletAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegisterRequest request = new RegisterRequest(
                "TestUser@Example.com",
                "Test@12345"
        );

        // Act
        RegisterResponse response = userService.register(request);

        // Assert
        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertNotNull(response.id());
        assertEquals("testuser@example.com", response.email());
        assertEquals("Registration successful", response.message());

        assertEquals("testuser@example.com", savedUser.getEmail());
        assertEquals("mock-bcrypt-hash", savedUser.getPasswordHash());

        // Verify wallet creation
        ArgumentCaptor<WalletAccount> walletCaptor =
                ArgumentCaptor.forClass(WalletAccount.class);

        verify(walletAccountRepository).save(walletCaptor.capture());

        WalletAccount savedWallet = walletCaptor.getValue();

        assertNotNull(savedWallet);
        assertEquals(savedUser.getId(), savedWallet.getUser().getId());
        assertEquals(0, savedWallet.getBalance().compareTo(
                new java.math.BigDecimal("0.00")
        ));
        assertEquals("INR", savedWallet.getCurrency());

        verify(userRepository).existsByEmail("testuser@example.com");
        verify(passwordEncoder).encode("Test@12345");
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        // Arrange
        when(userRepository.existsByEmail("testuser@example.com"))
                .thenReturn(true);

        RegisterRequest request = new RegisterRequest(
                "TestUser@Example.com",
                "Test@12345"
        );

        // Act & Assert
        assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.register(request)
        );

        // Verify unnecessary operations did not happen
        verify(userRepository).existsByEmail("testuser@example.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
        verify(walletAccountRepository, never()).save(any(WalletAccount.class));
    }

    @Test
    void shouldNormalizeEmailBeforeSaving() {

        // Arrange
        when(userRepository.existsByEmail("testuser@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Test@12345"))
                .thenReturn("mock-bcrypt-hash");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(walletAccountRepository.save(any(WalletAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegisterRequest request = new RegisterRequest(
                "  TestUser@Example.com  ",
                "Test@12345"
        );

        // Act
        RegisterResponse response = userService.register(request);

        // Assert
        assertEquals("testuser@example.com", response.email());

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        assertEquals(
                "testuser@example.com",
                userCaptor.getValue().getEmail()
        );

        // Verify wallet creation
        ArgumentCaptor<WalletAccount> walletCaptor =
                ArgumentCaptor.forClass(WalletAccount.class);

        verify(walletAccountRepository).save(walletCaptor.capture());

        assertEquals(
                userCaptor.getValue().getId(),
                walletCaptor.getValue().getUser().getId()
        );
    }
}

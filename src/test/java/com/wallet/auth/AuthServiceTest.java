package com.wallet.auth;

import com.wallet.common.exception.InvalidCredentialsException;
import com.wallet.user.User;
import com.wallet.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Mock
    private JwtService jwtService;

    @Test
    void shouldAuthenticateWithValidCredentials() {

        User user = mock(User.class);

        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(user));

        when(user.getPasswordHash()).thenReturn("stored-hash");

        when(passwordEncoder.matches("password123", "stored-hash"))
                .thenReturn(true);

        User authenticatedUser =
                authService.authenticate("user@example.com", "password123");

        assertNotNull(authenticatedUser);
        assertSame(user, authenticatedUser);

        verify(passwordEncoder).matches("password123", "stored-hash");
    }

    @Test
    void shouldRejectUnknownEmail() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.authenticate(
                        "unknown@example.com",
                        "password123"
                )
        );

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void shouldRejectIncorrectPassword() {

        User user = mock(User.class);

        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(user));

        when(user.getPasswordHash()).thenReturn("stored-hash");

        when(passwordEncoder.matches("wrong-password", "stored-hash"))
                .thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.authenticate(
                        "user@example.com",
                        "wrong-password"
                )
        );
    }
}
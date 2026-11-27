package com.wallet.auth;

import com.wallet.user.dto.RegisterResponse;
import com.wallet.user.dto.RegisterRequest;
import java.util.UUID;
import com.wallet.common.exception.EmailAlreadyExistsException;
import com.wallet.user.UserService;
import org.junit.jupiter.api.Test;
import com.wallet.config.SecurityConfig;
import org.springframework.context.annotation.Import;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.wallet.auth.AuthService;
import com.wallet.auth.dto.LoginRequest;
import com.wallet.auth.dto.LoginResponse;
import com.wallet.common.exception.InvalidCredentialsException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
 class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        // Arrange
        UUID userId = UUID.randomUUID();

        RegisterResponse expectedResponse = new RegisterResponse(
                userId,
                "testuser@example.com",
                "Registration successful"
        );

        when(userService.register(any(RegisterRequest.class)))
                .thenReturn(expectedResponse);

        // Act & Assert
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "email": "testuser@example.com",
                                "password": "Test@12345"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("testuser@example.com"))
                .andExpect(jsonPath("$.message").value("Registration successful"));
    }

    @Test
    void shouldRejectInvalidEmail() throws Exception {

        //Act & Assert
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(APPLICATION_JSON)
                .content("""
                        {
                           "email": "invalid-email",
                           "password": "Test@12345"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verify(userService, never())
                .register(any(RegisterRequest.class));
    }

    @Test
    void shouldRejectShortPassword() throws Exception {

        // Act & Assert
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "email": "testuser@example.com",
                                "password": "123"
                            }
                            """))
                .andExpect(status().isBadRequest());

        // Service must not execute
        verify(userService, never())
                .register(any(RegisterRequest.class));
    }

    @Test
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {

        // Arrange
        when(userService.register(any(RegisterRequest.class)))
                .thenThrow(
                        new EmailAlreadyExistsException(
                                "Email is already registered"
                        )
                );

        // Act & Assert
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "email": "testuser@example.com",
                                "password": "Test@12345"
                            }
                            """))
                .andExpect(status().isConflict());

        // Verify that the service was called
        verify(userService).register(any(RegisterRequest.class));
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {

        // Arrange
        LoginResponse expectedResponse = new LoginResponse(
                "mock-jwt-token",
                "Bearer",
                900
        );

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(expectedResponse);

        // Act & Assert
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "email": "testuser@example.com",
                                "password": "Test@12345"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("mock-jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900));
    }

    @Test
    void shouldRejectInvalidCredentials() throws Exception {

        // Arrange
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(
                        new InvalidCredentialsException(
                                "Invalid email or password"
                        )
                );

        // Act & Assert
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "email": "testuser@example.com",
                                "password": "WrongPassword"
                            }
                            """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }
}

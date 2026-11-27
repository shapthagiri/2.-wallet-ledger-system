package com.wallet.account;

import com.wallet.account.dto.WalletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.wallet.config.SecurityConfig;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.mockito.Mockito.verifyNoInteractions;

@WebMvcTest(AccountController.class)
@Import(SecurityConfig.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void shouldReturnWalletForAuthenticatedUser() throws Exception {

        // Arrange
        UUID userId = UUID.randomUUID();

        WalletResponse walletResponse = new WalletResponse(
                UUID.randomUUID(),
                new BigDecimal("500.00"),
                "INR",
                "ACTIVE",
                Instant.now()
        );

        when(accountService.getMyWallet(userId))
                .thenReturn(walletResponse);

        // Act & Assert
        mockMvc.perform(
                        get("/api/v1/accounts/me")
                                .with(jwt().jwt(token ->
                                        token.subject(userId.toString())
                                ))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId")
                        .value(walletResponse.walletId().toString()))
                .andExpect(jsonPath("$.balance").value(500.0))
                .andExpect(jsonPath("$.currency").value("INR"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        // Verify service invocation
        verify(accountService).getMyWallet(userId);
    }

    @Test
    void shouldReturn401WhenUserIsNotAuthenticated() throws Exception {

        // Act & Assert
        mockMvc.perform(
                        get("/api/v1/accounts/me")
                )
                .andExpect(status().isUnauthorized());

        // Verify service was never called
        verifyNoInteractions(accountService);
    }
}

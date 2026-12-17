
package com.wallet.admin;

import com.wallet.config.SecurityConfig;
import com.wallet.account.dto.WalletStatusUpdateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminWalletController.class)
@Import(SecurityConfig.class)
class AdminWalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminWalletService adminWalletService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void shouldReturn403WhenNormalUserAccessesAdminEndpoint() throws Exception {

        UUID walletId = UUID.randomUUID();

        mockMvc.perform(
                        patch("/api/v1/admin/wallets/{walletId}/status", walletId)
                                .with(jwt().authorities(
                                        new SimpleGrantedAuthority("ROLE_USER")
                                ))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "status": "FROZEN"
                                }
                                """)
                )
                .andExpect(status().isForbidden());

        verifyNoInteractions(adminWalletService);
    }

    @Test
    void shouldAllowAdminToAccessAdminEndpoint() throws Exception {

        UUID walletId = UUID.randomUUID();

        mockMvc.perform(
                        patch("/api/v1/admin/wallets/{walletId}/status", walletId)
                                .with(jwt().authorities(
                                        new SimpleGrantedAuthority("ROLE_ADMIN")
                                ))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "status": "FROZEN"
                            }
                            """)
                )
                .andExpect(status().isNoContent());

        verify(adminWalletService).updateWalletStatus(
                org.mockito.ArgumentMatchers.eq(walletId),
                org.mockito.ArgumentMatchers.any(WalletStatusUpdateRequest.class)
        );
    }

    @Test
    void shouldReturn401WhenUnauthenticatedUserAccessesAdminEndpoint() throws Exception {

        UUID walletId = UUID.randomUUID();

        mockMvc.perform(
                        patch("/api/v1/admin/wallets/{walletId}/status", walletId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                            {
                                "status": "FROZEN"
                            }
                            """)
                )
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(adminWalletService);
    }
}

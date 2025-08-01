package com.example.bankcards.controller;

import com.example.bankcards.config.JwtService;
import com.example.bankcards.dto.AuthRequest;
import com.example.bankcards.dto.AuthResponse;
import com.example.bankcards.dto.TokenInfoResponse;
import com.example.bankcards.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false) // отключает фильтры безопасности, в том числе JwtFilter
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtService jwtService;

    private final String validToken = "valid.jwt.token";
    private final String invalidToken = "invalid.jwt.token";

    private final String username = "testuser";
    private final String password = "password123";
    private final Long userId = 42L;
    private final Set<String> roles = Set.of("USER", "ADMIN");

    private String authRequestJson;

    @BeforeEach
    void setUp() {
        // Простой JSON для запроса авторизации
        authRequestJson = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);
    }

    @Test
    void login_ShouldReturnJwtToken_WhenCredentialsAreValid() throws Exception {
        when(authService.authenticate(username, password)).thenReturn(validToken);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(authRequestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(validToken));
    }

    @Test
    void getTokenInfo_ShouldReturnBadRequest_WhenAuthorizationHeaderMissing() throws Exception {
        mockMvc.perform(get("/api/auth/token-info"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTokenInfo_ShouldReturnBadRequest_WhenAuthorizationHeaderInvalid() throws Exception {
        mockMvc.perform(get("/api/auth/token-info")
                        .header("Authorization", "InvalidHeaderValue"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTokenInfo_ShouldReturnUnauthorized_WhenTokenInvalid() throws Exception {
        when(jwtService.isTokenValid(invalidToken)).thenReturn(false);

        mockMvc.perform(get("/api/auth/token-info")
                        .header("Authorization", "Bearer " + invalidToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getTokenInfo_ShouldReturnTokenInfo_WhenTokenValid() throws Exception {
        when(jwtService.isTokenValid(validToken)).thenReturn(true);
        when(jwtService.extractUsername(validToken)).thenReturn(username);
        when(jwtService.extractUserId(validToken)).thenReturn(userId);
        when(jwtService.extractRoles(validToken)).thenReturn(Set.copyOf(roles).stream().toList());

        mockMvc.perform(get("/api/auth/token-info")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.roles").isArray())
                .andExpect(jsonPath("$.roles", containsInAnyOrder("USER", "ADMIN")));
    }
}
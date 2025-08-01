package com.example.bankcards.controller;

import com.example.bankcards.config.JwtService;
import com.example.bankcards.dto.AuthRequest;
import com.example.bankcards.dto.AuthResponse;
import com.example.bankcards.dto.TokenInfoResponse;
import com.example.bankcards.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @Operation(summary = "Авторизация пользователя, возвращает JWT токен")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        logger.info("Запрос авторизации пользователя с username: {}", request.username);
        String token = authService.authenticate(request.username, request.password);
        logger.info("Пользователь {} успешно авторизован, возвращен JWT токен", request.username);
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @Operation(summary = "Получение информации из JWT токена")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/token-info")
    public ResponseEntity<TokenInfoResponse> getTokenInfo(@RequestHeader("Authorization") String authHeader) {
        logger.info("Запрос информации из JWT токена, Authorization header: {}", authHeader);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.warn("Неверный или отсутствующий Authorization header");
            return ResponseEntity.badRequest().build();
        }

        String token = authHeader.substring(7);

        if (!jwtService.isTokenValid(token)) {
            logger.warn("JWT токен недействителен");
            return ResponseEntity.status(401).build();
        }

        String username = jwtService.extractUsername(token);
        Long userId = jwtService.extractUserId(token);
        Set<String> roles = jwtService.extractRoles(token).stream()
                .collect(Collectors.toSet());

        logger.info("Извлечена информация из токена: username={}, userId={}, roles={}", username, userId, roles);

        TokenInfoResponse response = new TokenInfoResponse(username, userId, roles);
        return ResponseEntity.ok(response);
    }
}

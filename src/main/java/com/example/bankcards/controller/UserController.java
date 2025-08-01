package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.FabricFromCardToDtoCard;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

@Validated
@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final CardService cardService;
    private final UserRepository userRepository;

    public UserController(CardService cardService, UserRepository userRepository) {
        this.cardService = cardService;
        this.userRepository = userRepository;
    }

    @Operation(summary = "Просмотр всех своих карт (с пагинацией и сортировкой)")
    @GetMapping("/cards")
    public Page<CardDto> getUserCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Authentication authentication) {

        Set<String> allowedSortFields = Set.of(
                "id", "cardNumber", "ownerName", "expirationDate", "status", "balance"
        );

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException("Недопустимое поле сортировки: " + sortBy);
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Long userId = extractUserIdFromAuth(authentication);

        logger.info("Пользователь {} запрашивает список своих карт с пагинацией: {}", userId, pageable);

        return cardService.getCardsByUserId(userId, pageable)
                .map(FabricFromCardToDtoCard::fromEntity);
    }


    @Operation(summary = "Запрос на блокировку своей карты")
    @PostMapping("/cards/block")
    public String blockCard(@RequestParam Long cardId, Authentication authentication) {
        Long userId = extractUserIdFromAuth(authentication);

        logger.info("Пользователь {} запросил блокировку карты {}", userId, cardId);

        String response = cardService.requestUserToBlockCard(userId, cardId);

        logger.info("Результат блокировки карты: {}", response);
        return response;
    }

    @Operation(summary = "Перевод между своими картами")
    @PostMapping("/cards/transfer")
    public String transferMoney(
            @RequestParam Long fromCardId,
            @RequestParam Long toCardId,
            @RequestParam @Min(1) Long amount,
            Authentication authentication
    ) {
        Long userId = extractUserIdFromAuth(authentication);

        logger.info("Пользователь {} запросил перевод {} с карты {} на карту {}", userId, amount, fromCardId, toCardId);

        boolean result = cardService.transferMoneyFromCardToCard(userId, fromCardId, toCardId, amount);

        String message = result ? "Перевод выполнен" : "Перевод не выполнен";
        logger.info("Результат перевода: {}", message);

        return message;
    }

    @Operation(summary = "Получить баланс своей карты")
    @GetMapping("/cards/balance")
    public BigDecimal getBalance(@RequestParam Long cardId, Authentication authentication) {
        Long userId = extractUserIdFromAuth(authentication);

        logger.info("Пользователь {} запросил баланс карты {}", userId, cardId);

        BigDecimal balance = cardService.getBalanceByIdAndUserId(cardId, userId);

        logger.info("Баланс карты (id={}): {}", cardId, balance);
        return balance;
    }

    private Long extractUserIdFromAuth(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new IllegalStateException("Не удалось получить пользователя из токена");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserDetails) {
            return ((CustomUserDetails) principal).getUserId();
        } else if (principal instanceof UserDetails) {
            // Получаем userId по username из базы
            String username = ((UserDetails) principal).getUsername();
            Optional<User> userOptional = userRepository.findByUsername(username);
            if (userOptional.isPresent()) {
                return userOptional.get().getId();
            } else {
                throw new IllegalStateException("Пользователь не найден в базе по username: " + username);
            }
        } else if (principal instanceof String) {
            // principal - username
            String username = (String) principal;
            Optional<User> userOptional = userRepository.findByUsername(username);
            if (userOptional.isPresent()) {
                return userOptional.get().getId();
            } else {
                throw new IllegalStateException("Пользователь не найден в базе по username: " + username);
            }
        } else {
            throw new IllegalStateException("Неизвестный тип principal для извлечения userId");
        }
    }
}

package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateOrUpdateCardDto;
import com.example.bankcards.dto.UserCreateDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.UserService;
import com.example.bankcards.util.CardMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Страница для админа", description = "API для управления под ролью администратора")
public class AdminController {

    private final CardService cardService;
    private final UserService userService;
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    public AdminController(CardService cardService, UserService userService) {
        this.cardService = cardService;
        this.userService = userService;
    }

    // ----------- Карты -------------

    @Operation(summary = "Получаем все карты с пагинацией")
    @GetMapping("/cards")
    public Page<CardDto> getCards(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  @RequestParam(defaultValue = "id") String sortBy,
                                  @RequestParam(defaultValue = "asc") String direction) {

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

        logger.info("Админ запросил список всех карт с пагинацией: {}", pageable);

        Page<Card> cardsPage = cardService.getCards(pageable);

        return cardsPage.map(CardMapper::toDto);
    }


    @Operation(summary = "Добавление новой карты")
    @PostMapping("/cards/add")
    public Boolean addCard(@RequestBody CreateOrUpdateCardDto dto) {
        logger.info("Админ добавляет карту пользователю с ID: {}", dto.ownerId);
        return cardService.addCard(dto);
    }

    @Operation(summary = "Активация карты")
    @PostMapping("/activate/{id}")
    public boolean activateCard(@PathVariable Long id) {
        logger.info("Админ активирует карту с ID: {}", id);
        return cardService.activateCard(id);
    }

    @Operation(summary = "Получить карту по ID")
    @SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/cards/{id}")
    public CardDto getCardById(@PathVariable Long id) {
        logger.info("Админ запрашивает карту по ID: {}", id);
        return cardService.getCardById(id);
    }

    @Operation(summary = "Перевести деньги между картами")
    @PostMapping("/transfer")
    public boolean transferMoney(
            @RequestParam Long userId,
            @RequestParam Long firstCardId,
            @RequestParam Long secondCardId,
            @RequestParam Long amount
    ) {
        logger.info("Админ инициирует перевод: userId={}, с карты {} на карту {} сумму {}", userId, firstCardId, secondCardId, amount);
        return cardService.transferMoneyFromCardToCard(userId, firstCardId, secondCardId, amount);
    }

    @Operation(summary = "Удалить карту по ID")
    @DeleteMapping("/cards/{id}")
    public Boolean deleteCardById(@PathVariable Long id) {
        logger.info("Админ удаляет карту с ID: {}", id);
        return cardService.deleteCardById(id);
    }

    // ----------- Пользователи -------------

    @Operation(summary = "Регистрация нового пользователя")
    @PostMapping("/users/register")
    public String registerUser(@RequestBody UserCreateDto dto) {
        logger.info("Админ регистрирует нового пользователя: {}", dto.getUsername());
        return userService.registerUser(dto);
    }

    @Operation(summary = "Удалить пользователя")
    @DeleteMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        logger.info("Админ удаляет пользователя с ID: {}", id);
        return userService.deleteUser(id);
    }

    @Operation(summary = "Обновить пользователя")
    @PutMapping("/users/update")
    public String updateUser(@RequestBody UserDto dto) {
        logger.info("Админ обновляет пользователя с ID: {}", dto.getId());
        return userService.updateUser(dto);
    }

    @Operation(summary = "Получить данные пользователя")
    @GetMapping("/users/{id}")
    public UserDto getUserById(@PathVariable Long id) {
        logger.info("Админ запрашивает пользователя с ID: {}", id);
        UserDto dto = new UserDto();
        dto.setId(id);
        return userService.getUser(dto);
    }
}

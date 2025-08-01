package com.example.bankcards.controller;

import com.example.bankcards.config.JwtService;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.service.CardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CardService cardService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private Authentication authentication;

    private Card card1;
    private User user;

    @BeforeEach
    void setUp() {
        // Создаем пользователя — владелец карты
        user = new User();
        user.setId(42L);
        user.setUsername("testuser");
        user.setPassword("password");  // если у User есть пароль
        user.setRoles(Set.of(Role.USER));

        // Создаем карту с заполненными обязательными полями
        card1 = new Card();
        card1.setId(1L);
        card1.setCardNumber("1111 2222 3333 4444");
        card1.setBalance(new BigDecimal("1000.00"));
        card1.setStatus(CardStatus.ACTIVE);
        card1.setExpirationDate("12/30");
        card1.setOwner(user);

        // Создаем CustomUserDetails на основе данных user
        CustomUserDetails customUserDetails = new CustomUserDetails(
                user.getId(),
                user.getUsername(),
                user.getPassword() != null ? user.getPassword() : "",
                List.of(new SimpleGrantedAuthority("USER")),
                true
        );

        // Мокаем поведение authentication и userRepository для возврата userId
        when(authentication.getPrincipal()).thenReturn(customUserDetails);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        // Мокаем вызов сервиса возвратом страницы с картами
        Pageable pageable = PageRequest.of(0, 10);
        Page<Card> page = new PageImpl<>(List.of(card1), pageable, 1);
        when(cardService.getCardsByUserId(user.getId(), pageable)).thenReturn(page);

        // Мокаем поведение методов cardService для других тестов
        when(cardService.requestUserToBlockCard(anyLong(), anyLong()))
                .thenReturn("Запрос на блокировку карты принят");
        when(cardService.transferMoneyFromCardToCard(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(true);
        when(cardService.getBalanceByIdAndUserId(anyLong(), anyLong()))
                .thenReturn(new BigDecimal("1500.00"));
    }



    @Test
    void blockCard_ShouldReturnSuccessMessage() throws Exception {
        Long cardId = 1L;

        mockMvc.perform(post("/api/user/cards/block")
                        .param("cardId", cardId.toString())
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(content().string("Запрос на блокировку карты принят"));
    }

    @Test
    void transferMoney_ShouldReturnSuccessMessage_WhenTransferSucceeds() throws Exception {
        Long fromCardId = 1L;
        Long toCardId = 2L;
        Long amount = 500L;

        mockMvc.perform(post("/api/user/cards/transfer")
                        .param("fromCardId", fromCardId.toString())
                        .param("toCardId", toCardId.toString())
                        .param("amount", amount.toString())
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(content().string("Перевод выполнен"));
    }

    @Test
    void transferMoney_ShouldReturnFailureMessage_WhenTransferFails() throws Exception {
        Long fromCardId = 1L;
        Long toCardId = 2L;
        Long amount = 500L;

        when(cardService.transferMoneyFromCardToCard(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(false);

        mockMvc.perform(post("/api/user/cards/transfer")
                        .param("fromCardId", fromCardId.toString())
                        .param("toCardId", toCardId.toString())
                        .param("amount", amount.toString())
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(content().string("Перевод не выполнен"));
    }

    @Test
    void getBalance_ShouldReturnCardBalance() throws Exception {
        Long cardId = 1L;

        mockMvc.perform(get("/api/user/cards/balance")
                        .param("cardId", cardId.toString())
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(content().string("1500.00"));
    }
}

package com.example.bankcards.service;

import com.example.bankcards.dto.CreateOrUpdateCardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.InvalidRequestException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CardServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private CardService cardService;

    private User user;
    private Card card;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        card = new Card();
        card.setId(1L);
        card.setOwner(user);
        card.setBalance(BigDecimal.valueOf(1000));
        card.setStatus(CardStatus.ACTIVE);
        card.setCardNumber("1234 5678 9012 3456");
        card.setExpirationDate("12/25");
    }

    @Test
    void getCardsByUserId_ReturnsPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Card> page = new PageImpl<>(List.of(card));
        when(cardRepository.findByOwnerId(user.getId(), pageable)).thenReturn(page);

        Page<Card> result = cardService.getCardsByUserId(user.getId(), pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(cardRepository).findByOwnerId(user.getId(), pageable);
    }

    @Test
    void getBalanceByIdAndUserId_Success() {
        when(cardRepository.findByIdAndOwnerId(card.getId(), user.getId())).thenReturn(Optional.of(card));

        BigDecimal balance = cardService.getBalanceByIdAndUserId(card.getId(), user.getId());

        assertEquals(card.getBalance(), balance);
    }

    @Test
    void getBalanceByIdAndUserId_NotFound_Throws() {
        when(cardRepository.findByIdAndOwnerId(card.getId(), user.getId())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                cardService.getBalanceByIdAndUserId(card.getId(), user.getId()));
    }

    @Test
    void addCard_Success() {
        CreateOrUpdateCardDto dto = new CreateOrUpdateCardDto();
        dto.ownerId = user.getId();

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Boolean result = cardService.addCard(dto);

        assertTrue(result);
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void addCard_NullDto_Throws() {
        assertThrows(InvalidRequestException.class, () -> cardService.addCard(null));
    }

    @Test
    void addCard_UserNotFound_Throws() {
        CreateOrUpdateCardDto dto = new CreateOrUpdateCardDto();
        dto.ownerId = 999L;

        when(userRepository.findById(dto.ownerId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cardService.addCard(dto));
    }

    @Test
    void updateCard_Success() {
        Card updateCard = new Card();
        updateCard.setId(card.getId());
        updateCard.setOwner(user);
        updateCard.setBalance(BigDecimal.valueOf(2000));
        updateCard.setStatus(CardStatus.BLOCKED);

        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        boolean result = cardService.updateCard(updateCard);

        assertTrue(result);
        assertEquals(CardStatus.BLOCKED, card.getStatus());
        assertEquals(BigDecimal.valueOf(2000), card.getBalance());
    }

    @Test
    void updateCard_NullOrNoId_Throws() {
        assertThrows(InvalidRequestException.class, () -> cardService.updateCard(null));

        Card noIdCard = new Card();
        assertThrows(InvalidRequestException.class, () -> cardService.updateCard(noIdCard));
    }

    @Test
    void updateCard_NotFound_Throws() {
        Card updateCard = new Card();
        updateCard.setId(999L);

        when(cardRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cardService.updateCard(updateCard));
    }

    @Test
    void activateCard_Success() {
        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        boolean result = cardService.activateCard(card.getId());

        assertTrue(result);
        assertEquals(CardStatus.ACTIVE, card.getStatus());
    }

    @Test
    void activateCard_NotFound_Throws() {
        when(cardRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cardService.activateCard(999L));
    }

    @Test
    void getCardById_Success() {
        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        var cardDto = cardService.getCardById(card.getId());

        assertNotNull(cardDto);
    }

    @Test
    void getCardById_NullId_Throws() {
        assertThrows(InvalidRequestException.class, () -> cardService.getCardById(null));
    }

    @Test
    void getCardById_NotFound_Throws() {
        when(cardRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cardService.getCardById(999L));
    }

    @Test
    void transferMoneyFromCardToCard_Success() {
        Card secondCard = new Card();
        secondCard.setId(2L);
        secondCard.setOwner(user);
        secondCard.setBalance(BigDecimal.valueOf(500));
        secondCard.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));
        when(cardRepository.findById(secondCard.getId())).thenReturn(Optional.of(secondCard));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        boolean result = cardService.transferMoneyFromCardToCard(user.getId(), card.getId(), secondCard.getId(), 200L);

        assertTrue(result);
        assertEquals(BigDecimal.valueOf(800), card.getBalance());
        assertEquals(BigDecimal.valueOf(700), secondCard.getBalance());
    }

    @Test
    void transferMoneyFromCardToCard_InvalidParameters_Throws() {
        assertThrows(InvalidRequestException.class, () -> cardService.transferMoneyFromCardToCard(null, 1L, 2L, 100L));
    }

    @Test
    void transferMoneyFromCardToCard_CardNotFound_Throws() {
        when(cardRepository.findById(card.getId())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cardService.transferMoneyFromCardToCard(user.getId(), card.getId(), 2L, 100L));
    }

    @Test
    void transferMoneyFromCardToCard_CardsNotOwnedByUser_Throws() {
        Card otherCard = new Card();
        otherCard.setId(2L);
        User otherUser = new User();
        otherUser.setId(999L);
        otherCard.setOwner(otherUser);

        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));
        when(cardRepository.findById(otherCard.getId())).thenReturn(Optional.of(otherCard));

        assertThrows(InvalidRequestException.class, () ->
                cardService.transferMoneyFromCardToCard(user.getId(), card.getId(), otherCard.getId(), 100L));
    }

    @Test
    void transferMoneyFromCardToCard_NegativeAmount_Throws() {
        Card secondCard = new Card();
        secondCard.setId(2L);
        secondCard.setOwner(user);
        secondCard.setBalance(BigDecimal.valueOf(500));
        secondCard.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));
        when(cardRepository.findById(secondCard.getId())).thenReturn(Optional.of(secondCard));

        assertThrows(InvalidRequestException.class, () ->
                cardService.transferMoneyFromCardToCard(user.getId(), card.getId(), secondCard.getId(), -10L));
    }

    @Test
    void transferMoneyFromCardToCard_InsufficientBalance_Throws() {
        Card secondCard = new Card();
        secondCard.setId(2L);
        secondCard.setOwner(user);
        secondCard.setBalance(BigDecimal.valueOf(500));
        secondCard.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));
        when(cardRepository.findById(secondCard.getId())).thenReturn(Optional.of(secondCard));

        assertThrows(InvalidRequestException.class, () ->
                cardService.transferMoneyFromCardToCard(user.getId(), card.getId(), secondCard.getId(), 5000L));
    }

    @Test
    void deleteCardById_Success() {
        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));
        doNothing().when(cardRepository).delete(card);

        Boolean result = cardService.deleteCardById(card.getId());

        assertTrue(result);
        verify(cardRepository).delete(card);
    }

    @Test
    void deleteCardById_NullId_Throws() {
        assertThrows(InvalidRequestException.class, () -> cardService.deleteCardById(null));
    }

    @Test
    void deleteCardById_NotFound_Throws() {
        when(cardRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cardService.deleteCardById(999L));
    }

    @Test
    void getBalanceById_Success() {
        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        BigDecimal balance = cardService.getBalanceById(card.getId());

        assertEquals(card.getBalance(), balance);
    }

    @Test
    void getBalanceById_NullId_Throws() {
        assertThrows(InvalidRequestException.class, () -> cardService.getBalanceById(null));
    }

    @Test
    void getBalanceById_NotFound_Throws() {
        when(cardRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cardService.getBalanceById(999L));
    }

    @Test
    void requestUserToBlockCard_Success() {
        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String message = cardService.requestUserToBlockCard(user.getId(), card.getId());

        assertEquals("Карта заблокирована по запросу пользователя", message);
        assertEquals(CardStatus.BLOCKED, card.getStatus());
    }

    @Test
    void requestUserToBlockCard_NullParameters_Throws() {
        assertThrows(InvalidRequestException.class, () -> cardService.requestUserToBlockCard(null, card.getId()));
        assertThrows(InvalidRequestException.class, () -> cardService.requestUserToBlockCard(user.getId(), null));
    }

    @Test
    void requestUserToBlockCard_CardNotFound_Throws() {
        when(cardRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cardService.requestUserToBlockCard(user.getId(), 999L));
    }

    @Test
    void requestUserToBlockCard_CardNotOwnedByUser_Throws() {
        User otherUser = new User();
        otherUser.setId(999L);
        card.setOwner(otherUser);

        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        assertThrows(InvalidRequestException.class, () -> cardService.requestUserToBlockCard(user.getId(), card.getId()));
    }
}

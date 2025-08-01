package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateOrUpdateCardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.InvalidRequestException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.FabricFromCardToDtoCard;
import com.example.bankcards.util.GenerateUniqueCard;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CardService {
    private final UserRepository userRepository;
    private final CardRepository cardRepository;
    private static final Logger logger = LoggerFactory.getLogger(CardService.class);

    @Autowired
    public CardService(UserRepository userRepository, CardRepository cardRepository) {
        this.userRepository = userRepository;
        this.cardRepository = cardRepository;
    }

    public Page<Card> getCardsByUserId(Long userId, Pageable pageable) {
        return cardRepository.findByOwnerId(userId, pageable);
    }



    public BigDecimal getBalanceByIdAndUserId(Long cardId, Long userId) {
        Card card = cardRepository.findByIdAndOwnerId(cardId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена или не принадлежит пользователю"));
        return card.getBalance();
    }

    public Page<Card> getCards(Pageable pageable) {
        try {
            return cardRepository.findAll(pageable);
        } catch (Exception e) {
            logger.error("Ошибка при получении всех карт: {}", e.getMessage(), e);
            throw e;
        }
    }

    public Boolean addCard(CreateOrUpdateCardDto dto) {
        try {
            if (dto == null || dto.ownerId == null)
                throw new InvalidRequestException("Не указан ID владельца");

            User user = userRepository.findById(dto.ownerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

            Card card = new Card(
                    GenerateUniqueCard.generateUniqueCard(),
                    user.getUsername(),
                    "12/25",
                    CardStatus.BLOCKED,
                    BigDecimal.ZERO,
                    user
            );

            cardRepository.save(card);
            return true;
        } catch (Exception e) {
            logger.error("Ошибка при добавлении карты: {}", e.getMessage(), e);
            throw e;
        }
    }

    public boolean updateCard(Card card) {
        try {
            if (card == null || card.getId() == null)
                throw new InvalidRequestException("ID карты обязателен");

            Card existingCard = cardRepository.findById(card.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена"));

            existingCard.setOwner(card.getOwner());
            existingCard.setStatus(card.getStatus());
            existingCard.setBalance(card.getBalance());

            cardRepository.save(existingCard);
            return true;
        } catch (Exception e) {
            logger.error("Ошибка при обновлении карты: {}", e.getMessage(), e);
            throw e;
        }
    }

    public boolean activateCard(Long id) {
        try {


            Card card = cardRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена"));

            card.setStatus(CardStatus.ACTIVE);
            cardRepository.save(card);
            return true;
        } catch (Exception e) {
            logger.error("Ошибка при активации карты: {}", e.getMessage(), e);
            throw e;
        }
    }

    public CardDto getCardById(Long id) {
        try {
            if (id == null)
                throw new InvalidRequestException("ID карты обязателен");

            Card card = cardRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена"));

            return FabricFromCardToDtoCard.fromCard(card);
        } catch (Exception e) {
            logger.error("Ошибка при получении карты по ID: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Transactional
    public boolean transferMoneyFromCardToCard(Long userId, Long firstCardId, Long secondCardId, Long transferAmount) {
        try {
            if (userId == null || firstCardId == null || secondCardId == null || transferAmount == null)
                throw new InvalidRequestException("Все параметры должны быть заполнены");

            Card firstCard = cardRepository.findById(firstCardId)
                    .orElseThrow(() -> new ResourceNotFoundException("Карта списания не найдена"));

            Card secondCard = cardRepository.findById(secondCardId)
                    .orElseThrow(() -> new ResourceNotFoundException("Карта зачисления не найдена"));

            if (!firstCard.getOwner().getId().equals(userId) || !secondCard.getOwner().getId().equals(userId))
                throw new InvalidRequestException("Карты не принадлежат пользователю");

            BigDecimal amount = BigDecimal.valueOf(transferAmount);

            if (amount.compareTo(BigDecimal.ZERO) <= 0)
                throw new InvalidRequestException("Сумма должна быть больше нуля");

            if (firstCard.getBalance().compareTo(amount) < 0)
                throw new InvalidRequestException("Недостаточно средств на карте");

            firstCard.setBalance(firstCard.getBalance().subtract(amount));
            secondCard.setBalance(secondCard.getBalance().add(amount));

            cardRepository.save(firstCard);
            cardRepository.save(secondCard);

            return true;
        } catch (Exception e) {
            logger.error("Ошибка при переводе между картами: {}", e.getMessage(), e);
            throw e;
        }
    }

    public Boolean deleteCardById(Long id) {
        try {
            if (id == null)
                throw new InvalidRequestException("ID карты обязателен");

            Card card = cardRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена"));

            cardRepository.delete(card);
            return true;
        } catch (Exception e) {
            logger.error("Ошибка при удалении карты: {}", e.getMessage(), e);
            throw e;
        }
    }

    public BigDecimal getBalanceById(Long id) {
        try {
            if (id == null)
                throw new InvalidRequestException("ID карты обязателен");

            Card card = cardRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена"));

            return card.getBalance();
        } catch (Exception e) {
            logger.error("Ошибка при получении баланса карты: {}", e.getMessage(), e);
            throw e;
        }
    }

    public String requestUserToBlockCard(Long userId, Long cardId) {
        try {
            if (userId == null || cardId == null)
                throw new InvalidRequestException("ID пользователя и карты обязательны");

            Card card = cardRepository.findById(cardId)
                    .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена"));

            if (!card.getOwner().getId().equals(userId))
                throw new InvalidRequestException("Карта не принадлежит пользователю");

            card.setStatus(CardStatus.BLOCKED);
            cardRepository.save(card);

            return "Карта заблокирована по запросу пользователя";
        } catch (Exception e) {
            logger.error("Ошибка при блокировке карты пользователем: {}", e.getMessage(), e);
            throw e;
        }
    }
}

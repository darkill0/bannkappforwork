package com.example.bankcards.util;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;

public class CardMapper {
    public static CardDto toDto(Card card) {
        CardDto dto = new CardDto();
        dto.setCardId(card.getId());
        dto.setCardNumber(card.getCardNumber());
        dto.setOwnerName(card.getOwnerName());
        dto.setExpirationDate(card.getExpirationDate());
        dto.setStatus(card.getStatus());
        dto.setBalance(card.getBalance());
        return dto;
    }
}

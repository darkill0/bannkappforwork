package com.example.bankcards.util;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;

public class FabricFromCardToDtoCard {

    public static CardDto fromCard(Card card) {
        if (card == null) return null;

        CardDto cardDto = new CardDto();
        cardDto.setCardNumber(card.getCardNumber());
        cardDto.setExpirationDate(card.getExpirationDate());
        cardDto.setCardId(card.getId());
        cardDto.setBalance(card.getBalance());
        cardDto.setStatus(card.getStatus());

        User owner = card.getOwner();
        if (owner != null) {
            cardDto.setOwner(FabricFromUserToUserDto.fromUserToUserDto(owner));
        }

        return cardDto;
    }

    public static CardDto fromEntity(Card card) {
        if (card == null) return null;

        CardDto dto = new CardDto();
        dto.setCardNumber(card.getCardNumber());
        dto.setExpirationDate(card.getExpirationDate());
        dto.setCardId(card.getId());
        dto.setBalance(card.getBalance());
        dto.setStatus(card.getStatus());

        User owner = card.getOwner();
        if (owner != null) {
            dto.setOwner(FabricFromUserToUserDto.fromUserToUserDto(owner));
        }

        return dto;
    }
}

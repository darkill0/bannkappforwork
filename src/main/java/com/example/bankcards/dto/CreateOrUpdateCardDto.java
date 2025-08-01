package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;


public class CreateOrUpdateCardDto {
    public Long cardId;
    public CardStatus status;
    public Long ownerId;
}

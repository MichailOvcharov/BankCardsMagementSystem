package com.example.bankcards.util;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.StatusCard;
import com.example.bankcards.entity.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CardMapper {

    public static Card toEntity(CardDTO cardDTO, User owner) {
        if (cardDTO == null) {
            return null;
        }

        return Card.builder()
                .id(cardDTO.getId())
                .cardNumberMasked(cardDTO.getCardNumberMasked())
                .owner(owner)
                .expiryDate(cardDTO.getExpiryDate())
                .status(cardDTO.getStatus() != null ? StatusCard.valueOf(cardDTO.getStatus()) : StatusCard.ACTIVE)
                .balance(cardDTO.getBalance() != null ? cardDTO.getBalance() : BigDecimal.ZERO)
                .createdAt(cardDTO.getCreatedAt() != null ? cardDTO.getCreatedAt() : LocalDateTime.now())
                .updatedAt(cardDTO.getUpdatedAt() != null ? cardDTO.getUpdatedAt() : LocalDateTime.now())
                .build();
    }

    public static CardDTO toDto(Card card) {
        if (card == null) {
            return null;
        }

        return CardDTO.builder()
                .id(card.getId())
                .cardNumberMasked(card.getCardNumberMasked())
                .ownerId(card.getOwner() != null ? card.getOwner().getId() : null)
                .expiryDate(card.getExpiryDate())
                .status(card.getStatus() != null ? card.getStatus().name() : null)
                .balance(card.getBalance())
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }
}

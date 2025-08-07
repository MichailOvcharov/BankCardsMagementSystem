package com.example.bankcards.util;

import com.example.bankcards.dto.TransferDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.StatusTransfer;
import com.example.bankcards.entity.Transfer;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransferMapper {

    // Преобразование сущности в DTO
    public static TransferDTO toDto(Transfer transfer) {
        return TransferDTO.builder()
                .id(transfer.getId())
                .fromCardId(transfer.getFromCard().getId())
                .toCardId(transfer.getToCard().getId())
                .amount(transfer.getAmount())
                .status(transfer.getStatus().name()) // Enum -> String
                .createdAt(transfer.getCreatedAt())
                .completedAt(transfer.getCompletedAt())
                .build();
    }

    // Преобразование DTO в сущность (для создания новой записи)
    public static Transfer toEntity(TransferDTO dto) {
        // Создаем объекты Card только с ID (без полной загрузки)
        Card fromCard = new Card();
        fromCard.setId(dto.getFromCardId());

        Card toCard = new Card();
        toCard.setId(dto.getToCardId());

        // Преобразуем статус (String -> Enum). Если статус не указан, используем PENDING.
        StatusTransfer status = dto.getStatus() != null
                ? StatusTransfer.valueOf(dto.getStatus())
                : StatusTransfer.PENDING;

        // Создаем сущность с учетом дефолтных значений
        return Transfer.builder()
                .id(dto.getId())
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(dto.getAmount())
                .status(status)
                .createdAt(dto.getCreatedAt() != null ? dto.getCreatedAt() : LocalDateTime.now())
                .completedAt(dto.getCompletedAt())
                .build();
    }
}

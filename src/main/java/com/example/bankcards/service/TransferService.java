package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequestDTO;
import com.example.bankcards.dto.TransferResponseDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.StatusTransfer;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.exception.EntityNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final TransferRepository transferRepository;
    private final CardRepository cardRepository; // Предполагается, что он существует

    @Transactional
    public TransferResponseDTO createTransfer(TransferRequestDTO request) {
        // Проверка существования карт
        Card fromCard = cardRepository.findById(request.getFromCardId())
                .orElseThrow(() -> new EntityNotFoundException("From card not found"));

        Card toCard = cardRepository.findById(request.getToCardId())
                .orElseThrow(() -> new EntityNotFoundException("To card not found"));

        // Создание объекта перевода
        Transfer transfer = Transfer.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(request.getAmount())
                .status(StatusTransfer.PENDING)
                .build();

        // Сохранение в БД
        Transfer savedTransfer = transferRepository.save(transfer);

        // Маппинг в DTO ответа
        return TransferResponseDTO.builder()
                .id(savedTransfer.getId())
                .fromCardId(savedTransfer.getFromCard().getId())
                .toCardId(savedTransfer.getToCard().getId())
                .amount(savedTransfer.getAmount())
                .status(savedTransfer.getStatus().name())
                .createdAt(savedTransfer.getCreatedAt())
                .completedAt(savedTransfer.getCompletedAt())
                .build();
    }
}

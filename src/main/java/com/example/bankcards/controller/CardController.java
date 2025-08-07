package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.StatusCard;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.CardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @PostMapping
    public ResponseEntity<CardDTO> createCard(@RequestBody CardDTO cardDTO, @RequestAttribute User owner) {
        Card card = CardMapper.toEntity(cardDTO, owner);
        Card createdCard = cardService.createCard(card, owner);
        return ResponseEntity.ok(CardMapper.toDto(createdCard));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CardDTO> getCardById(@PathVariable Long id) {
        Card card = cardService.getCardById(id);
        return ResponseEntity.ok(CardMapper.toDto(card));
    }

    @GetMapping("/user")
    public ResponseEntity<Page<CardDTO>> getUserCards(
            @RequestAttribute User user,
            @PageableDefault Pageable pageable) {
        Page<Card> cards = cardService.getUserCards(user, pageable);
        Page<CardDTO> cardDTOs = cards.map(CardMapper::toDto);
        return ResponseEntity.ok(cardDTOs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CardDTO> updateCard(
            @PathVariable Long id,
            @RequestBody CardDTO cardDTO,
            @RequestAttribute User user) {
        Card card = CardMapper.toEntity(cardDTO, user);
        Card updatedCard = cardService.updateCard(id, card);
        return ResponseEntity.ok(CardMapper.toDto(updatedCard));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Page<CardDTO>> getCardsByStatus(
            @PathVariable StatusCard status,
            @PageableDefault Pageable pageable) {
        Page<Card> cards = cardService.getCardsByStatus(status, pageable);
        Page<CardDTO> cardDTOs = cards.map(CardMapper::toDto);
        return ResponseEntity.ok(cardDTOs);
    }

    @GetMapping("/balance")
    public ResponseEntity<Page<CardDTO>> getCardsByBalanceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max,
            @PageableDefault Pageable pageable) {
        Page<Card> cards = cardService.getCardsByBalanceRange(min, max, pageable);
        Page<CardDTO> cardDTOs = cards.map(CardMapper::toDto);
        return ResponseEntity.ok(cardDTOs);
    }

    @PostMapping("/{cardId}/block")
    public ResponseEntity<CardDTO> blockCard(
            @PathVariable Long cardId,
            @RequestAttribute User user) {
        Card blockedCard = cardService.blockCard(cardId, user);
        return ResponseEntity.ok(CardMapper.toDto(blockedCard));
    }

    @PostMapping("/{cardId}/unblock")
    public ResponseEntity<CardDTO> unblockCard(
            @PathVariable Long cardId,
            @RequestAttribute User user) {
        Card unblockedCard = cardService.unblockCard(cardId, user);
        return ResponseEntity.ok(CardMapper.toDto(unblockedCard));
    }
}

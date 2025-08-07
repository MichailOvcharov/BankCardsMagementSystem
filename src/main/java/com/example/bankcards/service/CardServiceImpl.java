package com.example.bankcards.service;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.StatusCard;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;

    @Override
    @Transactional
    public Card createCard(Card card, User owner) {
        if (card == null || owner == null) {
            throw new IllegalArgumentException("Карта и владелец не могут быть null");
        }

        if (cardRepository.existsByCardNumberEncrypted(card.getCardNumberEncrypted())) {
            throw new IllegalStateException("Карта с таким номером уже существует");
        }

        card.setOwner(owner);
        card.setStatus(StatusCard.ACTIVE);
        return cardRepository.save(card);
    }

    @Override
    public Card getCardById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Карта не найдена"));
    }

    @Override
    @Transactional
    public Card updateCard(Long id, Card card) {
        Card existingCard = getCardById(id);

        if (card.getCardNumberMasked() != null) {
            existingCard.setCardNumberMasked(card.getCardNumberMasked());
        }
        if (card.getExpiryDate() != null) {
            existingCard.setExpiryDate(card.getExpiryDate());
        }
        if (card.getStatus() != null) {
            existingCard.setStatus(card.getStatus());
        }

        return cardRepository.save(existingCard);
    }

    @Override
    @Transactional
    public void deleteCard(Long id) {
        if (!cardRepository.existsById(id)) {
            throw new EntityNotFoundException("Карта не найдена");
        }
        cardRepository.deleteById(id);
    }

    @Override
    public Page<Card> getUserCards(User user, Pageable pageable) {
        if (user == null) {
            throw new IllegalArgumentException("Пользователь не может быть null");
        }
        return cardRepository.findAllByOwner(user, pageable);
    }

    @Override
    public Page<Card> getCardsByStatus(StatusCard status, Pageable pageable) {
        if (status == null) {
            throw new IllegalArgumentException("Статус не может быть null");
        }
        return cardRepository.findAllByStatus(status, pageable);
    }

    @Override
    public Page<Card> getCardsByBalanceRange(BigDecimal min, BigDecimal max, Pageable pageable) {
        if (min == null || max == null || min.compareTo(max) > 0) {
            throw new IllegalArgumentException("Некорректный диапазон баланса");
        }
        return cardRepository.findAllByBalanceBetween(min, max, pageable);
    }

    @Override
    @Transactional
    public Card blockCard(Long cardId, User user) {
        Card card = cardRepository.findByIdAndOwner(cardId, user)
                .orElseThrow(() -> new EntityNotFoundException("Карта не найдена или не принадлежит пользователю"));

        if (card.getStatus() == StatusCard.BLOCKED) {
            throw new IllegalStateException("Карта уже заблокирована");
        }

        card.setStatus(StatusCard.BLOCKED);
        return cardRepository.save(card);
    }

    @Override
    @Transactional
    public Card unblockCard(Long cardId, User user) {
        Card card = cardRepository.findByIdAndOwner(cardId, user)
                .orElseThrow(() -> new EntityNotFoundException("Карта не найдена или не принадлежит пользователю"));

        if (card.getStatus() != StatusCard.BLOCKED) {
            throw new IllegalStateException("Карта не заблокирована");
        }

        card.setStatus(StatusCard.ACTIVE);
        return cardRepository.save(card);
    }
}

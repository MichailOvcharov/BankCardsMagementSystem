package com.example.bankcards.service;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.StatusCard;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface CardService {
    // CRUD
    Card createCard(Card card, User owner);
    Card getCardById(Long id);
    Card updateCard(Long id, Card card);
    void deleteCard(Long id);

    // Поиск и фильтрация
    Page<Card> getUserCards(User user, Pageable pageable);
    Page<Card> getCardsByStatus(StatusCard status, Pageable pageable);
    Page<Card> getCardsByBalanceRange(BigDecimal min, BigDecimal max, Pageable pageable);

    // Бизнес-операции
    Card blockCard(Long cardId, User user);
    Card unblockCard(Long cardId, User user);
}

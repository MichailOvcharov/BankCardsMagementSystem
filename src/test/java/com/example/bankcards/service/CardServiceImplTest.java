package com.example.bankcards.service;

import static org.junit.jupiter.api.Assertions.*;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.StatusCard;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.EntityNotFoundException;
import com.example.bankcards.repository.CardRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

//import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private CardServiceImpl cardService;

    @Test
    void createCard_ShouldSuccessfullyCreateCard() {
        // given
        User owner = new User();
        owner.setId(1L);

        Card card = new Card();
        card.setCardNumberEncrypted("encrypted_number");
        card.setCardNumberMasked("**** **** **** 1234");

        when(cardRepository.existsByCardNumberEncrypted(any())).thenReturn(false);
        when(cardRepository.save(any())).thenReturn(card);

        // when
        Card result = cardService.createCard(card, owner);

        // then
        assertNotNull(result);
        assertEquals(StatusCard.ACTIVE, result.getStatus());
        assertEquals(owner, result.getOwner());
        verify(cardRepository).save(card);
    }

    @Test
    void createCard_ShouldThrowExceptionWhenCardOrOwnerIsNull() {
        assertThrows(IllegalArgumentException.class, () -> cardService.createCard(null, new User()));
        assertThrows(IllegalArgumentException.class, () -> cardService.createCard(new Card(), null));
    }

    @Test
    void createCard_ShouldThrowExceptionWhenCardNumberExists() {
        // given
        Card card = new Card();
        card.setCardNumberEncrypted("existing_number");
        User owner = new User();

        when(cardRepository.existsByCardNumberEncrypted(any())).thenReturn(true);

        // when & then
        assertThrows(IllegalStateException.class, () -> cardService.createCard(card, owner));
    }

    @Test
    void getCardById_ShouldReturnCard() {
        // given
        Long cardId = 1L;
        Card expectedCard = new Card();
        expectedCard.setId(cardId);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(expectedCard));

        // when
        Card result = cardService.getCardById(cardId);

        // then
        assertEquals(expectedCard, result);
    }



    @Test
    void updateCard_ShouldUpdateFields() {
        // given
        Long cardId = 1L;
        Card existingCard = new Card();
        existingCard.setId(cardId);
        existingCard.setCardNumberMasked("old_mask");
        existingCard.setExpiryDate(LocalDate.of(2023, 1, 31));
        existingCard.setStatus(StatusCard.ACTIVE);

        Card updates = new Card();
        updates.setCardNumberMasked("new_mask");
        updates.setExpiryDate(LocalDate.of(2023, 2, 24));
        updates.setStatus(StatusCard.BLOCKED);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(existingCard));
        when(cardRepository.save(any())).thenReturn(existingCard);

        // when
        Card result = cardService.updateCard(cardId, updates);

        // then
        assertEquals("new_mask", result.getCardNumberMasked());
        assertEquals(LocalDate.of(2023, 2, 24), result.getExpiryDate());
        assertEquals(StatusCard.BLOCKED, result.getStatus());
    }

    @Test
    void updateCard_ShouldNotUpdateNullFields() {
        // given
        Long cardId = 1L;
        Card existingCard = new Card();
        existingCard.setId(cardId);
        existingCard.setCardNumberMasked("old_mask");
        existingCard.setExpiryDate(LocalDate.of(2023, 1, 31));

        existingCard.setStatus(StatusCard.ACTIVE);

        Card updates = new Card();
        updates.setExpiryDate(LocalDate.of(2024, 2, 24));

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(existingCard));
        when(cardRepository.save(any())).thenReturn(existingCard);

        // when
        Card result = cardService.updateCard(cardId, updates);

        // then
        assertEquals("old_mask", result.getCardNumberMasked());
        assertEquals(LocalDate.of(2024, 2, 24), result.getExpiryDate());
        assertEquals(StatusCard.ACTIVE, result.getStatus());
    }

    @Test
    void deleteCard_ShouldDeleteWhenCardExists() {
        // given
        Long cardId = 1L;
        when(cardRepository.existsById(cardId)).thenReturn(true);

        // when
        cardService.deleteCard(cardId);

        // then
        verify(cardRepository).deleteById(cardId);
    }


    @Test
    void getUserCards_ShouldReturnCardsPage() {
        // given
        User user = new User();
        user.setId(1L);
        Pageable pageable = Pageable.unpaged();
        Page<Card> expectedPage = new PageImpl<>(Collections.singletonList(new Card()));

        when(cardRepository.findAllByOwner(user, pageable)).thenReturn(expectedPage);

        // when
        Page<Card> result = cardService.getUserCards(user, pageable);

        // then
        assertEquals(expectedPage, result);
    }

    @Test
    void getUserCards_ShouldThrowExceptionWhenUserIsNull() {
        assertThrows(IllegalArgumentException.class, () -> cardService.getUserCards(null, Pageable.unpaged()));
    }


    @Test
    void getCardsByStatus_ShouldReturnCardsPage() {
        // given
        StatusCard status = StatusCard.ACTIVE;
        Pageable pageable = Pageable.unpaged();
        Page<Card> expectedPage = new PageImpl<>(Collections.singletonList(new Card()));

        when(cardRepository.findAllByStatus(status, pageable)).thenReturn(expectedPage);

        // when
        Page<Card> result = cardService.getCardsByStatus(status, pageable);

        // then
        assertEquals(expectedPage, result);
    }

    @Test
    void getCardsByStatus_ShouldThrowExceptionWhenStatusIsNull() {
        assertThrows(IllegalArgumentException.class, () -> cardService.getCardsByStatus(null, Pageable.unpaged()));
    }

    @Test
    void getCardsByBalanceRange_ShouldReturnCardsPage() {
        // given
        BigDecimal min = BigDecimal.valueOf(100);
        BigDecimal max = BigDecimal.valueOf(1000);
        Pageable pageable = Pageable.unpaged();
        Page<Card> expectedPage = new PageImpl<>(Collections.singletonList(new Card()));

        when(cardRepository.findAllByBalanceBetween(min, max, pageable)).thenReturn(expectedPage);

        // when
        Page<Card> result = cardService.getCardsByBalanceRange(min, max, pageable);

        // then
        assertEquals(expectedPage, result);
    }

    @Test
    void getCardsByBalanceRange_ShouldThrowExceptionWhenRangeInvalid() {
        BigDecimal min = BigDecimal.valueOf(1000);
        BigDecimal max = BigDecimal.valueOf(100);

        assertThrows(IllegalArgumentException.class, () ->
                cardService.getCardsByBalanceRange(null, max, Pageable.unpaged()));
        assertThrows(IllegalArgumentException.class, () ->
                cardService.getCardsByBalanceRange(min, null, Pageable.unpaged()));
        assertThrows(IllegalArgumentException.class, () ->
                cardService.getCardsByBalanceRange(min, max, Pageable.unpaged()));
    }

    @Test
    void blockCard_ShouldBlockActiveCard() {
        // given
        Long cardId = 1L;
        User user = new User();
        Card card = new Card();
        card.setId(cardId);
        card.setOwner(user);
        card.setStatus(StatusCard.ACTIVE);

        when(cardRepository.findByIdAndOwner(cardId, user)).thenReturn(Optional.of(card));
        when(cardRepository.save(any())).thenReturn(card);

        // when
        Card result = cardService.blockCard(cardId, user);

        // then
        assertEquals(StatusCard.BLOCKED, result.getStatus());
    }

    @Test
    void blockCard_ShouldThrowExceptionWhenCardAlreadyBlocked() {
        // given
        Long cardId = 1L;
        User user = new User();
        Card card = new Card();
        card.setId(cardId);
        card.setOwner(user);
        card.setStatus(StatusCard.BLOCKED);

        when(cardRepository.findByIdAndOwner(cardId, user)).thenReturn(Optional.of(card));

        // when & then
        assertThrows(IllegalStateException.class, () -> cardService.blockCard(cardId, user));
    }

    @Test
    void unblockCard_ShouldUnblockBlockedCard() {
        // given
        Long cardId = 1L;
        User user = new User();
        Card card = new Card();
        card.setId(cardId);
        card.setOwner(user);
        card.setStatus(StatusCard.BLOCKED);

        when(cardRepository.findByIdAndOwner(cardId, user)).thenReturn(Optional.of(card));
        when(cardRepository.save(any())).thenReturn(card);

        // when
        Card result = cardService.unblockCard(cardId, user);

        // then
        assertEquals(StatusCard.ACTIVE, result.getStatus());
    }

    @Test
    void unblockCard_ShouldThrowExceptionWhenCardNotBlocked() {
        // given
        Long cardId = 1L;
        User user = new User();
        Card card = new Card();
        card.setId(cardId);
        card.setOwner(user);
        card.setStatus(StatusCard.ACTIVE);

        when(cardRepository.findByIdAndOwner(cardId, user)).thenReturn(Optional.of(card));

        // when & then
        assertThrows(IllegalStateException.class, () -> cardService.unblockCard(cardId, user));
    }


}

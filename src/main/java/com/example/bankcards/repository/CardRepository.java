package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.StatusCard;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {

    // Найти все карты пользователя с пагинацией (для просмотра списка)
    Page<Card> findAllByOwner(User owner, Pageable pageable);

    // Найти карту по ID и владельцу (для проверки принадлежности)
    Optional<Card> findByIdAndOwner(Long id, User owner);

    // Заблокировать карту по ID (обновление статуса)
    @Modifying
    @Query("UPDATE Card c SET c.status = 'BLOCKED' WHERE c.id = :id AND c.owner = :owner")
    int blockCard(@Param("id") Long id, @Param("owner") User owner);

    // Проверить, принадлежит ли карта пользователю
    boolean existsByIdAndOwner(Long id, User owner);

    // Найти карту по зашифрованному номеру
    Optional<Card> findByCardNumberEncrypted(String cardNumberEncrypted);

    // Найти все карты по владельцу (User)
    List<Card> findAllByOwner(User owner);

    Page<Card> findAllByBalanceBetween(BigDecimal min, BigDecimal max, Pageable pageable);

    boolean existsByCardNumberEncrypted(String cardNumberEncrypted);

    // Найти все активные карты
    List<Card> findAllByStatus(StatusCard status);

    Page<Card> findAllByStatus(StatusCard status, Pageable pageable);

    // Найти все карты с истекающим сроком действия
    List<Card> findAllByExpiryDateBefore(LocalDate date);

    // Найти карты с балансом больше указанного
    List<Card> findAllByBalanceGreaterThan(BigDecimal amount);

    // Найти карты с балансом меньше указанного
    List<Card> findAllByBalanceLessThan(BigDecimal amount);

    // Обновить статус карты по ID
    @Modifying
    @Query("UPDATE Card c SET c.status = :status WHERE c.id = :id")
    void updateCardStatus(@Param("id") Long id, @Param("status") StatusCard status);

    // Обновить баланс карты (увеличить на указанную сумму)
    @Modifying
    @Query("UPDATE Card c SET c.balance = c.balance + :amount WHERE c.id = :id")
    void increaseBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);

    // Обновить баланс карты (уменьшить на указанную сумму)
    @Modifying
    @Query("UPDATE Card c SET c.balance = c.balance - :amount WHERE c.id = :id")
    void decreaseBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);

    // Проверить существование карты по маскированному номеру
    boolean existsByCardNumberMasked(String cardNumberMasked);

    // Найти карты по диапазону дат создания
    List<Card> findAllByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}

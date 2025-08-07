package com.example.bankcards.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cards")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_number_encrypted", nullable = false)
    private String cardNumberEncrypted;  // Зашифрованный номер карты

    @Column(name = "card_number_masked", nullable = false, length = 19)
    private String cardNumberMasked;  // Маскированный номер (**** **** **** 1234)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User owner;  // Владелец карты

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;  // Срок действия

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusCard status = StatusCard.ACTIVE;  // Статус: ACTIVE, BLOCKED, EXPIRED

    @Column(name = "balance", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;  // Баланс

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();  // Дата создания

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();  // Дата обновления

    @OneToMany(mappedBy = "fromCard", cascade = CascadeType.ALL)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Transfer> outgoingTransfers = new ArrayList<>();  // Исходящие переводы

    @OneToMany(mappedBy = "toCard", cascade = CascadeType.ALL)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Transfer> incomingTransfers = new ArrayList<>();  // Входящие переводы
}

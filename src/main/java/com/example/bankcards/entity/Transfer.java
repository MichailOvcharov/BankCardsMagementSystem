package com.example.bankcards.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_card_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Card fromCard;  // Карта отправителя

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_card_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Card toCard;  // Карта получателя

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;  // Сумма перевода

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusTransfer status = StatusTransfer.PENDING;  // Статус: PENDING, COMPLETED, FAILED

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();  // Дата создания

    @Column(name = "completed_at")
    private LocalDateTime completedAt;  // Дата завершения
}

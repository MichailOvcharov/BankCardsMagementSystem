package com.example.bankcards.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransferRequestDTO {
    private Long fromCardId;
    private Long toCardId;
    private BigDecimal amount;
}

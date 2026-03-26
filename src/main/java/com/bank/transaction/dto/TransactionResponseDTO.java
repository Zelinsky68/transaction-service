package com.bank.transaction.dto;

import com.bank.transaction.model.TransactionStatus;
import com.bank.transaction.model.TransactionType;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponseDTO {
    private Long id;
    private String transactionId;
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private String currency;
    private TransactionStatus status;
    private TransactionType type;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private String errorMessage;
}

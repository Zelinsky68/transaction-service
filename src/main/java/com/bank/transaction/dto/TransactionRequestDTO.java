package com.bank.transaction.dto;

import com.bank.transaction.model.TransactionType;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransactionRequestDTO {
    
    @NotNull(message = "From account ID is required")
    @Positive(message = "From account ID must be positive")
    private Long fromAccountId;
    
    @NotNull(message = "To account ID is required")
    @Positive(message = "To account ID must be positive")
    private Long toAccountId;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @DecimalMax(value = "10000000", message = "Amount exceeds maximum limit")
    private BigDecimal amount;
    
    private String currency = "RUB";
    
    @NotNull(message = "Transaction type is required")
    private TransactionType type;
    
    @Size(max = 500, message = "Description too long")
    private String description;
}

package com.finance.backend.dto.request;

import com.finance.backend.model.enums.TransactionType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class UpdateTransactionRequest {

    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    private TransactionType type;

    private String category;

    private LocalDate date;

    @Size(max = 500, message = "Notes must be under 500 characters")
    private String notes;
}

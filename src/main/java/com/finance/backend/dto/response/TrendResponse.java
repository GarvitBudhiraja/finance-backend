package com.finance.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class TrendResponse {
    private int year;
    private int month;
    private String type;       // "INCOME" or "EXPENSE"
    private BigDecimal total;
}

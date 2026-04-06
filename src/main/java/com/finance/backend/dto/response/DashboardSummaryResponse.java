package com.finance.backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class DashboardSummaryResponse {
    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netBalance;
    private long totalTransactions;
    private List<CategorySummaryResponse> incomeByCategory;
    private List<CategorySummaryResponse> expensesByCategory;
    private List<TransactionResponse> recentActivity;
}

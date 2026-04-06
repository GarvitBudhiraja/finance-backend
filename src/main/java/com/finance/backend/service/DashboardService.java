package com.finance.backend.service;

import com.finance.backend.dto.response.CategorySummaryResponse;
import com.finance.backend.dto.response.DashboardSummaryResponse;
import com.finance.backend.dto.response.TrendResponse;
import com.finance.backend.model.enums.TransactionType;
import com.finance.backend.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final TransactionService transactionService;

    // VIEWER and above can access dashboard
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    public DashboardSummaryResponse getSummary() {
        BigDecimal totalIncome   = transactionRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = transactionRepository.sumByType(TransactionType.EXPENSE);
        BigDecimal netBalance    = totalIncome.subtract(totalExpenses);
        long total               = transactionRepository.count();

        List<CategorySummaryResponse> incomeByCategory   = getCategoryBreakdown(TransactionType.INCOME);
        List<CategorySummaryResponse> expensesByCategory = getCategoryBreakdown(TransactionType.EXPENSE);

        var recent = transactionRepository.findTop10ByOrderByCreatedAtDesc()
                .stream()
                .map(transactionService::toResponse)
                .toList();

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .totalTransactions(total)
                .incomeByCategory(incomeByCategory)
                .expensesByCategory(expensesByCategory)
                .recentActivity(recent)
                .build();
    }

    // ANALYST and above can access category breakdown
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public List<CategorySummaryResponse> getCategoryBreakdown(TransactionType type) {
        return transactionRepository.sumByCategory(type)
                .stream()
                .map(row -> new CategorySummaryResponse(
                        (String) row[0],
                        (BigDecimal) row[1]
                ))
                .toList();
    }

    // ANALYST and above can access trends
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    public List<TrendResponse> getMonthlyTrend(int months) {
        LocalDate from = LocalDate.now().minusMonths(months);
        return transactionRepository.monthlyTrend(from)
                .stream()
                .map(row -> new TrendResponse(
                        ((Number) row[0]).intValue(),
                        ((Number) row[1]).intValue(),
                        row[2].toString(),
                        (BigDecimal) row[3]
                ))
                .toList();
    }
}

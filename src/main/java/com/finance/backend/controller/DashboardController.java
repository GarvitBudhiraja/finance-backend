package com.finance.backend.controller;

import com.finance.backend.dto.response.ApiResponse;
import com.finance.backend.dto.response.CategorySummaryResponse;
import com.finance.backend.dto.response.DashboardSummaryResponse;
import com.finance.backend.dto.response.TrendResponse;
import com.finance.backend.model.enums.TransactionType;
import com.finance.backend.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Dashboard", description = "Aggregated financial insights")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(
        summary = "Full dashboard summary [VIEWER+]",
        description = "Returns total income, expenses, net balance, category breakdown, and recent activity."
    )
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getSummary()));
    }

    @GetMapping("/by-category")
    @Operation(
        summary = "Category breakdown by type [ANALYST+]",
        description = "Returns total amounts grouped by category for INCOME or EXPENSE."
    )
    public ResponseEntity<ApiResponse<List<CategorySummaryResponse>>> getByCategory(
            @RequestParam TransactionType type) {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getCategoryBreakdown(type)));
    }

    @GetMapping("/trends")
    @Operation(
        summary = "Monthly income/expense trends [ANALYST+]",
        description = "Returns monthly aggregated totals for the past N months (default 6)."
    )
    public ResponseEntity<ApiResponse<List<TrendResponse>>> getMonthlyTrend(
            @RequestParam(defaultValue = "6") int months) {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getMonthlyTrend(months)));
    }
}

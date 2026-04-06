package com.finance.backend.repository;

import com.finance.backend.model.Transaction;
import com.finance.backend.model.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Filtered listing with pagination
    @Query("""
        SELECT t FROM Transaction t
        WHERE (:type IS NULL OR t.type = :type)
          AND (:category IS NULL OR LOWER(t.category) = LOWER(:category))
          AND (:from IS NULL OR t.date >= :from)
          AND (:to IS NULL OR t.date <= :to)
        ORDER BY t.date DESC
    """)
    Page<Transaction> findWithFilters(
            @Param("type") TransactionType type,
            @Param("category") String category,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable
    );

    // Dashboard: total by type
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.type = :type")
    BigDecimal sumByType(@Param("type") TransactionType type);

    // Dashboard: totals grouped by category
    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t WHERE t.type = :type GROUP BY t.category")
    List<Object[]> sumByCategory(@Param("type") TransactionType type);

    // Dashboard: monthly trend
    @Query("""
        SELECT FUNCTION('YEAR', t.date), FUNCTION('MONTH', t.date), t.type, SUM(t.amount)
        FROM Transaction t
        WHERE t.date >= :from
        GROUP BY FUNCTION('YEAR', t.date), FUNCTION('MONTH', t.date), t.type
        ORDER BY FUNCTION('YEAR', t.date), FUNCTION('MONTH', t.date)
    """)
    List<Object[]> monthlyTrend(@Param("from") LocalDate from);

    // Recent transactions
    List<Transaction> findTop10ByOrderByCreatedAtDesc();
}

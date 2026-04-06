package com.finance.backend;

import com.finance.backend.dto.request.CreateTransactionRequest;
import com.finance.backend.dto.request.UpdateTransactionRequest;
import com.finance.backend.dto.response.TransactionResponse;
import com.finance.backend.exception.ResourceNotFoundException;
import com.finance.backend.model.Transaction;
import com.finance.backend.model.User;
import com.finance.backend.model.enums.Role;
import com.finance.backend.model.enums.TransactionType;
import com.finance.backend.model.enums.UserStatus;
import com.finance.backend.repository.TransactionRepository;
import com.finance.backend.repository.UserRepository;
import com.finance.backend.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private TransactionService transactionService;

    private User adminUser;
    private Transaction sampleTransaction;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id(1L)
                .name("Admin User")
                .email("admin@example.com")
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        sampleTransaction = Transaction.builder()
                .id(1L)
                .amount(new BigDecimal("1500.00"))
                .type(TransactionType.INCOME)
                .category("Salary")
                .date(LocalDate.now())
                .notes("Monthly salary")
                .createdBy(adminUser)
                .build();
    }

    // --- Create ---

    @Test
    void create_success() {
        CreateTransactionRequest request = new CreateTransactionRequest();
        request.setAmount(new BigDecimal("1500.00"));
        request.setType(TransactionType.INCOME);
        request.setCategory("Salary");
        request.setDate(LocalDate.now());
        request.setNotes("Monthly salary");

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(adminUser));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(sampleTransaction);

        TransactionResponse response = transactionService.create(request, "admin@example.com");

        assertThat(response.getAmount()).isEqualByComparingTo("1500.00");
        assertThat(response.getType()).isEqualTo(TransactionType.INCOME);
        assertThat(response.getCategory()).isEqualTo("Salary");
        assertThat(response.getCreatedByEmail()).isEqualTo("admin@example.com");
        verify(transactionRepository).save(any(Transaction.class));
    }

    // --- Get by ID ---

    @Test
    void getById_found() {
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(sampleTransaction));

        TransactionResponse response = transactionService.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getCategory()).isEqualTo("Salary");
    }

    @Test
    void getById_notFound_throws() {
        when(transactionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // --- Update ---

    @Test
    void update_partialFields_onlyUpdatesProvided() {
        UpdateTransactionRequest request = new UpdateTransactionRequest();
        request.setCategory("Freelance");  // Only updating category

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(sampleTransaction));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        TransactionResponse response = transactionService.update(1L, request);

        assertThat(response.getCategory()).isEqualTo("Freelance");
        assertThat(response.getAmount()).isEqualByComparingTo("1500.00"); // unchanged
        assertThat(response.getType()).isEqualTo(TransactionType.INCOME); // unchanged
    }

    // --- Delete ---

    @Test
    void delete_success() {
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(sampleTransaction));

        transactionService.delete(1L);

        verify(transactionRepository).delete(sampleTransaction);
    }

    @Test
    void delete_notFound_throws() {
        when(transactionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

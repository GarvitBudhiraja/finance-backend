package com.finance.backend.service;

import com.finance.backend.dto.request.CreateTransactionRequest;
import com.finance.backend.dto.request.UpdateTransactionRequest;
import com.finance.backend.dto.response.TransactionResponse;
import com.finance.backend.exception.ResourceNotFoundException;
import com.finance.backend.model.Transaction;
import com.finance.backend.model.User;
import com.finance.backend.model.enums.TransactionType;
import com.finance.backend.repository.TransactionRepository;
import com.finance.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    // Viewers and above can list transactions
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    public Page<TransactionResponse> getTransactions(
            TransactionType type,
            String category,
            LocalDate from,
            LocalDate to,
            Pageable pageable) {

        return transactionRepository
                .findWithFilters(type, category, from, to, pageable)
                .map(this::toResponse);
    }

    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    public TransactionResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    // Only ADMIN can create, update, delete
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public TransactionResponse create(CreateTransactionRequest request, String creatorEmail) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + creatorEmail));

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory().trim())
                .date(request.getDate())
                .notes(request.getNotes())
                .createdBy(creator)
                .build();

        return toResponse(transactionRepository.save(transaction));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public TransactionResponse update(Long id, UpdateTransactionRequest request) {
        Transaction transaction = findOrThrow(id);

        if (request.getAmount() != null)   transaction.setAmount(request.getAmount());
        if (request.getType() != null)     transaction.setType(request.getType());
        if (request.getCategory() != null) transaction.setCategory(request.getCategory().trim());
        if (request.getDate() != null)     transaction.setDate(request.getDate());
        if (request.getNotes() != null)    transaction.setNotes(request.getNotes());

        return toResponse(transactionRepository.save(transaction));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void delete(Long id) {
        Transaction transaction = findOrThrow(id);
        transactionRepository.delete(transaction);
    }

    // --- Helpers ---

    private Transaction findOrThrow(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
    }

    public TransactionResponse toResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .amount(t.getAmount())
                .type(t.getType())
                .category(t.getCategory())
                .date(t.getDate())
                .notes(t.getNotes())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .createdByName(t.getCreatedBy().getName())
                .createdByEmail(t.getCreatedBy().getEmail())
                .build();
    }
}

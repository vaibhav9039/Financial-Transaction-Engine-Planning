package com.financial.engine.repository;

import com.financial.engine.domain.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, UUID> {
    Optional<JournalEntry> findByTransactionId(String transactionId);
    Optional<JournalEntry> findByIdempotencyKey(String idempotencyKey);
}

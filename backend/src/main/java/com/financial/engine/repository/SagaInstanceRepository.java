package com.financial.engine.repository;

import com.financial.engine.domain.SagaInstance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SagaInstanceRepository extends JpaRepository<SagaInstance, UUID> {
    Optional<SagaInstance> findBySagaId(String sagaId);
    Optional<SagaInstance> findByTransactionId(String transactionId);
    Optional<SagaInstance> findByIdempotencyKey(String idempotencyKey);
}

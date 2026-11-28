package com.financial.engine.saga;

import com.financial.engine.config.KafkaConfig;
import com.financial.engine.domain.JournalEntry;
import com.financial.engine.domain.SagaInstance;
import com.financial.engine.domain.SagaStatus;
import com.financial.engine.dto.TransferRequestDto;
import com.financial.engine.dto.TransferResponseDto;
import com.financial.engine.exception.IdempotencyException;
import com.financial.engine.repository.JournalEntryRepository;
import com.financial.engine.repository.SagaInstanceRepository;
import com.financial.engine.service.AccountService;
import com.financial.engine.service.CurrencyService;
import com.financial.engine.service.DistributedLockService;
import com.financial.engine.service.LedgerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferSagaOrchestrator {

    private final SagaInstanceRepository sagaInstanceRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final AccountService accountService;
    private final LedgerService ledgerService;
    private final CurrencyService currencyService;
    private final DistributedLockService lockService;
    private final SagaEventEmitterService eventEmitterService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public TransferResponseDto initiateTransferSaga(TransferRequestDto request) {
        // 1. Idempotency Check
        Optional<SagaInstance> existingSaga = sagaInstanceRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (existingSaga.isPresent()) {
            SagaInstance saga = existingSaga.get();
            log.info("Duplicate Transfer Saga request detected with idempotencyKey: {}", request.getIdempotencyKey());
            return buildResponse(saga, "Duplicate transaction request (idempotent response)");
        }

        // 2. Resolve Account details & Currencies
        var sourceAcc = accountService.getAccountById(request.getSourceAccountId());
        var targetAcc = accountService.getAccountById(request.getTargetAccountId());

        String transferCurrency = (request.getCurrency() != null && !request.getCurrency().isBlank()) 
                ? request.getCurrency() : sourceAcc.getCurrency();

        BigDecimal sourceAmount = currencyService.convertAmount(request.getAmount(), transferCurrency, sourceAcc.getCurrency());
        BigDecimal targetAmount = currencyService.convertAmount(request.getAmount(), transferCurrency, targetAcc.getCurrency());

        String sagaId = "SAGA-" + UUID.randomUUID().toString().substring(0, 8);
        String transactionId = "TX-" + UUID.randomUUID().toString().substring(0, 8);

        SagaInstance sagaInstance = SagaInstance.builder()
                .sagaId(sagaId)
                .transactionId(transactionId)
                .idempotencyKey(request.getIdempotencyKey())
                .currentState(SagaStatus.STARTED)
                .sourceAccountId(sourceAcc.getId())
                .targetAccountId(targetAcc.getId())
                .sourceAmount(sourceAmount)
                .sourceCurrency(sourceAcc.getCurrency())
                .targetAmount(targetAmount)
                .targetCurrency(targetAcc.getCurrency())
                .simulateFailureStep(request.getSimulateFailureStep())
                .build();

        sagaInstanceRepository.save(sagaInstance);

        SagaEvent event = SagaEvent.builder()
                .sagaId(sagaId)
                .transactionId(transactionId)
                .idempotencyKey(request.getIdempotencyKey())
                .eventType(SagaStatus.STARTED)
                .sourceAccountId(sourceAcc.getId())
                .targetAccountId(targetAcc.getId())
                .sourceAmount(sourceAmount)
                .sourceCurrency(sourceAcc.getCurrency())
                .targetAmount(targetAmount)
                .targetCurrency(targetAcc.getCurrency())
                .description(request.getDescription() != null ? request.getDescription() : "Funds Transfer")
                .simulateFailureStep(request.getSimulateFailureStep())
                .build();

        emitSagaLifecycleEvent(event);
        
        // Trigger Saga Steps
        processNextSagaStep(event);

        // Re-read updated Saga instance
        SagaInstance finalState = sagaInstanceRepository.findBySagaId(sagaId).orElse(sagaInstance);
        return buildResponse(finalState, "Transfer Saga execution completed");
    }

    public void processNextSagaStep(SagaEvent event) {
        String lockKey = "saga:" + event.getSourceAccountId();
        String lockValue = event.getSagaId();

        try {
            // Step 1: Reserve Funds
            if (event.getEventType() == SagaStatus.STARTED) {
                log.info("SAGA [{}] STEP 1: Reserving funds on source account...", event.getSagaId());
                boolean acquired = lockService.acquireLock(lockKey, lockValue, 5);
                if (!acquired && "LOCK_TIMEOUT".equals(event.getSimulateFailureStep())) {
                    handleSagaFailure(event, "Failed to acquire distributed Redis lock for account reservation");
                    return;
                }

                try {
                    accountService.reserveFunds(event.getSourceAccountId(), event.getSourceAmount());
                    updateSagaState(event.getSagaId(), SagaStatus.FUNDS_RESERVED, null);
                    event.setEventType(SagaStatus.FUNDS_RESERVED);
                    emitSagaLifecycleEvent(event);
                } catch (Exception ex) {
                    handleSagaFailure(event, "Fund reservation failed: " + ex.getMessage());
                    return;
                } finally {
                    lockService.releaseLock(lockKey, lockValue);
                }
            }

            // Step 2: Risk / Fraud Verification
            if (event.getEventType() == SagaStatus.FUNDS_RESERVED) {
                log.info("SAGA [{}] STEP 2: Running Risk & Fraud Assessment...", event.getSagaId());
                if ("RISK_FAILURE".equals(event.getSimulateFailureStep())) {
                    handleSagaFailure(event, "Simulated Fraud Rejection: Transaction flagged by Risk Engine");
                    return;
                }

                updateSagaState(event.getSagaId(), SagaStatus.RISK_APPROVED, null);
                event.setEventType(SagaStatus.RISK_APPROVED);
                emitSagaLifecycleEvent(event);
            }

            // Step 3: Double-Entry Ledger Posting (ACID)
            if (event.getEventType() == SagaStatus.RISK_APPROVED) {
                log.info("SAGA [{}] STEP 3: Executing Double-Entry Ledger Posting...", event.getSagaId());
                if ("LEDGER_FAILURE".equals(event.getSimulateFailureStep())) {
                    handleSagaFailure(event, "Simulated Database Lock/Constraint Failure during ledger posting");
                    return;
                }

                try {
                    BigDecimal feeAmount = BigDecimal.ZERO;
                    if ("TRUE".equalsIgnoreCase(String.valueOf(event.getSimulateFailureStep())) || event.getDescription().contains("Fee")) {
                        feeAmount = event.getSourceAmount().multiply(new BigDecimal("0.0025")).setScale(4, java.math.RoundingMode.HALF_EVEN);
                    }

                    ledgerService.executeDoubleEntryPosting(
                            event.getTransactionId(),
                            event.getIdempotencyKey(),
                            event.getDescription(),
                            event.getSourceAccountId(),
                            event.getSourceAmount(),
                            event.getSourceCurrency(),
                            event.getTargetAccountId(),
                            event.getTargetAmount(),
                            event.getTargetCurrency(),
                            feeAmount
                    );

                    updateSagaState(event.getSagaId(), SagaStatus.LEDGER_POSTED, null);
                    event.setEventType(SagaStatus.LEDGER_POSTED);
                    emitSagaLifecycleEvent(event);
                } catch (Exception ex) {
                    handleSagaFailure(event, "Ledger posting failed: " + ex.getMessage());
                    return;
                }
            }

            // Step 4: Finalize & Complete Saga
            if (event.getEventType() == SagaStatus.LEDGER_POSTED) {
                log.info("SAGA [{}] STEP 4: Finalizing Saga and releasing holds...", event.getSagaId());
                updateSagaState(event.getSagaId(), SagaStatus.COMPLETED, null);
                event.setEventType(SagaStatus.COMPLETED);
                emitSagaLifecycleEvent(event);
            }

        } catch (Exception e) {
            log.error("Error executing Saga step for sagaId {}: {}", event.getSagaId(), e.getMessage());
            handleSagaFailure(event, "Unhandled Saga Execution Error: " + e.getMessage());
        }
    }

    private void handleSagaFailure(SagaEvent event, String reason) {
        log.warn("SAGA [{}] FAILURE DETECTED! Reason: {}. Initiating Compensating Rollback...", event.getSagaId(), reason);

        updateSagaState(event.getSagaId(), SagaStatus.REVERTING_FUNDS, reason);
        event.setEventType(SagaStatus.REVERTING_FUNDS);
        event.setFailureReason(reason);
        emitSagaLifecycleEvent(event);

        // Compensating Step A: Reverse posted journal entry if it was created
        Optional<JournalEntry> postedEntry = journalEntryRepository.findByTransactionId(event.getTransactionId());
        if (postedEntry.isPresent() && postedEntry.get().getStatus() != com.financial.engine.domain.JournalEntryStatus.REVERTED) {
            try {
                ledgerService.executeReversingPosting(postedEntry.get(), reason);
                log.info("COMPENSATION: Reversal journal entry created for transaction {}", event.getTransactionId());
            } catch (Exception ex) {
                log.error("Failed to execute reversing journal entry during compensation: {}", ex.getMessage());
            }
        }

        // Compensating Step B: Release reserved funds on source account
        try {
            accountService.releaseReservedFunds(event.getSourceAccountId(), event.getSourceAmount());
            log.info("COMPENSATION: Released reserved {} {} on source account", event.getSourceAmount(), event.getSourceCurrency());
        } catch (Exception ex) {
            log.error("Error releasing reserved funds during compensation: {}", ex.getMessage());
        }

        // Finalize Compensation State
        updateSagaState(event.getSagaId(), SagaStatus.REVERTED, reason);
        event.setEventType(SagaStatus.REVERTED);
        emitSagaLifecycleEvent(event);
    }

    /**
     * Emits each Saga state transition to connected SSE clients and publishes an audit event to Kafka.
     */
    private void emitSagaLifecycleEvent(SagaEvent event) {
        eventEmitterService.emitSagaEvent(event);
        try {
            kafkaTemplate.send(KafkaConfig.SAGA_EVENTS_TOPIC, event.getSagaId(), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.warn("Kafka publish skipped/failed for Saga [{}] ({}): {}",
                                    event.getSagaId(), event.getEventType(), ex.getMessage());
                        } else if (result != null) {
                            log.debug("Published Saga [{}] ({}) to Kafka topic {} [partition {}]",
                                    event.getSagaId(), event.getEventType(),
                                    result.getRecordMetadata().topic(),
                                    result.getRecordMetadata().partition());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Kafka producer unavailable for Saga [{}]: {}", event.getSagaId(), ex.getMessage());
        }
    }

    /**
     * Consumes published Saga lifecycle events from Kafka for distributed audit logging.
     */
    @KafkaListener(
            topics = KafkaConfig.SAGA_EVENTS_TOPIC,
            groupId = "${spring.kafka.consumer.group-id:transaction-engine-group}",
            autoStartup = "${app.kafka.listener-enabled:true}"
    )
    public void consumeSagaEvent(SagaEvent event) {
        log.info("KAFKA CONSUMER [{}]: Saga [{}] transitioned to [{}] (TX: {})",
                KafkaConfig.SAGA_EVENTS_TOPIC, event.getSagaId(), event.getEventType(), event.getTransactionId());
    }

    @Transactional
    public void updateSagaState(String sagaId, SagaStatus newStatus, String failureReason) {
        SagaInstance saga = sagaInstanceRepository.findBySagaId(sagaId)
                .orElseThrow(() -> new IllegalArgumentException("Saga instance not found: " + sagaId));
        saga.setCurrentState(newStatus);
        if (failureReason != null) {
            saga.setFailureReason(failureReason);
        }
        sagaInstanceRepository.save(saga);
    }

    private TransferResponseDto buildResponse(SagaInstance saga, String message) {
        return TransferResponseDto.builder()
                .sagaId(saga.getSagaId())
                .transactionId(saga.getTransactionId())
                .idempotencyKey(saga.getIdempotencyKey())
                .status(saga.getCurrentState())
                .sourceAccountId(saga.getSourceAccountId())
                .targetAccountId(saga.getTargetAccountId())
                .sourceAmount(saga.getSourceAmount())
                .sourceCurrency(saga.getSourceCurrency())
                .targetAmount(saga.getTargetAmount())
                .targetCurrency(saga.getTargetCurrency())
                .failureReason(saga.getFailureReason())
                .message(message)
                .build();
    }
}

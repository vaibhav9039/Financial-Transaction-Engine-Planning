package com.financial.engine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferRequestDto {

    private UUID sourceAccountId;
    private UUID targetAccountId;
    private BigDecimal amount;
    private String currency; // Currency of transfer
    private String idempotencyKey;
    private String description;
    private boolean includeFee; // Deduct transaction fee credited to Revenue account
    
    // Simulation options for testing Saga Rollbacks / Failures
    private String simulateFailureStep; // "NONE", "RISK_FAILURE", "LEDGER_FAILURE", "LOCK_TIMEOUT"
}

package com.financial.engine.domain;

public enum SagaStatus {
    STARTED,
    FUNDS_RESERVED,
    RISK_APPROVED,
    LEDGER_POSTED,
    COMPLETED,
    
    // Compensation States
    RISK_FAILED,
    LEDGER_FAILED,
    REVERTING_FUNDS,
    REVERTED,
    FAILED
}

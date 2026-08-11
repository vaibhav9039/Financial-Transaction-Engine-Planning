package com.financial.engine.saga;

import com.financial.engine.domain.SagaStatus;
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
public class SagaEvent {

    private String sagaId;
    private String transactionId;
    private String idempotencyKey;
    private SagaStatus eventType;
    
    private UUID sourceAccountId;
    private UUID targetAccountId;
    private BigDecimal sourceAmount;
    private String sourceCurrency;
    private BigDecimal targetAmount;
    private String targetCurrency;
    
    private String description;
    private String failureReason;
    private String simulateFailureStep;
}

package com.financial.engine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrialBalanceDto {

    private BigDecimal totalDebits;
    private BigDecimal totalCredits;
    private boolean isBalanced;
    private BigDecimal difference;
    private Map<String, BigDecimal> debitsByCurrency;
    private Map<String, BigDecimal> creditsByCurrency;
    private String statusMessage;
}

package com.financial.engine.dto;

import com.financial.engine.domain.AccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountDto {

    private UUID id;
    private String accountNumber;
    private String holderName;
    private AccountType type;
    private String currency;
    private String region;
    private BigDecimal balance;
    private BigDecimal reservedBalance;
    private BigDecimal availableBalance;
    private String status;
    private OffsetDateTime createdAt;
}

package com.financial.engine.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "interest_accruals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterestAccrual {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "account_number", nullable = false)
    private String accountNumber;

    @Column(name = "balance_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal balanceAmount;

    @Column(name = "interest_earned", nullable = false, precision = 19, scale = 4)
    private BigDecimal interestEarned;

    @Column(name = "apy_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal apyRate;

    @CreationTimestamp
    @Column(name = "posted_at", updatable = false)
    private OffsetDateTime postedAt;
}

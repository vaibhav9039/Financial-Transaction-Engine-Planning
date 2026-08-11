package com.financial.engine.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "reconciliation_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReconciliationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "status", nullable = false)
    private String status; // BALANCED, IMBALANCE_DETECTED

    @Column(name = "total_debits", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalDebits;

    @Column(name = "total_credits", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalCredits;

    @Column(name = "discrepancy_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal discrepancyAmount;

    @Column(name = "details")
    private String details;

    @CreationTimestamp
    @Column(name = "checked_at", updatable = false)
    private OffsetDateTime checkedAt;
}

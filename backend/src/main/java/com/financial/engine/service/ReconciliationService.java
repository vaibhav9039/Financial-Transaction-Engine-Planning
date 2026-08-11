package com.financial.engine.service;

import com.financial.engine.domain.Posting;
import com.financial.engine.domain.PostingType;
import com.financial.engine.domain.ReconciliationLog;
import com.financial.engine.repository.PostingRepository;
import com.financial.engine.repository.ReconciliationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReconciliationService {

    private final PostingRepository postingRepository;
    private final ReconciliationLogRepository reconciliationLogRepository;

    @Transactional
    public ReconciliationLog runSystemReconciliation() {
        List<Posting> postings = postingRepository.findAll();

        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (Posting p : postings) {
            if (p.getPostingType() == PostingType.DEBIT) {
                totalDebits = totalDebits.add(p.getAmount());
            } else if (p.getPostingType() == PostingType.CREDIT) {
                totalCredits = totalCredits.add(p.getAmount());
            }
        }

        BigDecimal discrepancy = totalDebits.subtract(totalCredits).abs();
        boolean isBalanced = discrepancy.compareTo(new BigDecimal("0.0001")) <= 0;
        String status = isBalanced ? "BALANCED" : "IMBALANCE_DETECTED";

        String details = isBalanced
                ? String.format("Ledger in 100%% perfect balance across %d postings. DEBIT = CREDIT.", postings.size())
                : String.format("IMBALANCE DISCOVERED! Debits: %s, Credits: %s, Delta: %s", totalDebits, totalCredits, discrepancy);

        ReconciliationLog auditLog = ReconciliationLog.builder()
                .status(status)
                .totalDebits(totalDebits)
                .totalCredits(totalCredits)
                .discrepancyAmount(discrepancy)
                .details(details)
                .build();

        ReconciliationLog saved = reconciliationLogRepository.save(auditLog);
        log.info("Completed Reconciliation Audit Check [Status: {}, Discrepancy: {}]", status, discrepancy);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ReconciliationLog> getReconciliationHistory() {
        return reconciliationLogRepository.findAllByOrderByCheckedAtDesc();
    }
}

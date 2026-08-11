package com.financial.engine.service;

import com.financial.engine.domain.ComplianceHold;
import com.financial.engine.exception.AccountNotFoundException;
import com.financial.engine.repository.ComplianceHoldRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ComplianceHoldService {

    private final ComplianceHoldRepository complianceHoldRepository;

    @Transactional(readOnly = true)
    public List<ComplianceHold> getAllHolds() {
        return complianceHoldRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public ComplianceHold approveHold(UUID holdId) {
        ComplianceHold hold = complianceHoldRepository.findById(holdId)
                .orElseThrow(() -> new AccountNotFoundException("Compliance hold not found with ID: " + holdId));

        hold.setStatus("APPROVED");
        hold.setResolvedAt(OffsetDateTime.now());
        ComplianceHold saved = complianceHoldRepository.save(hold);
        log.info("Superadmin APPROVED High-Value Compliance Hold [{}] for Saga [{}]", holdId, hold.getSagaId());
        return saved;
    }

    @Transactional
    public ComplianceHold rejectHold(UUID holdId) {
        ComplianceHold hold = complianceHoldRepository.findById(holdId)
                .orElseThrow(() -> new AccountNotFoundException("Compliance hold not found with ID: " + holdId));

        hold.setStatus("REJECTED");
        hold.setResolvedAt(OffsetDateTime.now());
        ComplianceHold saved = complianceHoldRepository.save(hold);
        log.info("Superadmin REJECTED High-Value Compliance Hold [{}] for Saga [{}]", holdId, hold.getSagaId());
        return saved;
    }
}

package com.financial.engine.repository;

import com.financial.engine.domain.ComplianceHold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ComplianceHoldRepository extends JpaRepository<ComplianceHold, UUID> {
    List<ComplianceHold> findAllByOrderByCreatedAtDesc();
    Optional<ComplianceHold> findBySagaId(String sagaId);
}

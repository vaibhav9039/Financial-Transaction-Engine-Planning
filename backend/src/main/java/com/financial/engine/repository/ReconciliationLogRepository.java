package com.financial.engine.repository;

import com.financial.engine.domain.ReconciliationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReconciliationLogRepository extends JpaRepository<ReconciliationLog, UUID> {
    List<ReconciliationLog> findAllByOrderByCheckedAtDesc();
}

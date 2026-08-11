package com.financial.engine.repository;

import com.financial.engine.domain.Posting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PostingRepository extends JpaRepository<Posting, UUID> {
    List<Posting> findByAccountIdOrderByCreatedAtDesc(UUID accountId);
}

package com.financial.engine.dto;

import com.financial.engine.domain.JournalEntryStatus;
import com.financial.engine.domain.PostingType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JournalEntryDto {

    private UUID id;
    private String transactionId;
    private String idempotencyKey;
    private String description;
    private JournalEntryStatus status;
    private OffsetDateTime createdAt;
    private List<PostingDto> postings;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PostingDto {
        private UUID id;
        private UUID accountId;
        private String accountNumber;
        private String holderName;
        private PostingType postingType;
        private BigDecimal amount;
        private String currency;
    }
}

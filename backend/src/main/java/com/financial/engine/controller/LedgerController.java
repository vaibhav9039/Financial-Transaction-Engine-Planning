package com.financial.engine.controller;

import com.financial.engine.dto.JournalEntryDto;
import com.financial.engine.dto.TrialBalanceDto;
import com.financial.engine.service.LedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ledger")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LedgerController {

    private final LedgerService ledgerService;

    @GetMapping("/entries")
    public ResponseEntity<List<JournalEntryDto>> getJournalEntries() {
        return ResponseEntity.ok(ledgerService.getAllJournalEntries());
    }

    @GetMapping("/trial-balance")
    public ResponseEntity<TrialBalanceDto> getTrialBalance() {
        return ResponseEntity.ok(ledgerService.calculateTrialBalance());
    }
}

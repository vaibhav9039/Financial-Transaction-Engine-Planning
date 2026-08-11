package com.financial.engine.controller;

import com.financial.engine.domain.ReconciliationLog;
import com.financial.engine.service.ReconciliationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reconciliation")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    @PostMapping("/run")
    public ResponseEntity<ReconciliationLog> runReconciliation() {
        return ResponseEntity.ok(reconciliationService.runSystemReconciliation());
    }

    @GetMapping("/history")
    public ResponseEntity<List<ReconciliationLog>> getHistory() {
        return ResponseEntity.ok(reconciliationService.getReconciliationHistory());
    }
}

package com.financial.engine.controller;

import com.financial.engine.domain.ComplianceHold;
import com.financial.engine.service.ComplianceHoldService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/compliance")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ComplianceController {

    private final ComplianceHoldService complianceHoldService;

    @GetMapping("/holds")
    public ResponseEntity<List<ComplianceHold>> getComplianceHolds() {
        return ResponseEntity.ok(complianceHoldService.getAllHolds());
    }

    @PostMapping("/holds/{id}/approve")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<ComplianceHold> approveHold(@PathVariable UUID id) {
        return ResponseEntity.ok(complianceHoldService.approveHold(id));
    }

    @PostMapping("/holds/{id}/reject")
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<ComplianceHold> rejectHold(@PathVariable UUID id) {
        return ResponseEntity.ok(complianceHoldService.rejectHold(id));
    }
}

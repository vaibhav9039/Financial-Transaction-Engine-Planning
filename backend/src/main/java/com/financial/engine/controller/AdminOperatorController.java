package com.financial.engine.controller;

import com.financial.engine.dto.OperatorDto;
import com.financial.engine.dto.OperatorRequestDto;
import com.financial.engine.service.OperatorManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/operators")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
public class AdminOperatorController {

    private final OperatorManagementService operatorManagementService;

    @GetMapping
    public ResponseEntity<List<OperatorDto>> getAllOperators() {
        return ResponseEntity.ok(operatorManagementService.getAllOperators());
    }

    @PostMapping
    public ResponseEntity<OperatorDto> createOperator(@RequestBody OperatorRequestDto req) {
        OperatorDto created = operatorManagementService.createOperator(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OperatorDto> updateOperator(@PathVariable UUID id, @RequestBody OperatorRequestDto req) {
        OperatorDto updated = operatorManagementService.updateOperator(id, req);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOperator(@PathVariable UUID id) {
        operatorManagementService.deleteOperator(id);
        return ResponseEntity.noContent().build();
    }
}

package com.financial.engine.controller;

import com.financial.engine.dto.TransferRequestDto;
import com.financial.engine.dto.TransferResponseDto;
import com.financial.engine.saga.TransferSagaOrchestrator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TransferController {

    private final TransferSagaOrchestrator sagaOrchestrator;

    @PostMapping
    public ResponseEntity<TransferResponseDto> executeTransfer(@RequestBody TransferRequestDto request) {
        if (request.getIdempotencyKey() == null || request.getIdempotencyKey().isBlank()) {
            request.setIdempotencyKey("IDEM-" + UUID.randomUUID().toString().substring(0, 8));
        }
        TransferResponseDto response = sagaOrchestrator.initiateTransferSaga(request);
        return ResponseEntity.ok(response);
    }
}

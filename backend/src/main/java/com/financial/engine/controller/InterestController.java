package com.financial.engine.controller;

import com.financial.engine.domain.InterestAccrual;
import com.financial.engine.service.InterestEngineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/interest")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InterestController {

    private final InterestEngineService interestEngineService;

    @PostMapping("/process-daily")
    public ResponseEntity<List<InterestAccrual>> processDailyInterest() {
        return ResponseEntity.ok(interestEngineService.processDailyInterestAccrual());
    }

    @GetMapping("/history")
    public ResponseEntity<List<InterestAccrual>> getInterestHistory() {
        return ResponseEntity.ok(interestEngineService.getInterestHistory());
    }
}

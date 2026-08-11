package com.financial.engine.controller;

import com.financial.engine.domain.ExchangeRate;
import com.financial.engine.service.ExchangeRateManagementService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/fx-rates")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FxRateController {

    private final ExchangeRateManagementService exchangeRateManagementService;

    @GetMapping
    public ResponseEntity<List<ExchangeRate>> getAllRates() {
        return ResponseEntity.ok(exchangeRateManagementService.getAllRates());
    }

    @PutMapping
    @PreAuthorize("hasAuthority('ROLE_SUPERADMIN')")
    public ResponseEntity<ExchangeRate> updateRate(@RequestBody UpdateFxRateRequest req) {
        ExchangeRate updated = exchangeRateManagementService.updateRateAndSpread(
                req.getFromCurrency(),
                req.getToCurrency(),
                req.getRate(),
                req.getSpreadPercentage()
        );
        return ResponseEntity.ok(updated);
    }

    @Data
    public static class UpdateFxRateRequest {
        private String fromCurrency;
        private String toCurrency;
        private BigDecimal rate;
        private BigDecimal spreadPercentage;
    }
}

package com.financial.engine.controller;

import com.financial.engine.domain.AccountType;
import com.financial.engine.dto.AccountDto;
import com.financial.engine.service.AccountService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    public ResponseEntity<List<AccountDto>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountDto> getAccountById(@PathVariable UUID id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @PostMapping
    public ResponseEntity<AccountDto> createAccount(@RequestBody CreateAccountRequest req) {
        AccountDto created = accountService.createAccount(
                req.getHolderName(),
                req.getType() != null ? req.getType() : AccountType.ASSET,
                req.getCurrency() != null ? req.getCurrency() : "USD",
                req.getRegion(),
                req.getInitialBalance() != null ? req.getInitialBalance() : BigDecimal.ZERO
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Data
    public static class CreateAccountRequest {
        private String holderName;
        private AccountType type;
        private String currency;
        private String region;
        private BigDecimal initialBalance;
    }
}

package com.financial.engine.service;

import com.financial.engine.domain.Account;
import com.financial.engine.domain.AccountType;
import com.financial.engine.dto.AccountDto;
import com.financial.engine.exception.AccountNotFoundException;
import com.financial.engine.exception.InsufficientFundsException;
import com.financial.engine.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional(readOnly = true)
    public List<AccountDto> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AccountDto getAccountById(UUID id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with ID: " + id));
        return mapToDto(account);
    }

    @Transactional
    public AccountDto createAccount(String holderName, AccountType type, String currency, String region, BigDecimal initialBalance) {
        String accountNumber = "ACC-" + currency + "-" + (1000 + (int)(Math.random() * 9000));
        String assignedRegion = (region != null && !region.isBlank()) ? region.toUpperCase() :
                ("USD".equalsIgnoreCase(currency) ? "US-EAST" : "EUR".equalsIgnoreCase(currency) || "GBP".equalsIgnoreCase(currency) ? "EU-WEST" : "APAC-INDIA");

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .holderName(holderName)
                .type(type)
                .currency(currency.toUpperCase())
                .region(assignedRegion)
                .balance(initialBalance != null ? initialBalance : BigDecimal.ZERO)
                .reservedBalance(BigDecimal.ZERO)
                .status("ACTIVE")
                .version(0L)
                .build();

        Account saved = accountRepository.save(account);
        log.info("Created account {} for {} [Region: {}, Balance: {} {}]", saved.getAccountNumber(), holderName, saved.getRegion(), saved.getBalance(), saved.getCurrency());
        return mapToDto(saved);
    }

    @Transactional
    public Account reserveFunds(UUID accountId, BigDecimal amount) {
        Account account = accountRepository.findByIdWithLock(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with ID: " + accountId));

        if (account.getAvailableBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(String.format("Insufficient funds in account %s. Available: %s %s, Requested: %s %s",
                    account.getAccountNumber(), account.getAvailableBalance(), account.getCurrency(), amount, account.getCurrency()));
        }

        account.setReservedBalance(account.getReservedBalance().add(amount));
        log.info("Reserved {} {} on account {}. New reserved total: {}",
                amount, account.getCurrency(), account.getAccountNumber(), account.getReservedBalance());

        return accountRepository.save(account);
    }

    @Transactional
    public Account releaseReservedFunds(UUID accountId, BigDecimal amount) {
        Account account = accountRepository.findByIdWithLock(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with ID: " + accountId));

        BigDecimal newReserved = account.getReservedBalance().subtract(amount);
        if (newReserved.compareTo(BigDecimal.ZERO) < 0) {
            newReserved = BigDecimal.ZERO;
        }
        account.setReservedBalance(newReserved);
        log.info("Released reserved {} {} on account {}. New reserved total: {}",
                amount, account.getCurrency(), account.getAccountNumber(), newReserved);

        return accountRepository.save(account);
    }

    public AccountDto mapToDto(Account account) {
        return AccountDto.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .holderName(account.getHolderName())
                .type(account.getType())
                .currency(account.getCurrency())
                .region(account.getRegion())
                .balance(account.getBalance())
                .reservedBalance(account.getReservedBalance())
                .availableBalance(account.getAvailableBalance())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .build();
    }
}

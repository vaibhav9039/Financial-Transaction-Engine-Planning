package com.financial.engine.service;

import com.financial.engine.domain.*;
import com.financial.engine.dto.JournalEntryDto;
import com.financial.engine.dto.TrialBalanceDto;
import com.financial.engine.exception.AccountNotFoundException;
import com.financial.engine.exception.DoubleEntryImbalanceException;
import com.financial.engine.exception.IdempotencyException;
import com.financial.engine.repository.AccountRepository;
import com.financial.engine.repository.JournalEntryRepository;
import com.financial.engine.repository.PostingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LedgerService {

    private final AccountRepository accountRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final PostingRepository postingRepository;
    private final CurrencyService currencyService;

    @Transactional
    public JournalEntry executeDoubleEntryPosting(
            String transactionId,
            String idempotencyKey,
            String description,
            UUID sourceAccountId,
            BigDecimal sourceAmount,
            String sourceCurrency,
            UUID targetAccountId,
            BigDecimal targetAmount,
            String targetCurrency,
            BigDecimal feeAmount
    ) {
        if (feeAmount == null) {
            feeAmount = BigDecimal.ZERO;
        }

        // 1. Idempotency Check
        Optional<JournalEntry> existing = journalEntryRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            log.info("Duplicate transaction attempt with idempotencyKey: {}", idempotencyKey);
            return existing.get();
        }

        // 2. Fetch Accounts with Pessimistic Locking
        Account sourceAccount = accountRepository.findByIdWithLock(sourceAccountId)
                .orElseThrow(() -> new AccountNotFoundException("Source account not found: " + sourceAccountId));
        Account targetAccount = accountRepository.findByIdWithLock(targetAccountId)
                .orElseThrow(() -> new AccountNotFoundException("Target account not found: " + targetAccountId));

        BigDecimal totalSourceDebit = sourceAmount.add(feeAmount);

        // 3. Double-Entry Equalization Check
        BigDecimal sourceUsdEquivalent = currencyService.convertAmount(totalSourceDebit, sourceCurrency, "USD");
        BigDecimal targetUsdEquivalent = currencyService.convertAmount(targetAmount, targetCurrency, "USD");
        BigDecimal feeUsdEquivalent = (feeAmount.compareTo(BigDecimal.ZERO) == 0) 
                ? BigDecimal.ZERO 
                : currencyService.convertAmount(feeAmount, sourceCurrency, "USD");
        BigDecimal totalCreditUsd = targetUsdEquivalent.add(feeUsdEquivalent);

        BigDecimal difference = sourceUsdEquivalent.subtract(totalCreditUsd).abs();
        if (difference.compareTo(new BigDecimal("0.05")) > 0) { // Allow minor FX rounding tolerance up to $0.05
            throw new DoubleEntryImbalanceException(String.format(
                    "Double-Entry Imbalance Error! Total Debit (%s %s ~ %s USD) != Total Credit (%s USD)",
                    totalSourceDebit, sourceCurrency, sourceUsdEquivalent, totalCreditUsd
            ));
        }

        // 4. Create Journal Entry
        JournalEntry journalEntry = JournalEntry.builder()
                .transactionId(transactionId)
                .idempotencyKey(idempotencyKey)
                .description(description)
                .status(JournalEntryStatus.POSTED)
                .build();

        // 5. Create Postings
        // Debit Source Account (Total = Principal + Fee)
        Posting debitPosting = Posting.builder()
                .journalEntry(journalEntry)
                .account(sourceAccount)
                .postingType(PostingType.DEBIT)
                .amount(totalSourceDebit)
                .currency(sourceCurrency)
                .build();
        journalEntry.addPosting(debitPosting);

        // Credit Target Account (Principal)
        Posting creditPosting = Posting.builder()
                .journalEntry(journalEntry)
                .account(targetAccount)
                .postingType(PostingType.CREDIT)
                .amount(targetAmount)
                .currency(targetCurrency)
                .build();
        journalEntry.addPosting(creditPosting);

        // Credit Revenue Account if fee applies
        if (feeAmount.compareTo(BigDecimal.ZERO) > 0) {
            Optional<Account> revAccountOpt = accountRepository.findByAccountNumber("ACC-REV-9001");
            if (revAccountOpt.isPresent()) {
                Account revAccount = revAccountOpt.get();
                Posting feePosting = Posting.builder()
                        .journalEntry(journalEntry)
                        .account(revAccount)
                        .postingType(PostingType.CREDIT)
                        .amount(feeAmount)
                        .currency(sourceCurrency)
                        .build();
                journalEntry.addPosting(feePosting);

                revAccount.setBalance(revAccount.getBalance().add(feeAmount));
                accountRepository.save(revAccount);
            }
        }

        // 6. Update Account Balances in Database
        sourceAccount.setBalance(sourceAccount.getBalance().subtract(totalSourceDebit));
        BigDecimal newReserved = sourceAccount.getReservedBalance().subtract(totalSourceDebit);
        sourceAccount.setReservedBalance(newReserved.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newReserved);
        accountRepository.save(sourceAccount);

        targetAccount.setBalance(targetAccount.getBalance().add(targetAmount));
        accountRepository.save(targetAccount);

        // 7. Save Journal Entry
        JournalEntry saved = journalEntryRepository.save(journalEntry);
        log.info("Successfully posted Double-Entry Journal Entry {} with {} postings (Total DEBIT: {} {}, Target CREDIT: {} {})",
                saved.getTransactionId(), saved.getPostings().size(), totalSourceDebit, sourceCurrency, targetAmount, targetCurrency);

        return saved;
    }

    @Transactional
    public JournalEntry executeReversingPosting(JournalEntry originalJournalEntry, String reason) {
        String reversalTxId = "REV-" + UUID.randomUUID().toString().substring(0, 8);
        String reversalIdempotency = "REV-IDEM-" + originalJournalEntry.getIdempotencyKey();

        JournalEntry reversalEntry = JournalEntry.builder()
                .transactionId(reversalTxId)
                .idempotencyKey(reversalIdempotency)
                .description("REVERSAL: " + originalJournalEntry.getDescription() + " - " + reason)
                .status(JournalEntryStatus.POSTED)
                .build();

        for (Posting p : originalJournalEntry.getPostings()) {
            PostingType oppositeType = (p.getPostingType() == PostingType.DEBIT) ? PostingType.CREDIT : PostingType.DEBIT;
            Account account = accountRepository.findByIdWithLock(p.getAccount().getId())
                    .orElseThrow(() -> new AccountNotFoundException("Account not found for reversal"));

            Posting reversalPosting = Posting.builder()
                    .journalEntry(reversalEntry)
                    .account(account)
                    .postingType(oppositeType)
                    .amount(p.getAmount())
                    .currency(p.getCurrency())
                    .build();

            reversalEntry.addPosting(reversalPosting);

            // Revert balance
            if (oppositeType == PostingType.CREDIT) {
                account.setBalance(account.getBalance().add(p.getAmount()));
            } else {
                account.setBalance(account.getBalance().subtract(p.getAmount()));
            }
            accountRepository.save(account);
        }

        originalJournalEntry.setStatus(JournalEntryStatus.REVERTED);
        journalEntryRepository.save(originalJournalEntry);

        JournalEntry savedReversal = journalEntryRepository.save(reversalEntry);
        log.info("Posted compensating reversal journal entry {} for original transaction {}", reversalTxId, originalJournalEntry.getTransactionId());
        return savedReversal;
    }

    @Transactional(readOnly = true)
    public List<JournalEntryDto> getAllJournalEntries() {
        return journalEntryRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TrialBalanceDto calculateTrialBalance() {
        List<Posting> allPostings = postingRepository.findAll();
        
        BigDecimal totalDebitsUsd = BigDecimal.ZERO;
        BigDecimal totalCreditsUsd = BigDecimal.ZERO;

        Map<String, BigDecimal> debitsByCurrency = new HashMap<>();
        Map<String, BigDecimal> creditsByCurrency = new HashMap<>();

        for (Posting p : allPostings) {
            BigDecimal usdEquivalent = currencyService.convertAmount(p.getAmount(), p.getCurrency(), "USD");
            if (p.getPostingType() == PostingType.DEBIT) {
                totalDebitsUsd = totalDebitsUsd.add(usdEquivalent);
                debitsByCurrency.merge(p.getCurrency(), p.getAmount(), BigDecimal::add);
            } else {
                totalCreditsUsd = totalCreditsUsd.add(usdEquivalent);
                creditsByCurrency.merge(p.getCurrency(), p.getAmount(), BigDecimal::add);
            }
        }

        totalDebitsUsd = totalDebitsUsd.setScale(4, RoundingMode.HALF_EVEN);
        totalCreditsUsd = totalCreditsUsd.setScale(4, RoundingMode.HALF_EVEN);
        BigDecimal difference = totalDebitsUsd.subtract(totalCreditsUsd).abs();
        boolean isBalanced = difference.compareTo(new BigDecimal("0.05")) <= 0;

        return TrialBalanceDto.builder()
                .totalDebits(totalDebitsUsd)
                .totalCredits(totalCreditsUsd)
                .isBalanced(isBalanced)
                .difference(difference)
                .debitsByCurrency(debitsByCurrency)
                .creditsByCurrency(creditsByCurrency)
                .statusMessage(isBalanced ? "ZERO MONEY LOSS ASSERTION PASSED: Total Debits == Total Credits" : "LEDGER UNBALANCED ALERT!")
                .build();
    }

    public JournalEntryDto mapToDto(JournalEntry je) {
        List<JournalEntryDto.PostingDto> postingDtos = je.getPostings().stream()
                .map(p -> JournalEntryDto.PostingDto.builder()
                        .id(p.getId())
                        .accountId(p.getAccount().getId())
                        .accountNumber(p.getAccount().getAccountNumber())
                        .holderName(p.getAccount().getHolderName())
                        .postingType(p.getPostingType())
                        .amount(p.getAmount())
                        .currency(p.getCurrency())
                        .build())
                .collect(Collectors.toList());

        return JournalEntryDto.builder()
                .id(je.getId())
                .transactionId(je.getTransactionId())
                .idempotencyKey(je.getIdempotencyKey())
                .description(je.getDescription())
                .status(je.getStatus())
                .createdAt(je.getCreatedAt())
                .postings(postingDtos)
                .build();
    }
}

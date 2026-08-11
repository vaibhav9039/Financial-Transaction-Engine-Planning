package com.financial.engine.service;

import com.financial.engine.domain.*;
import com.financial.engine.repository.AccountRepository;
import com.financial.engine.repository.InterestAccrualRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InterestEngineService {

    private final AccountRepository accountRepository;
    private final InterestAccrualRepository interestAccrualRepository;
    private final LedgerService ledgerService;

    private static final BigDecimal DEFAULT_APY = new BigDecimal("0.0450"); // 4.5% APY
    private static final BigDecimal DAYS_IN_YEAR = new BigDecimal("365");

    @Transactional
    public List<InterestAccrual> processDailyInterestAccrual() {
        List<Account> accounts = accountRepository.findAll();
        List<InterestAccrual> accruals = new ArrayList<>();

        Account expensePool = accountRepository.findByAccountNumber("ACC-EXP-8001")
                .orElseGet(() -> accountRepository.save(Account.builder()
                        .accountNumber("ACC-EXP-8001")
                        .holderName("Bank Interest Expense Pool")
                        .type(AccountType.EXPENSE)
                        .currency("USD")
                        .region("GLOBAL")
                        .balance(new BigDecimal("1000000.0000"))
                        .reservedBalance(BigDecimal.ZERO)
                        .status("ACTIVE")
                        .version(0L)
                        .build()));

        for (Account acc : accounts) {
            if (acc.getType() == AccountType.ASSET && acc.getAvailableBalance().compareTo(BigDecimal.ZERO) > 0) {
                // Daily Interest = Balance * (APY / 365)
                BigDecimal dailyInterest = acc.getAvailableBalance()
                        .multiply(DEFAULT_APY)
                        .divide(DAYS_IN_YEAR, 4, RoundingMode.HALF_EVEN);

                if (dailyInterest.compareTo(new BigDecimal("0.0001")) >= 0) {
                    String idempotencyKey = "INT-PAYOUT-" + acc.getAccountNumber() + "-" + System.currentTimeMillis();

                    ledgerService.executeDoubleEntryPosting(
                            "INT-" + UUID.randomUUID().toString().substring(0, 8),
                            idempotencyKey,
                            "Daily Interest Yield Payout (4.5% APY)",
                            expensePool.getId(),
                            dailyInterest,
                            expensePool.getCurrency(),
                            acc.getId(),
                            dailyInterest,
                            acc.getCurrency(),
                            BigDecimal.ZERO
                    );

                    InterestAccrual accrual = InterestAccrual.builder()
                            .accountId(acc.getId())
                            .accountNumber(acc.getAccountNumber())
                            .balanceAmount(acc.getAvailableBalance())
                            .interestEarned(dailyInterest)
                            .apyRate(DEFAULT_APY)
                            .build();

                    accruals.add(interestAccrualRepository.save(accrual));
                    log.info("Processed Daily Interest Yield of {} {} for account {}", dailyInterest, acc.getCurrency(), acc.getAccountNumber());
                }
            }
        }
        return accruals;
    }

    @Transactional(readOnly = true)
    public List<InterestAccrual> getInterestHistory() {
        return interestAccrualRepository.findAllByOrderByPostedAtDesc();
    }
}

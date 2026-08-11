package com.financial.engine;

import com.financial.engine.domain.Account;
import com.financial.engine.domain.AccountType;
import com.financial.engine.domain.JournalEntry;
import com.financial.engine.domain.PostingType;
import com.financial.engine.dto.TrialBalanceDto;
import com.financial.engine.exception.DoubleEntryImbalanceException;
import com.financial.engine.repository.AccountRepository;
import com.financial.engine.repository.JournalEntryRepository;
import com.financial.engine.repository.PostingRepository;
import com.financial.engine.service.CurrencyService;
import com.financial.engine.service.LedgerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LedgerEngineTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private JournalEntryRepository journalEntryRepository;

    @Mock
    private PostingRepository postingRepository;

    @Mock
    private CurrencyService currencyService;

    @InjectMocks
    private LedgerService ledgerService;

    private Account sourceAccount;
    private Account targetAccount;

    @BeforeEach
    void setUp() {
        sourceAccount = Account.builder()
                .id(UUID.randomUUID())
                .accountNumber("ACC-USD-1001")
                .holderName("Alice Johnson")
                .type(AccountType.ASSET)
                .currency("USD")
                .balance(new BigDecimal("1000.0000"))
                .reservedBalance(new BigDecimal("100.0000"))
                .status("ACTIVE")
                .build();

        targetAccount = Account.builder()
                .id(UUID.randomUUID())
                .accountNumber("ACC-EUR-2002")
                .holderName("Bob Smith")
                .type(AccountType.ASSET)
                .currency("EUR")
                .balance(new BigDecimal("500.0000"))
                .reservedBalance(BigDecimal.ZERO)
                .status("ACTIVE")
                .build();
    }

    @Test
    @DisplayName("Double-Entry Posting must balance: Debits equal Credits")
    void testDoubleEntryPostingSuccess() {
        when(journalEntryRepository.findByIdempotencyKey(any())).thenReturn(Optional.empty());
        when(accountRepository.findByIdWithLock(sourceAccount.getId())).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByIdWithLock(targetAccount.getId())).thenReturn(Optional.of(targetAccount));
        
        when(currencyService.convertAmount(new BigDecimal("100.0000"), "USD", "USD")).thenReturn(new BigDecimal("100.0000"));
        when(currencyService.convertAmount(new BigDecimal("92.0000"), "EUR", "USD")).thenReturn(new BigDecimal("100.0000"));

        when(journalEntryRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        JournalEntry result = ledgerService.executeDoubleEntryPosting(
                "TX-1001",
                "IDEM-1001",
                "Test Transfer",
                sourceAccount.getId(),
                new BigDecimal("100.0000"),
                "USD",
                targetAccount.getId(),
                new BigDecimal("92.0000"),
                "EUR",
                BigDecimal.ZERO
        );

        assertNotNull(result);
        assertEquals("TX-1001", result.getTransactionId());
        assertEquals(2, result.getPostings().size());

        // Verify balance updates
        assertEquals(new BigDecimal("900.0000"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("592.0000"), targetAccount.getBalance());
    }

    @Test
    @DisplayName("Double-Entry Imbalance throws Exception to ensure zero money loss")
    void testDoubleEntryImbalanceThrowsException() {
        when(journalEntryRepository.findByIdempotencyKey(any())).thenReturn(Optional.empty());
        when(accountRepository.findByIdWithLock(sourceAccount.getId())).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByIdWithLock(targetAccount.getId())).thenReturn(Optional.of(targetAccount));

        // Intentionally mismatched amounts
        when(currencyService.convertAmount(new BigDecimal("100.0000"), "USD", "USD")).thenReturn(new BigDecimal("100.0000"));
        when(currencyService.convertAmount(new BigDecimal("10.0000"), "EUR", "USD")).thenReturn(new BigDecimal("10.8600"));

        assertThrows(DoubleEntryImbalanceException.class, () -> {
            ledgerService.executeDoubleEntryPosting(
                    "TX-1002",
                    "IDEM-1002",
                    "Imbalanced Transfer",
                    sourceAccount.getId(),
                    new BigDecimal("100.0000"),
                    "USD",
                    targetAccount.getId(),
                    new BigDecimal("10.0000"),
                    "EUR",
                    BigDecimal.ZERO
            );
        });
    }
}

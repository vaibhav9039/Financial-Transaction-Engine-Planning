package com.financial.engine.controller;

import com.financial.engine.domain.Posting;
import com.financial.engine.domain.SagaInstance;
import com.financial.engine.dto.AccountDto;
import com.financial.engine.dto.TrialBalanceDto;
import com.financial.engine.repository.PostingRepository;
import com.financial.engine.repository.SagaInstanceRepository;
import com.financial.engine.service.AccountService;
import com.financial.engine.service.CsvReportService;
import com.financial.engine.service.LedgerService;
import com.financial.engine.service.PdfReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReportController {

    private final LedgerService ledgerService;
    private final AccountService accountService;
    private final PostingRepository postingRepository;
    private final SagaInstanceRepository sagaInstanceRepository;
    private final PdfReportService pdfReportService;
    private final CsvReportService csvReportService;

    @GetMapping("/trial-balance/pdf")
    public ResponseEntity<byte[]> downloadTrialBalancePdf() {
        TrialBalanceDto trialBalance = ledgerService.calculateTrialBalance();
        byte[] pdfBytes = pdfReportService.generateTrialBalancePdf(trialBalance);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=trial_balance_report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/trial-balance/csv")
    public ResponseEntity<String> downloadTrialBalanceCsv() {
        TrialBalanceDto trialBalance = ledgerService.calculateTrialBalance();
        String csvContent = csvReportService.generateTrialBalanceCsv(trialBalance);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=trial_balance_report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvContent);
    }

    @GetMapping("/account-statement/{accountId}/pdf")
    public ResponseEntity<byte[]> downloadAccountStatementPdf(@PathVariable UUID accountId) {
        AccountDto account = accountService.getAccountById(accountId);
        List<Posting> postings = postingRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
        byte[] pdfBytes = pdfReportService.generateAccountStatementPdf(account, postings);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=account_statement_" + account.getAccountNumber() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/account-statement/{accountId}/csv")
    public ResponseEntity<String> downloadAccountStatementCsv(@PathVariable UUID accountId) {
        AccountDto account = accountService.getAccountById(accountId);
        List<Posting> postings = postingRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
        String csvContent = csvReportService.generateAccountStatementCsv(account, postings);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=account_statement_" + account.getAccountNumber() + ".csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvContent);
    }

    @GetMapping("/saga-audit/csv")
    public ResponseEntity<String> downloadSagaAuditCsv() {
        List<SagaInstance> sagaInstances = sagaInstanceRepository.findAll();
        String csvContent = csvReportService.generateSagaAuditCsv(sagaInstances);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=saga_audit_log.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvContent);
    }
}

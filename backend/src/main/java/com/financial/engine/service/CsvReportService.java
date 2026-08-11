package com.financial.engine.service;

import com.financial.engine.domain.Posting;
import com.financial.engine.domain.SagaInstance;
import com.financial.engine.dto.AccountDto;
import com.financial.engine.dto.TrialBalanceDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import java.io.StringWriter;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class CsvReportService {

    public String generateTrialBalanceCsv(TrialBalanceDto trialBalance) {
        StringWriter sw = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(sw, CSVFormat.DEFAULT.builder().setHeader("Metric", "Value", "Currency/Notes").build())) {
            printer.printRecord("Zero Money Loss Invariant Status", trialBalance.isBalanced() ? "BALANCED" : "IMBALANCE_ALERT", trialBalance.getStatusMessage());
            printer.printRecord("Total Debits", trialBalance.getTotalDebits(), "USD Equivalent");
            printer.printRecord("Total Credits", trialBalance.getTotalCredits(), "USD Equivalent");
            printer.printRecord("Difference Variance", trialBalance.getDifference(), "USD Equivalent");

            printer.println();
            printer.printRecord("Currency", "Debits Sum", "Credits Sum");
            if (trialBalance.getDebitsByCurrency() != null) {
                for (Map.Entry<String, java.math.BigDecimal> entry : trialBalance.getDebitsByCurrency().entrySet()) {
                    String curr = entry.getKey();
                    printer.printRecord(curr, entry.getValue(), trialBalance.getCreditsByCurrency().getOrDefault(curr, java.math.BigDecimal.ZERO));
                }
            }
        } catch (Exception e) {
            log.error("Error generating Trial Balance CSV: {}", e.getMessage());
        }
        return sw.toString();
    }

    public String generateAccountStatementCsv(AccountDto account, List<Posting> postings) {
        StringWriter sw = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(sw, CSVFormat.DEFAULT.builder().setHeader("Posting ID", "Account Number", "Type", "Amount", "Currency", "Timestamp").build())) {
            for (Posting p : postings) {
                printer.printRecord(p.getId(), account.getAccountNumber(), p.getPostingType().name(), p.getAmount(), p.getCurrency(), p.getCreatedAt());
            }
        } catch (Exception e) {
            log.error("Error generating Account Statement CSV: {}", e.getMessage());
        }
        return sw.toString();
    }

    public String generateSagaAuditCsv(List<SagaInstance> sagaInstances) {
        StringWriter sw = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(sw, CSVFormat.DEFAULT.builder().setHeader("Saga ID", "Transaction ID", "Idempotency Key", "Status", "Source Account", "Target Account", "Source Amount", "Target Amount", "Failure Reason", "Created At").build())) {
            for (SagaInstance s : sagaInstances) {
                printer.printRecord(
                        s.getSagaId(),
                        s.getTransactionId(),
                        s.getIdempotencyKey(),
                        s.getCurrentState().name(),
                        s.getSourceAccountId(),
                        s.getTargetAccountId(),
                        s.getSourceAmount() + " " + s.getSourceCurrency(),
                        s.getTargetAmount() + " " + s.getTargetCurrency(),
                        s.getFailureReason() != null ? s.getFailureReason() : "NONE",
                        s.getCreatedAt()
                );
            }
        } catch (Exception e) {
            log.error("Error generating Saga Audit CSV: {}", e.getMessage());
        }
        return sw.toString();
    }
}

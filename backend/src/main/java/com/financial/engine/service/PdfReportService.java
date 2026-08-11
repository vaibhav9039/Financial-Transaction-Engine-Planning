package com.financial.engine.service;

import com.financial.engine.dto.AccountDto;
import com.financial.engine.dto.TrialBalanceDto;
import com.financial.engine.domain.Posting;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.awt.Color;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class PdfReportService {

    public byte[] generateTrialBalancePdf(TrialBalanceDto trialBalance) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Header Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.DARK_GRAY);
            Paragraph title = new Paragraph("FINANCIAL TRIAL BALANCE AUDIT REPORT", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            // Subtitle & Timestamp
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
            Paragraph sub = new Paragraph("Generated on: " + OffsetDateTime.now().format(DateTimeFormatter.RFC_1123_DATE_TIME), subFont);
            sub.setAlignment(Element.ALIGN_CENTER);
            sub.setSpacingAfter(20);
            document.add(sub);

            // Invariant Status Banner
            Font bannerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, trialBalance.isBalanced() ? new Color(16, 185, 129) : Color.RED);
            Paragraph banner = new Paragraph("ZERO MONEY LOSS ASSERTION: " + trialBalance.getStatusMessage(), bannerFont);
            banner.setAlignment(Element.ALIGN_CENTER);
            banner.setSpacingAfter(15);
            document.add(banner);

            // Table of Totals
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            addTableCell(table, "Total Debits (USD Equivalent)", true, Color.LIGHT_GRAY);
            addTableCell(table, "$" + trialBalance.getTotalDebits(), false, Color.WHITE);

            addTableCell(table, "Total Credits (USD Equivalent)", true, Color.LIGHT_GRAY);
            addTableCell(table, "$" + trialBalance.getTotalCredits(), false, Color.WHITE);

            addTableCell(table, "Ledger Variance / Difference", true, Color.LIGHT_GRAY);
            addTableCell(table, "$" + trialBalance.getDifference(), false, Color.WHITE);

            document.add(table);

            // Currency Breakdown Section
            Paragraph currHeader = new Paragraph("Postings Breakdown by Currency", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14));
            currHeader.setSpacingBefore(15);
            currHeader.setSpacingAfter(10);
            document.add(currHeader);

            PdfPTable currTable = new PdfPTable(3);
            currTable.setWidthPercentage(100);
            addTableCell(currTable, "Currency", true, Color.DARK_GRAY);
            addTableCell(currTable, "Debits Sum", true, Color.DARK_GRAY);
            addTableCell(currTable, "Credits Sum", true, Color.DARK_GRAY);

            if (trialBalance.getDebitsByCurrency() != null) {
                for (Map.Entry<String, java.math.BigDecimal> entry : trialBalance.getDebitsByCurrency().entrySet()) {
                    String curr = entry.getKey();
                    addTableCell(currTable, curr, false, Color.WHITE);
                    addTableCell(currTable, entry.getValue().toString(), false, Color.WHITE);
                    addTableCell(currTable, trialBalance.getCreditsByCurrency().getOrDefault(curr, java.math.BigDecimal.ZERO).toString(), false, Color.WHITE);
                }
            }
            document.add(currTable);

            document.close();
        } catch (Exception e) {
            log.error("Error generating Trial Balance PDF: {}", e.getMessage(), e);
        }

        return out.toByteArray();
    }

    public byte[] generateAccountStatementPdf(AccountDto account, List<Posting> postings) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLACK);
            Paragraph title = new Paragraph("OFFICIAL ACCOUNT STATEMENT", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph accInfo = new Paragraph(String.format(
                    "Holder: %s | Account No: %s | Currency: %s | Type: %s",
                    account.getHolderName(), account.getAccountNumber(), account.getCurrency(), account.getType()
            ), FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY));
            accInfo.setAlignment(Element.ALIGN_CENTER);
            accInfo.setSpacingAfter(20);
            document.add(accInfo);

            // Summary Table
            PdfPTable summary = new PdfPTable(2);
            summary.setWidthPercentage(100);
            addTableCell(summary, "Current Balance", true, Color.LIGHT_GRAY);
            addTableCell(summary, account.getBalance() + " " + account.getCurrency(), false, Color.WHITE);
            addTableCell(summary, "Reserved Balance (Hold)", true, Color.LIGHT_GRAY);
            addTableCell(summary, account.getReservedBalance() + " " + account.getCurrency(), false, Color.WHITE);
            addTableCell(summary, "Available Balance", true, Color.LIGHT_GRAY);
            addTableCell(summary, account.getAvailableBalance() + " " + account.getCurrency(), false, Color.WHITE);
            document.add(summary);

            // Postings Table
            Paragraph postHeader = new Paragraph("Itemized Journal Postings", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14));
            postHeader.setSpacingBefore(20);
            postHeader.setSpacingAfter(10);
            document.add(postHeader);

            PdfPTable postTable = new PdfPTable(4);
            postTable.setWidthPercentage(100);
            addTableCell(postTable, "Posting ID", true, Color.DARK_GRAY);
            addTableCell(postTable, "Type", true, Color.DARK_GRAY);
            addTableCell(postTable, "Amount", true, Color.DARK_GRAY);
            addTableCell(postTable, "Date", true, Color.DARK_GRAY);

            for (Posting p : postings) {
                addTableCell(postTable, p.getId().toString().substring(0, 8), false, Color.WHITE);
                addTableCell(postTable, p.getPostingType().name(), false, Color.WHITE);
                addTableCell(postTable, p.getAmount() + " " + p.getCurrency(), false, Color.WHITE);
                addTableCell(postTable, p.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE), false, Color.WHITE);
            }
            document.add(postTable);

            document.close();
        } catch (Exception e) {
            log.error("Error generating Account Statement PDF: {}", e.getMessage(), e);
        }

        return out.toByteArray();
    }

    private void addTableCell(PdfPTable table, String text, boolean isHeader, Color bgColor) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA, isHeader ? 10 : 9, isHeader ? Font.BOLD : Font.NORMAL, isHeader ? Color.BLACK : Color.DARK_GRAY);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(6f);
        table.addCell(cell);
    }
}

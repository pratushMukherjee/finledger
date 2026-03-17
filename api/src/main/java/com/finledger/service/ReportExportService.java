package com.finledger.service;

import com.finledger.model.Account;
import com.finledger.model.ReconciliationReport;
import com.finledger.model.Transaction;
import com.finledger.repository.AccountRepository;
import com.finledger.repository.ReconciliationRepository;
import com.finledger.repository.TransactionRepository;
import com.opencsv.CSVWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportExportService {

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final ReconciliationRepository reconciliationRepository;

    public ReportExportService(AccountRepository accountRepository,
                                TransactionRepository transactionRepository,
                                ReconciliationRepository reconciliationRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.reconciliationRepository = reconciliationRepository;
    }

    public byte[] exportAccounts() {
        List<Account> accounts = accountRepository.findAll();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            baos.write(UTF8_BOM);

            try (CSVWriter writer = new CSVWriter(
                    new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {

                // Header
                writer.writeNext(new String[]{
                        "ID", "Account Number", "Account Type", "Holder Name",
                        "Balance", "Status", "Created At"
                });

                // Data
                for (Account a : accounts) {
                    writer.writeNext(new String[]{
                            a.getId().toString(),
                            a.getAccountNumber(),
                            a.getAccountType().name(),
                            a.getHolderName(),
                            String.format("%.2f", a.getBalance()),
                            a.getStatus().name(),
                            a.getCreatedAt() != null ? a.getCreatedAt().format(DT_FMT) : ""
                    });
                }
            }

            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to export accounts CSV", e);
        }
    }

    public byte[] exportTransactions() {
        List<Transaction> transactions = transactionRepository.findAll();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            baos.write(UTF8_BOM);

            try (CSVWriter writer = new CSVWriter(
                    new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {

                // Header
                writer.writeNext(new String[]{
                        "ID", "Account Number", "Type", "Amount", "Description",
                        "Category", "Reference Number", "Channel", "Status",
                        "Posted At", "Reconciled At"
                });

                // Data
                for (Transaction t : transactions) {
                    writer.writeNext(new String[]{
                            t.getId().toString(),
                            t.getAccount().getAccountNumber(),
                            t.getTransactionType().name(),
                            String.format("%.2f", t.getAmount()),
                            t.getDescription() != null ? t.getDescription() : "",
                            t.getCategory() != null ? t.getCategory() : "",
                            t.getReferenceNumber(),
                            t.getChannel().name(),
                            t.getStatus().name(),
                            t.getPostedAt() != null ? t.getPostedAt().format(DT_FMT) : "",
                            t.getReconciledAt() != null ? t.getReconciledAt().format(DT_FMT) : ""
                    });
                }
            }

            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to export transactions CSV", e);
        }
    }

    public byte[] exportReconciliation() {
        List<ReconciliationReport> reports = reconciliationRepository.findAll();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            baos.write(UTF8_BOM);

            try (CSVWriter writer = new CSVWriter(
                    new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {

                // Header
                writer.writeNext(new String[]{
                        "ID", "Period Start", "Period End", "Total Matched",
                        "Total Unmatched", "Discrepancy Amount", "Status", "Generated At"
                });

                // Data
                for (ReconciliationReport r : reports) {
                    writer.writeNext(new String[]{
                            r.getId().toString(),
                            r.getPeriodStart() != null ? r.getPeriodStart().format(DT_FMT) : "",
                            r.getPeriodEnd() != null ? r.getPeriodEnd().format(DT_FMT) : "",
                            r.getTotalMatched().toString(),
                            r.getTotalUnmatched().toString(),
                            String.format("%.2f", r.getDiscrepancyAmount()),
                            r.getStatus().name(),
                            r.getGeneratedAt() != null ? r.getGeneratedAt().format(DT_FMT) : ""
                    });
                }
            }

            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to export reconciliation CSV", e);
        }
    }
}

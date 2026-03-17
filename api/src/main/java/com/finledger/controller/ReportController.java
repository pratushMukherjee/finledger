package com.finledger.controller;

import com.finledger.service.ReportExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "CSV report exports")
public class ReportController {

    private final ReportExportService reportExportService;

    public ReportController(ReportExportService reportExportService) {
        this.reportExportService = reportExportService;
    }

    @GetMapping("/export/{type}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @Operation(summary = "Export data as CSV (accounts, transactions, reconciliation)")
    public ResponseEntity<byte[]> exportReport(@PathVariable String type) {
        byte[] csvData;
        String filename;

        switch (type.toLowerCase()) {
            case "accounts" -> {
                csvData = reportExportService.exportAccounts();
                filename = "finledger-accounts.csv";
            }
            case "transactions" -> {
                csvData = reportExportService.exportTransactions();
                filename = "finledger-transactions.csv";
            }
            case "reconciliation" -> {
                csvData = reportExportService.exportReconciliation();
                filename = "finledger-reconciliation.csv";
            }
            default -> throw new IllegalArgumentException(
                    "Unknown report type: " + type + ". Valid types: accounts, transactions, reconciliation");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvData);
    }
}

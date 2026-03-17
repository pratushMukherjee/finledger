package com.finledger.controller;

import com.finledger.model.ReconciliationReport;
import com.finledger.service.ReconciliationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reconciliation")
@Tag(name = "Reconciliation", description = "Balance reconciliation")
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    public ReconciliationController(ReconciliationService reconciliationService) {
        this.reconciliationService = reconciliationService;
    }

    @PostMapping("/run")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Run balance reconciliation for a period")
    public ResponseEntity<ReconciliationReport> runReconciliation(
            @RequestParam(required = false) LocalDateTime periodStart,
            @RequestParam(required = false) LocalDateTime periodEnd) {

        // Default to last 30 days if not specified
        if (periodEnd == null) {
            periodEnd = LocalDateTime.now();
        }
        if (periodStart == null) {
            periodStart = periodEnd.minusDays(30);
        }

        ReconciliationReport report = reconciliationService.runReconciliation(periodStart, periodEnd);
        return ResponseEntity.status(HttpStatus.CREATED).body(report);
    }

    @GetMapping("/reports")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @Operation(summary = "List all reconciliation reports")
    public ResponseEntity<List<ReconciliationReport>> getReports() {
        return ResponseEntity.ok(reconciliationService.getAllReports());
    }
}

package com.finledger.scheduler;

import com.finledger.model.ReconciliationReport;
import com.finledger.service.ReconciliationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ReconciliationScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReconciliationScheduler.class);

    private final ReconciliationService reconciliationService;

    public ReconciliationScheduler(ReconciliationService reconciliationService) {
        this.reconciliationService = reconciliationService;
    }

    /**
     * Run daily reconciliation at 2:00 AM.
     * Reconciles all POSTED transactions from the previous day.
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyReconciliation() {
        log.info("Starting scheduled daily reconciliation");

        LocalDateTime periodEnd = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime periodStart = periodEnd.minusDays(1);

        try {
            ReconciliationReport report = reconciliationService.runReconciliation(periodStart, periodEnd);
            log.info("Scheduled reconciliation complete — report ID: {}, matched: {}, unmatched: {}",
                    report.getId(), report.getTotalMatched(), report.getTotalUnmatched());
        } catch (Exception e) {
            log.error("Scheduled reconciliation failed", e);
        }
    }
}

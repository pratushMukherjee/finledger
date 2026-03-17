package com.finledger.service;

import com.finledger.model.Account;
import com.finledger.model.ReconciliationReport;
import com.finledger.model.Transaction;
import com.finledger.model.enums.ReconStatus;
import com.finledger.model.enums.TransactionStatus;
import com.finledger.model.enums.TransactionType;
import com.finledger.repository.AccountRepository;
import com.finledger.repository.ReconciliationRepository;
import com.finledger.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReconciliationService {

    private static final Logger log = LoggerFactory.getLogger(ReconciliationService.class);
    private static final BigDecimal DISCREPANCY_THRESHOLD = new BigDecimal("0.01");

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final ReconciliationRepository reconciliationRepository;
    private final AuditService auditService;

    public ReconciliationService(TransactionRepository transactionRepository,
                                  AccountRepository accountRepository,
                                  ReconciliationRepository reconciliationRepository,
                                  AuditService auditService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.reconciliationRepository = reconciliationRepository;
        this.auditService = auditService;
    }

    @Transactional
    public ReconciliationReport runReconciliation(LocalDateTime periodStart, LocalDateTime periodEnd) {
        log.info("Starting reconciliation for period {} to {}", periodStart, periodEnd);

        // Fetch all POSTED transactions in the period
        List<Transaction> postedTransactions = transactionRepository.findPendingInPeriod(
                TransactionStatus.POSTED, periodStart, periodEnd);

        log.info("Found {} POSTED transactions in period", postedTransactions.size());

        // Group transactions by account
        Map<Long, List<Transaction>> txnsByAccount = postedTransactions.stream()
                .collect(Collectors.groupingBy(txn -> txn.getAccount().getId()));

        int totalMatched = 0;
        int totalUnmatched = 0;
        BigDecimal totalDiscrepancy = BigDecimal.ZERO;

        for (Map.Entry<Long, List<Transaction>> entry : txnsByAccount.entrySet()) {
            Long accountId = entry.getKey();
            List<Transaction> accountTxns = entry.getValue();

            Account account = accountRepository.findById(accountId).orElse(null);
            if (account == null) {
                log.warn("Account {} not found during reconciliation", accountId);
                continue;
            }

            // Calculate expected balance change from transactions
            BigDecimal creditSum = accountTxns.stream()
                    .filter(t -> t.getTransactionType() == TransactionType.CREDIT)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal debitSum = accountTxns.stream()
                    .filter(t -> t.getTransactionType() == TransactionType.DEBIT)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal netChange = creditSum.subtract(debitSum);

            // For reconciliation, we check if the posted transactions are internally consistent
            // and mark them as reconciled. In a real system, we would compare against an
            // external source (bank statement, etc.)
            // Here we verify that each transaction amount is positive and properly typed
            boolean accountMatch = true;
            for (Transaction txn : accountTxns) {
                if (txn.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                    accountMatch = false;
                    totalUnmatched++;
                    log.warn("Transaction {} has invalid amount: {}", txn.getReferenceNumber(), txn.getAmount());
                } else {
                    // Mark as reconciled
                    txn.setStatus(TransactionStatus.RECONCILED);
                    txn.setReconciledAt(LocalDateTime.now());
                    transactionRepository.save(txn);
                    totalMatched++;
                }
            }

            if (!accountMatch) {
                totalDiscrepancy = totalDiscrepancy.add(netChange.abs());
            }

            log.info("Account {}: {} credits, {} debits, net change: {}, matched: {}",
                    account.getAccountNumber(), creditSum, debitSum, netChange, accountMatch);
        }

        // Generate report
        ReconciliationReport report = new ReconciliationReport();
        report.setPeriodStart(periodStart);
        report.setPeriodEnd(periodEnd);
        report.setTotalMatched(totalMatched);
        report.setTotalUnmatched(totalUnmatched);
        report.setDiscrepancyAmount(totalDiscrepancy);
        report.setStatus(totalUnmatched == 0 ? ReconStatus.APPROVED : ReconStatus.GENERATED);

        ReconciliationReport saved = reconciliationRepository.save(report);

        auditService.log("RECONCILIATION", "ReconciliationReport", saved.getId(),
                String.format("Period %s to %s: %d matched, %d unmatched, discrepancy: %.2f",
                        periodStart, periodEnd, totalMatched, totalUnmatched, totalDiscrepancy));

        log.info("Reconciliation complete: {} matched, {} unmatched, discrepancy: {}",
                totalMatched, totalUnmatched, totalDiscrepancy);

        return saved;
    }

    public List<ReconciliationReport> getAllReports() {
        return reconciliationRepository.findAllByOrderByGeneratedAtDesc();
    }
}

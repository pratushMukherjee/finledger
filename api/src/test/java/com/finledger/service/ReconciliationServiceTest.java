package com.finledger.service;

import com.finledger.model.Account;
import com.finledger.model.ReconciliationReport;
import com.finledger.model.Transaction;
import com.finledger.model.enums.*;
import com.finledger.repository.AccountRepository;
import com.finledger.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ReconciliationServiceTest {

    @Autowired
    private ReconciliationService reconciliationService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new Account(
                "FIN-99999-0001", AccountType.CHECKING, "Recon Test User",
                new BigDecimal("10000.00"), AccountStatus.ACTIVE
        );
        accountRepository.save(testAccount);
    }

    @Test
    void reconciliation_withMatchingTransactions_shouldReconcileAll() {
        LocalDateTime now = LocalDateTime.now();

        // Create POSTED transactions
        createTransaction(testAccount, TransactionType.CREDIT, new BigDecimal("5000.00"),
                "TXN-RECON-000001", TransactionStatus.POSTED, now.minusHours(5));
        createTransaction(testAccount, TransactionType.DEBIT, new BigDecimal("2000.00"),
                "TXN-RECON-000002", TransactionStatus.POSTED, now.minusHours(3));
        createTransaction(testAccount, TransactionType.CREDIT, new BigDecimal("1000.00"),
                "TXN-RECON-000003", TransactionStatus.POSTED, now.minusHours(1));

        ReconciliationReport report = reconciliationService.runReconciliation(
                now.minusDays(1), now.plusHours(1));

        assertNotNull(report);
        assertEquals(3, report.getTotalMatched());
        assertEquals(0, report.getTotalUnmatched());
        assertEquals(ReconStatus.APPROVED, report.getStatus());
    }

    @Test
    void reconciliation_withNoTransactions_shouldGenerateEmptyReport() {
        // Use a period with no transactions
        LocalDateTime futureStart = LocalDateTime.now().plusDays(10);
        LocalDateTime futureEnd = futureStart.plusDays(1);

        ReconciliationReport report = reconciliationService.runReconciliation(futureStart, futureEnd);

        assertNotNull(report);
        assertEquals(0, report.getTotalMatched());
        assertEquals(0, report.getTotalUnmatched());
    }

    private Transaction createTransaction(Account account, TransactionType type,
                                          BigDecimal amount, String refNumber,
                                          TransactionStatus status, LocalDateTime postedAt) {
        Transaction txn = new Transaction();
        txn.setAccount(account);
        txn.setTransactionType(type);
        txn.setAmount(amount);
        txn.setDescription("Reconciliation test");
        txn.setCategory("TEST");
        txn.setReferenceNumber(refNumber);
        txn.setChannel(Channel.ONLINE);
        txn.setStatus(status);
        txn.setPostedAt(postedAt);
        return transactionRepository.save(txn);
    }
}

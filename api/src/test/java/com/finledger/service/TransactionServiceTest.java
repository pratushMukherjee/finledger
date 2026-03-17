package com.finledger.service;

import com.finledger.dto.TransactionCreateDto;
import com.finledger.dto.TransactionResponseDto;
import com.finledger.exception.InsufficientFundsException;
import com.finledger.model.Account;
import com.finledger.model.enums.AccountStatus;
import com.finledger.model.enums.AccountType;
import com.finledger.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TransactionServiceTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private AccountRepository accountRepository;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new Account(
                "FIN-88888-0001", AccountType.CHECKING, "Test User",
                new BigDecimal("5000.00"), AccountStatus.ACTIVE
        );
        accountRepository.save(testAccount);
    }

    @Test
    void postTransaction_debit_shouldUpdateBalance() {
        TransactionCreateDto dto = new TransactionCreateDto(
                null, "DEBIT", new BigDecimal("1500.00"),
                "Test debit", "TESTING", "ONLINE"
        );

        TransactionResponseDto result = transactionService.postTransaction(testAccount.getId(), dto);

        assertNotNull(result);
        assertEquals("DEBIT", result.transactionType());
        assertEquals(new BigDecimal("1500.00").setScale(4), result.amount().setScale(4));
        assertEquals("POSTED", result.status());

        // Verify balance was updated
        Account updated = accountRepository.findById(testAccount.getId()).orElseThrow();
        assertEquals(0, new BigDecimal("3500.00").compareTo(updated.getBalance()));
    }

    @Test
    void postTransaction_credit_shouldUpdateBalance() {
        TransactionCreateDto dto = new TransactionCreateDto(
                null, "CREDIT", new BigDecimal("2000.00"),
                "Test credit", "INCOME", "ACH"
        );

        TransactionResponseDto result = transactionService.postTransaction(testAccount.getId(), dto);

        assertNotNull(result);
        assertEquals("CREDIT", result.transactionType());

        // Verify balance was updated
        Account updated = accountRepository.findById(testAccount.getId()).orElseThrow();
        assertEquals(0, new BigDecimal("7000.00").compareTo(updated.getBalance()));
    }

    @Test
    void postTransaction_shouldGenerateReferenceNumber() {
        TransactionCreateDto dto = new TransactionCreateDto(
                null, "CREDIT", new BigDecimal("100.00"),
                "Ref test", "TESTING", "MOBILE"
        );

        TransactionResponseDto result = transactionService.postTransaction(testAccount.getId(), dto);

        assertNotNull(result.referenceNumber());
        assertTrue(result.referenceNumber().startsWith("TXN-"));
    }

    @Test
    void postTransaction_insufficientFunds_shouldThrow() {
        TransactionCreateDto dto = new TransactionCreateDto(
                null, "DEBIT", new BigDecimal("99999.00"),
                "Too much", "TESTING", "ATM"
        );

        assertThrows(InsufficientFundsException.class,
                () -> transactionService.postTransaction(testAccount.getId(), dto));
    }

    @Test
    void postTransaction_toFrozenAccount_shouldThrow() {
        testAccount.setStatus(AccountStatus.FROZEN);
        accountRepository.save(testAccount);

        TransactionCreateDto dto = new TransactionCreateDto(
                null, "CREDIT", new BigDecimal("100.00"),
                "Frozen test", "TESTING", "ONLINE"
        );

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.postTransaction(testAccount.getId(), dto));
    }
}

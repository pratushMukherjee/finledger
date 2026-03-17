package com.finledger.service;

import com.finledger.dto.PagedResponseDto;
import com.finledger.dto.TransactionCreateDto;
import com.finledger.dto.TransactionResponseDto;
import com.finledger.exception.InsufficientFundsException;
import com.finledger.exception.ResourceNotFoundException;
import com.finledger.model.Account;
import com.finledger.model.Transaction;
import com.finledger.model.enums.*;
import com.finledger.repository.AccountRepository;
import com.finledger.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final AuditService auditService;

    private static final DateTimeFormatter REF_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    public TransactionService(TransactionRepository transactionRepository,
                              AccountRepository accountRepository,
                              AuditService auditService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.auditService = auditService;
    }

    @Transactional
    public TransactionResponseDto postTransaction(Long accountId, TransactionCreateDto dto) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", accountId));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Cannot post transaction to " + account.getStatus() + " account");
        }

        TransactionType txnType = TransactionType.valueOf(dto.transactionType().toUpperCase());
        Channel channel = Channel.valueOf(dto.channel().toUpperCase());

        // Verify funds for debit transactions (non-credit accounts)
        if (txnType == TransactionType.DEBIT && account.getAccountType() != AccountType.CREDIT) {
            if (account.getBalance().compareTo(dto.amount()) < 0) {
                throw new InsufficientFundsException(dto.amount(), account.getBalance());
            }
        }

        // Update balance
        if (txnType == TransactionType.CREDIT) {
            account.setBalance(account.getBalance().add(dto.amount()));
        } else {
            account.setBalance(account.getBalance().subtract(dto.amount()));
        }
        accountRepository.save(account);

        // Create transaction
        Transaction txn = new Transaction();
        txn.setAccount(account);
        txn.setTransactionType(txnType);
        txn.setAmount(dto.amount());
        txn.setDescription(dto.description());
        txn.setCategory(dto.category());
        txn.setReferenceNumber(generateReferenceNumber());
        txn.setChannel(channel);
        txn.setStatus(TransactionStatus.POSTED);

        Transaction saved = transactionRepository.save(txn);

        auditService.log("POST_TRANSACTION", "Transaction", saved.getId(),
                String.format("%s of %.2f on account %s via %s",
                        txnType, dto.amount(), account.getAccountNumber(), channel));

        return toResponseDto(saved);
    }

    public PagedResponseDto<TransactionResponseDto> getAccountTransactions(
            Long accountId, int page, int size) {
        // Verify account exists
        if (!accountRepository.existsById(accountId)) {
            throw new ResourceNotFoundException("Account", accountId);
        }

        Page<Transaction> txnPage = transactionRepository.findByAccountId(
                accountId, PageRequest.of(page, size, Sort.by("postedAt").descending()));

        return new PagedResponseDto<>(
                txnPage.getContent().stream().map(this::toResponseDto).toList(),
                txnPage.getNumber(),
                txnPage.getSize(),
                txnPage.getTotalElements(),
                txnPage.getTotalPages(),
                txnPage.isLast()
        );
    }

    public PagedResponseDto<TransactionResponseDto> getTransactionsWithFilters(
            String status, String channel, LocalDateTime startDate,
            LocalDateTime endDate, int page, int size) {

        TransactionStatus txnStatus = (status != null && !status.isBlank())
                ? TransactionStatus.valueOf(status.toUpperCase()) : null;
        Channel txnChannel = (channel != null && !channel.isBlank())
                ? Channel.valueOf(channel.toUpperCase()) : null;

        Page<Transaction> txnPage = transactionRepository.findWithFilters(
                txnStatus, txnChannel, startDate, endDate,
                PageRequest.of(page, size, Sort.by("postedAt").descending()));

        return new PagedResponseDto<>(
                txnPage.getContent().stream().map(this::toResponseDto).toList(),
                txnPage.getNumber(),
                txnPage.getSize(),
                txnPage.getTotalElements(),
                txnPage.getTotalPages(),
                txnPage.isLast()
        );
    }

    private String generateReferenceNumber() {
        String dateStr = LocalDate.now().format(REF_DATE_FMT);
        int random = ThreadLocalRandom.current().nextInt(100000, 999999);
        String ref = String.format("TXN-%s-%06d", dateStr, random);

        // Ensure uniqueness
        while (transactionRepository.findByReferenceNumber(ref).isPresent()) {
            random = ThreadLocalRandom.current().nextInt(100000, 999999);
            ref = String.format("TXN-%s-%06d", dateStr, random);
        }
        return ref;
    }

    public TransactionResponseDto toResponseDto(Transaction txn) {
        return new TransactionResponseDto(
                txn.getId(),
                txn.getAccount().getId(),
                txn.getAccount().getAccountNumber(),
                txn.getTransactionType().name(),
                txn.getAmount(),
                txn.getDescription(),
                txn.getCategory(),
                txn.getReferenceNumber(),
                txn.getChannel().name(),
                txn.getStatus().name(),
                txn.getPostedAt(),
                txn.getReconciledAt()
        );
    }
}

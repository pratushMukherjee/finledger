package com.finledger.service;

import com.finledger.dto.AccountCreateDto;
import com.finledger.dto.AccountResponseDto;
import com.finledger.dto.PagedResponseDto;
import com.finledger.exception.ResourceNotFoundException;
import com.finledger.model.Account;
import com.finledger.model.enums.AccountStatus;
import com.finledger.model.enums.AccountType;
import com.finledger.repository.AccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final AuditService auditService;

    public AccountService(AccountRepository accountRepository, AuditService auditService) {
        this.accountRepository = accountRepository;
        this.auditService = auditService;
    }

    @Transactional
    public AccountResponseDto createAccount(AccountCreateDto dto) {
        AccountType type = AccountType.valueOf(dto.accountType().toUpperCase());

        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(type);
        account.setHolderName(dto.holderName());
        account.setBalance(dto.initialBalance() != null ? dto.initialBalance() : BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);

        Account saved = accountRepository.save(account);

        auditService.log("CREATE", "Account", saved.getId(),
                "Created account " + saved.getAccountNumber() + " for " + saved.getHolderName());

        return toResponseDto(saved);
    }

    public PagedResponseDto<AccountResponseDto> getAllAccounts(int page, int size) {
        Page<Account> accountPage = accountRepository.findAll(
                PageRequest.of(page, size, Sort.by("createdAt").descending()));

        return new PagedResponseDto<>(
                accountPage.getContent().stream().map(this::toResponseDto).toList(),
                accountPage.getNumber(),
                accountPage.getSize(),
                accountPage.getTotalElements(),
                accountPage.getTotalPages(),
                accountPage.isLast()
        );
    }

    public AccountResponseDto getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
        return toResponseDto(account);
    }

    public Account getAccountEntity(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
    }

    public void verifyBalance(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new com.finledger.exception.InsufficientFundsException(amount, account.getBalance());
        }
    }

    private String generateAccountNumber() {
        int part1 = ThreadLocalRandom.current().nextInt(10000, 99999);
        int part2 = ThreadLocalRandom.current().nextInt(1000, 9999);
        String number = String.format("FIN-%05d-%04d", part1, part2);

        // Ensure uniqueness
        while (accountRepository.findByAccountNumber(number).isPresent()) {
            part1 = ThreadLocalRandom.current().nextInt(10000, 99999);
            part2 = ThreadLocalRandom.current().nextInt(1000, 9999);
            number = String.format("FIN-%05d-%04d", part1, part2);
        }
        return number;
    }

    public AccountResponseDto toResponseDto(Account account) {
        return new AccountResponseDto(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType().name(),
                account.getHolderName(),
                account.getBalance(),
                account.getStatus().name(),
                account.getCreatedAt()
        );
    }
}

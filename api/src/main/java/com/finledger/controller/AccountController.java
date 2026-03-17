package com.finledger.controller;

import com.finledger.dto.*;
import com.finledger.service.AccountService;
import com.finledger.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Accounts", description = "Account management")
public class AccountController {

    private final AccountService accountService;
    private final TransactionService transactionService;

    public AccountController(AccountService accountService, TransactionService transactionService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @GetMapping
    @Operation(summary = "List all accounts (paginated)")
    public ResponseEntity<PagedResponseDto<AccountResponseDto>> listAccounts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(accountService.getAllAccounts(page, size));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new account")
    public ResponseEntity<AccountResponseDto> createAccount(
            @Valid @RequestBody AccountCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get account by ID")
    public ResponseEntity<AccountResponseDto> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @GetMapping("/{id}/transactions")
    @Operation(summary = "Get transactions for an account")
    public ResponseEntity<PagedResponseDto<TransactionResponseDto>> getAccountTransactions(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(transactionService.getAccountTransactions(id, page, size));
    }

    @PostMapping("/{id}/transactions")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @Operation(summary = "Post a transaction to an account")
    public ResponseEntity<TransactionResponseDto> postTransaction(
            @PathVariable Long id,
            @Valid @RequestBody TransactionCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.postTransaction(id, dto));
    }
}

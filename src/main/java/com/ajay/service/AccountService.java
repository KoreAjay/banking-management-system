
package com.ajay.service;


import com.ajay.dto.AccountRequest;
import com.ajay.dto.AccountResponse;
import com.ajay.entity.Account;
import com.ajay.repository.AccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    // Create Account
    @Transactional
    public AccountResponse createAccount(AccountRequest request) {

        if (accountRepository.existsByAccountNumber(
                request.accountNumber())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Account number already exists"
            );
        }

        Account account = new Account();

        account.setName(request.name());
        account.setAccountNumber(request.accountNumber());
        account.setBalance(BigDecimal.ZERO);

        Account savedAccount = accountRepository.save(account);

        return mapToResponse(savedAccount);
    }

    // Get All Accounts
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {

        return accountRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Account By ID
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"
                ));

        return mapToResponse(account);
    }

    // Get Account By Account Number
    @Transactional(readOnly = true)
    public AccountResponse getAccountByNumber(String accountNumber) {

        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"
                ));

        return mapToResponse(account);
    }

    // Convert Entity to Response DTO
    private AccountResponse mapToResponse(Account account) {

        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getCreatedAt().atStartOfDay()
        );
    }
}

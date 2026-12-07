
package com.ajay.service;

import com.ajay.dto.TransactionRequest;
import com.ajay.dto.TransactionResponse;
import com.ajay.entity.Account;
import com.ajay.entity.BankTransaction;
import com.ajay.repository.AccountRepository;
import com.ajay.repository.TransactionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // CREDIT: Add money to an account
    @Transactional
    public TransactionResponse credit(TransactionRequest request) {

        validateRequest(request);
        validateAmount(request.amount());
        validateAccountNumber(request.toAccountNumber());

        Account receiver = getAccountForUpdate(
                request.toAccountNumber()
        );

        receiver.setBalance(
                receiver.getBalance().add(request.amount())
        );

        BankTransaction transaction = createTransaction(
                null,
                receiver,
                request.amount(),
                "CREDIT",
                request.description()
        );

        BankTransaction saved =
                transactionRepository.save(transaction);

        return mapToResponse(saved);
    }

    // DEBIT: Withdraw money from an account
    @Transactional
    public TransactionResponse debit(TransactionRequest request) {

        validateRequest(request);
        validateAmount(request.amount());
        validateAccountNumber(request.fromAccountNumber());

        Account sender = getAccountForUpdate(
                request.fromAccountNumber()
        );

        validateBalance(sender, request.amount());

        sender.setBalance(
                sender.getBalance().subtract(request.amount())
        );

        BankTransaction transaction = createTransaction(
                sender,
                null,
                request.amount(),
                "DEBIT",
                request.description()
        );

        BankTransaction saved =
                transactionRepository.save(transaction);

        return mapToResponse(saved);
    }

    // TRANSFER: Send money from one account to another
    @Transactional
    public TransactionResponse transfer(TransactionRequest request) {

        validateRequest(request);
        validateAmount(request.amount());

        validateAccountNumber(request.fromAccountNumber());
        validateAccountNumber(request.toAccountNumber());

        if (request.fromAccountNumber().equals(
                request.toAccountNumber())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sender and receiver accounts cannot be the same"
            );
        }

        // Lock accounts in a consistent order
        String firstAccountNumber =
                request.fromAccountNumber().compareTo(
                        request.toAccountNumber()
                ) < 0
                        ? request.fromAccountNumber()
                        : request.toAccountNumber();

        String secondAccountNumber =
                firstAccountNumber.equals(
                        request.fromAccountNumber()
                )
                        ? request.toAccountNumber()
                        : request.fromAccountNumber();

        Account firstAccount =
                getAccountForUpdate(firstAccountNumber);

        Account secondAccount =
                getAccountForUpdate(secondAccountNumber);

        Account sender =
                firstAccount.getAccountNumber().equals(
                        request.fromAccountNumber()
                )
                        ? firstAccount
                        : secondAccount;

        Account receiver =
                firstAccount.getAccountNumber().equals(
                        request.toAccountNumber()
                )
                        ? firstAccount
                        : secondAccount;

        // Check sender has sufficient balance
        validateBalance(sender, request.amount());

        // Deduct money from sender
        sender.setBalance(
                sender.getBalance().subtract(request.amount())
        );

        // Add money to receiver
        receiver.setBalance(
                receiver.getBalance().add(request.amount())
        );

        BankTransaction transaction = createTransaction(
                sender,
                receiver,
                request.amount(),
                "TRANSFER",
                request.description()
        );

        BankTransaction saved =
                transactionRepository.save(transaction);

        return mapToResponse(saved);
    }

    // GET TRANSACTION HISTORY
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionHistory(
            String accountNumber) {

        validateAccountNumber(accountNumber);

        if (!accountRepository.existsByAccountNumber(accountNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Account not found"
            );
        }

        return transactionRepository
                .findByFromAccount_AccountNumberOrToAccount_AccountNumberOrderByCreatedAtDesc(
                        accountNumber,
                        accountNumber
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Validate request object
    private void validateRequest(TransactionRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transaction request is required"
            );
        }
    }

    // Validate transaction amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Amount must be greater than zero"
            );
        }
    }

    // Validate account number
    private void validateAccountNumber(String accountNumber) {

        if (accountNumber == null || accountNumber.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Account number is required"
            );
        }
    }

    // Find account and lock its database row
    private Account getAccountForUpdate(String accountNumber) {

        return accountRepository
                .findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found: " + accountNumber
                ));
    }

    // Check sufficient balance
    private void validateBalance(Account account, BigDecimal amount) {

        if (account.getBalance() == null ||
                account.getBalance().compareTo(amount) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient account balance"
            );
        }
    }

    // Create transaction entity
    private BankTransaction createTransaction(
            Account fromAccount,
            Account toAccount,
            BigDecimal amount,
            String transactionType,
            String description) {

        BankTransaction transaction = new BankTransaction();

        transaction.setTransactionReference(
                UUID.randomUUID().toString()
        );

        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(amount);
        transaction.setTransactionType(transactionType);
        transaction.setStatus("SUCCESS");
        transaction.setDescription(description);

        return transaction;
    }

    // Convert entity into response DTO
    private TransactionResponse mapToResponse(
            BankTransaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionReference(),

                transaction.getFromAccount() != null
                        ? transaction.getFromAccount().getAccountNumber()
                        : null,

                transaction.getToAccount() != null
                        ? transaction.getToAccount().getAccountNumber()
                        : null,

                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getStatus(),
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }
}

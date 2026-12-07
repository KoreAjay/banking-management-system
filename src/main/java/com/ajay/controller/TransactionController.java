package com.ajay.controller;


import com.ajay.dto.TransactionRequest;
import com.ajay.dto.TransactionResponse;
import com.ajay.service.TransactionService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // CREDIT
    @PostMapping("/credit")
    public ResponseEntity<TransactionResponse> credit(
            @Valid @RequestBody TransactionRequest request) {

        return ResponseEntity.ok(
                transactionService.credit(request)
        );
    }

    // DEBIT
    @PostMapping("/debit")
    public ResponseEntity<TransactionResponse> debit(
            @Valid @RequestBody TransactionRequest request) {

        return ResponseEntity.ok(
                transactionService.debit(request)
        );
    }

    // TRANSFER
    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            @Valid @RequestBody TransactionRequest request) {

        return ResponseEntity.ok(
                transactionService.transfer(request)
        );
    }

    // TRANSACTION HISTORY
    @GetMapping("/history/{accountNumber}")
    public ResponseEntity<List<TransactionResponse>> getHistory(
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(
                transactionService.getTransactionHistory(accountNumber)
        );
    }
}



package com.ajay.repository;

import com.ajay.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository
        extends JpaRepository<BankTransaction, Long> {

    List<BankTransaction>
    findByFromAccount_AccountNumberOrToAccount_AccountNumberOrderByCreatedAtDesc(
            String fromAccountNumber,
            String toAccountNumber
    );
}

package com.offlineUPI.backend.service;

import com.offlineUPI.backend.exception.AccountNotFoundException;
import com.offlineUPI.backend.exception.InsufficientBalanceException;
import com.offlineUPI.backend.model.dto.TransferResult;  // ← MISSING IMPORT!
import com.offlineUPI.backend.model.entity.Account;
import com.offlineUPI.backend.model.entity.TransactionRecord;
import com.offlineUPI.backend.repository.AccountRepository;
import com.offlineUPI.backend.repository.TransactionRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRecordRepository transactionRecordRepository;

    @Transactional
    public TransferResult transfer(
            String fromAccountNumber,
            String toAccountNumber,
            BigDecimal amount,
            String description) {

        String referenceId = UUID.randomUUID().toString();

        log.info("Starting transfer {}: {} → {} Amount: ₹{}",
                referenceId, fromAccountNumber, toAccountNumber, amount);

        // STEP 1: Validate amount
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Transfer amount must be positive: " + amount
            );
        }

        // STEP 2: Can't transfer to yourself
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same account"
            );
        }

        // STEP 3: Find both accounts
        Account fromAccount = accountRepository
                .findByAccountNumber(fromAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException(fromAccountNumber));

        Account toAccount = accountRepository
                .findByAccountNumber(toAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException(toAccountNumber));

        // STEP 4: Check sufficient balance
        if (!fromAccount.hasSufficientBalance(amount)) {
            throw new InsufficientBalanceException(
                    fromAccountNumber,
                    amount,
                    fromAccount.getBalance()
            );
        }

        // STEP 5: Record balances before transfer
        BigDecimal fromBalanceBefore = fromAccount.getBalance();
        BigDecimal toBalanceBefore = toAccount.getBalance();

        // STEP 6: Perform the transfer
        fromAccount.debit(amount);
        toAccount.credit(amount);

        // STEP 7: Save both accounts
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        // STEP 8: Create transaction records (audit trail)
        TransactionRecord debitRecord = TransactionRecord.builder()
                .type(TransactionRecord.TransactionType.DEBIT)
                .accountNumber(fromAccountNumber)
                .amount(amount.negate())
                .balanceBefore(fromBalanceBefore)
                .balanceAfter(fromAccount.getBalance())
                .description("Transfer to " + toAccountNumber + ": " + description)
                .referenceId(referenceId)
                .transactionTime(LocalDateTime.now())
                .build();

        TransactionRecord creditRecord = TransactionRecord.builder()
                .type(TransactionRecord.TransactionType.CREDIT)
                .accountNumber(toAccountNumber)
                .amount(amount)
                .balanceBefore(toBalanceBefore)
                .balanceAfter(toAccount.getBalance())
                .description("Transfer from " + fromAccountNumber + ": " + description)
                .referenceId(referenceId)
                .transactionTime(LocalDateTime.now())
                .build();

        transactionRecordRepository.save(debitRecord);
        transactionRecordRepository.save(creditRecord);

        log.info("Transfer {} completed: ₹{} from {} to {}",
                referenceId, amount, fromAccountNumber, toAccountNumber);

        // STEP 9: Return result
        return TransferResult.builder()
                .referenceId(referenceId)
                .fromAccount(fromAccountNumber)
                .toAccount(toAccountNumber)
                .amount(amount)
                .fromBalanceAfter(fromAccount.getBalance())
                .toBalanceAfter(toAccount.getBalance())
                .timestamp(LocalDateTime.now())
                .success(true)
                .message("Transfer successful")
                .build();
    }
}
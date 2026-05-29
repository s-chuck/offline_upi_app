package com.offlineUPI.backend.service;

import com.offlineUPI.backend.exception.InsufficientBalanceException;
import com.offlineUPI.backend.exception.AccountNotFoundException;
import com.offlineUPI.backend.model.entity.Account;
import com.offlineUPI.backend.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * @Service: Tells Spring this is a service layer bean
 *
 * This class contains BUSINESS LOGIC
 * It orchestrates between repositories and enforces business rules
 */
@Service
@RequiredArgsConstructor  // For dependency injection
@Slf4j  // For logging
public class AccountService {

    // Spring injects this automatically
    private final AccountRepository accountRepository;

    /**
     * Create a new account
     *
     * Business rules:
     * - Account number must be unique (enforced by DB unique constraint)
     * - Initial balance can't be negative
     */
    public Account createAccount(
            String accountNumber,
            String accountHolderName,
            BigDecimal initialBalance) {

        // Validate business rule
        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Initial balance cannot be negative: " + initialBalance
            );
        }

        // Check if account already exists
        if (accountRepository.existsByAccountNumber(accountNumber)) {
            throw new IllegalArgumentException(
                    "Account already exists: " + accountNumber
            );
        }

        // Create and save
        Account account = Account.builder()
                .accountNumber(accountNumber)
                .accountHolderName(accountHolderName)
                .balance(initialBalance)
                .build();

        Account saved = accountRepository.save(account);
        log.info("Created account: {} with balance ₹{}",
                accountNumber, initialBalance);

        return saved;
    }

    /**
     * Find account by account number
     *
     * @throws AccountNotFoundException if not found
     */
    public Account findByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    /**
     * Get account balance
     */
    public BigDecimal getBalance(String accountNumber) {
        Account account = findByAccountNumber(accountNumber);
        return account.getBalance();
    }

    /**
     * Get all accounts
     */
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    /**
     * Deposit money into account
     */
    public void deposit(String accountNumber, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Deposit amount must be positive: " + amount
            );
        }

        Account account = findByAccountNumber(accountNumber);
        account.credit(amount);
        accountRepository.save(account);

        log.info("Deposited ₹{} to account {}", amount, accountNumber);
    }

    /**
     * Withdraw money from account
     */
    public void withdraw(String accountNumber, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Withdrawal amount must be positive: " + amount
            );
        }

        Account account = findByAccountNumber(accountNumber);

        // Check balance
        if (!account.hasSufficientBalance(amount)) {
            throw new InsufficientBalanceException(
                    accountNumber, amount, account.getBalance()
            );
        }

        account.debit(amount);
        accountRepository.save(account);

        log.info("Withdrew ₹{} from account {}", amount, accountNumber);
    }
}
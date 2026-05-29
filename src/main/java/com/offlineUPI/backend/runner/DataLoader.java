package com.offlineUPI.backend.runner;

import com.offlineUPI.backend.model.dto.TransferResult;
import com.offlineUPI.backend.model.entity.Account;
import com.offlineUPI.backend.model.entity.TransactionRecord;
import com.offlineUPI.backend.repository.AccountRepository;
import com.offlineUPI.backend.repository.TransactionRecordRepository;
import com.offlineUPI.backend.service.AccountService;
import com.offlineUPI.backend.service.TransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final AccountService accountService;
    private final TransferService transferService;
    private final TransactionRecordRepository transactionRecordRepository;

    @Override
    public void run(String... args) {

        log.info("\n==========================================");
        log.info("🏦 OFFLINE UPI BACKEND - Testing Services");
        log.info("==========================================\n");

        // TEST 1: Create accounts
        log.info("📝 TEST 1: Creating accounts...");

        Account alice = accountService.createAccount(
                "alice@upi", "Alice Smith", new BigDecimal("10000.00")
        );

        Account bob = accountService.createAccount(
                "bob@upi", "Bob Jones", new BigDecimal("5000.00")
        );

        Account charlie = accountService.createAccount(
                "charlie@upi", "Charlie Brown", new BigDecimal("3000.00")
        );

        log.info("✅ Created 3 accounts\n");

        // TEST 2: Check balances
        log.info("💰 TEST 2: Checking balances...");
        log.info("Alice balance: ₹{}", accountService.getBalance("alice@upi"));
        log.info("Bob balance: ₹{}", accountService.getBalance("bob@upi"));
        log.info("Charlie balance: ₹{}\n", accountService.getBalance("charlie@upi"));

        // TEST 3: Successful transfer
        log.info("💸 TEST 3: Transferring ₹500 from Alice to Bob...");
        TransferResult result1 = transferService.transfer(
                "alice@upi", "bob@upi",
                new BigDecimal("500.00"),
                "Lunch payment"
        );
        log.info("✅ Transfer result: {}", result1.getMessage());
        log.info("Reference ID: {}", result1.getReferenceId());
        log.info("Alice new balance: ₹{}", result1.getFromBalanceAfter());
        log.info("Bob new balance: ₹{}\n", result1.getToBalanceAfter());

        // TEST 4: Failed transfer (insufficient balance)
        log.info("❌ TEST 4: Trying to transfer more than balance...");
        try {
            transferService.transfer(
                    "charlie@upi", "alice@upi",
                    new BigDecimal("5000.00"),  // Charlie only has 3000
                    "Should fail"
            );
        } catch (Exception e) {
            log.info("✅ Correctly failed: {}", e.getMessage());
        }
        log.info("");

        // TEST 5: Check transaction history
        log.info("📊 TEST 5: Checking transaction history...");
        List<TransactionRecord> aliceTransactions = transactionRecordRepository
                .findByAccountNumberOrderByTransactionTimeDesc("alice@upi");

        log.info("Alice's transactions ({} records):", aliceTransactions.size());
        for (TransactionRecord record : aliceTransactions) {
            log.info("  {} | Amount: ₹{} | Balance: ₹{} → ₹{} | {}",
                    record.getType(),
                    record.getAmount(),
                    record.getBalanceBefore(),
                    record.getBalanceAfter(),
                    record.getDescription()
            );
        }
        log.info("");

        // TEST 6: Transfer to self (should fail)
        log.info("🔄 TEST 6: Trying to transfer to same account...");
        try {
            transferService.transfer(
                    "alice@upi", "alice@upi",
                    new BigDecimal("100.00"),
                    "To myself"
            );
        } catch (Exception e) {
            log.info("✅ Correctly failed: {}", e.getMessage());
        }

        log.info("\n==========================================");
        log.info("✅ ALL TESTS COMPLETED SUCCESSFULLY!");
        log.info("==========================================\n");
    }
}
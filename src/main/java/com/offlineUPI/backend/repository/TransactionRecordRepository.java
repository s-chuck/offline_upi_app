package com.offlineUPI.backend.repository;

import com.offlineUPI.backend.model.entity.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRecordRepository
        extends JpaRepository<TransactionRecord, UUID> {

    // Find all transactions for an account (newest first)
    List<TransactionRecord> findByAccountNumberOrderByTransactionTimeDesc(
            String accountNumber
    );

    // Find by reference ID (links debit and credit)
    List<TransactionRecord> findByReferenceId(String referenceId);
}
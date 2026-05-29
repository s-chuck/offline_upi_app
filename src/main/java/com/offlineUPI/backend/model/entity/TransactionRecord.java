package com.offlineUPI.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transaction_records")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TransactionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Transaction type enum
     * DEBIT: Money going out
     * CREDIT: Money coming in
     */
    public enum TransactionType {
        DEBIT, CREDIT
    }

    @Enumerated(EnumType.STRING)  // Store as string in DB (not number)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private String accountNumber;  // Whose account

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(precision = 19, scale = 4)
    private BigDecimal balanceBefore;  // Balance before transaction

    @Column(precision = 19, scale = 4)
    private BigDecimal balanceAfter;   // Balance after transaction

    @Column(length = 500)
    private String description;  // e.g., "Payment to Alice"

    private String referenceId;  // Links debit and credit together

    @Column(nullable = false)
    private LocalDateTime transactionTime;

    @PrePersist
    protected void onCreate() {
        if (transactionTime == null) {
            transactionTime = LocalDateTime.now();
        }
    }
}
package com.offlineUPI.backend.model.entity;

// These imports come from JPA (Java Persistence API)

import jakarta.persistence.*;
import lombok.*;  // Lombok generates getters, setters, etc.

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * @Entity tells Spring: "This class should be a database table"
 * <p>
 * Without @Entity: Just a normal Java class
 * With @Entity: Spring creates table automatically
 */
@Entity
/**
 * @Table lets you customize the table name
 * Without it: Table name = class name ("Account")
 * With it: Table name = "accounts" (better naming convention)
 */
@Table(name = "accounts")

// Lombok annotations - they generate code at compile time
@Getter  // Creates getBalance(), getName(), etc.
@Setter  // Creates setBalance(), setName(), etc.
@NoArgsConstructor  // Creates Account() constructor
@AllArgsConstructor // Creates Account(id, name, ...) constructor
@Builder  // Lets you use Account.builder().name("Alice").build()

public class Account {

    /**
     * @Id = Primary Key
     * Every database table needs a unique identifier
     * Like Aadhaar number for people
     */
    @Id
    /**
     * @GeneratedValue = Auto-generate ID values
     * Strategy = UUID: Generates unique strings like "a1b2c3d4-..."
     * Other options: AUTO (database decides), IDENTITY (auto-increment)
     */
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    // UUID is better than Long because:
    // - Can't guess next ID (security)
    // - Works across multiple databases (no conflicts)

    /**
     * @Column adds constraints to database column
     * unique = true: No two accounts can have same accountNumber
     * nullable = false: Must have a value (NOT NULL)
     */
    @Column(unique = true, nullable = false)
    private String accountNumber;  // e.g., "alice@upi"

    @Column(nullable = false)
    private String accountHolderName;  // e.g., "Alice Smith"

    /**
     * BigDecimal instead of double for money
     * WHY: double has rounding errorsa
     * <p>
     * Example of double problem:
     * 0.1 + 0.2 = 0.30000000000000004 (wrong!)
     * <p>
     * BigDecimal is precise:
     * new BigDecimal("0.1").add(new BigDecimal("0.2")) = 0.3 (correct!)
     * <p>
     * precision = 19: Total digits
     * scale = 4: Digits after decimal (₹10,000.1234 max)
     */
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance;

    /**
     * @Version for Optimistic Locking
     * <p>
     * Problem: Two people try to withdraw from same account
     * Thread-1: Reads balance = 1000
     * Thread-2: Reads balance = 1000
     * Thread-1: Sets balance = 500 (1000 - 500)
     * Thread-2: Sets balance = 800 (1000 - 200)
     * Result: Both succeed, should have 300, but have 800!
     * <p>
     * Solution with @Version:
     * Thread-1: Reads version=1, saves with WHERE version=1 → version becomes 2
     * Thread-2: Reads version=1, tries to save WHERE version=1 → FAILS!
     * Because version is now 2, no row has version=1
     */
    @Version
    private Long version;

    // Audit fields - track when records change
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * @PrePersist: Runs automatically before saving NEW entity
     * Sets timestamps automatically
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * @PreUpdate: Runs automatically before UPDATING existing entity
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Business methods - encapsulate logic in entity
     * Better than manipulating balance directly
     */
    public boolean hasSufficientBalance(BigDecimal amount) {
        // compareTo returns: -1 (less), 0 (equal), 1 (greater)
        return balance.compareTo(amount) >= 0;
    }           

    public void debit(BigDecimal amount) {
        if (!hasSufficientBalance(amount)) {
            throw new RuntimeException("Insufficient balance!");
        }
        // subtract = balance - amount (returns new BigDecimal)
        this.balance = this.balance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        // add = balance + amount
        this.balance = this.balance.add(amount);
    }
}



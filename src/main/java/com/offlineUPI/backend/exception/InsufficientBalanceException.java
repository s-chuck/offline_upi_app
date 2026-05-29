package com.offlineUPI.backend.exception;
import java.math.BigDecimal;
/**
 * Custom exception for business rule violations
 *
 * Why custom exceptions?
 * - More descriptive than generic RuntimeException
 * - Can be caught specifically in exception handlers
 * - Can carry additional context about the error
 *
 * Extending RuntimeException (unchecked):
 * - Don't need to declare in method signatures
 * - Transaction will auto-rollback when thrown
 */
// Private - Only this class can acess these feilds. Final - The value can not be changed once it's set.
public class InsufficientBalanceException extends RuntimeException {

    private final String accountNumber;
    private final BigDecimal requested;
    private final BigDecimal available;

    public InsufficientBalanceException(
            String accountNumber,
            java.math.BigDecimal requested,
            java.math.BigDecimal available) {

        // Call parent constructor with descriptive message
        super(String.format(
                "Insufficient balance for account %s. Requested: ₹%s, Available: ₹%s",
                accountNumber, requested, available
        ));

        this.accountNumber = accountNumber;
        this.requested = requested;
        this.available = available;
    }

    // Getters for exception details
    public String getAccountNumber() { return accountNumber; }
    public java.math.BigDecimal getRequested() { return requested; }
    public java.math.BigDecimal getAvailable() { return available; }
}
package com.offlineUPI.backend.exception;

/**
 * Thrown when account lookup fails
 */
public class AccountNotFoundException extends RuntimeException {

    private final String accountIdentifier;

    public AccountNotFoundException(String accountIdentifier) {
        super("Account not found: " + accountIdentifier);
        this.accountIdentifier = accountIdentifier;
    }

    public String getAccountIdentifier() {
        return accountIdentifier;
    }
}
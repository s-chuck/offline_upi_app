package com.offlineUPI.backend.model.dto;


import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object)
 * Used to return structured response from service
 *
 * Why not return the entity directly?
 * - Entities may have sensitive data we don't want to expose
 * - DTOs can be shaped to what the client needs
 * - Decouples database structure from API response
 */
@Data
@Builder
public class TransferResult {
    private String referenceId;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private BigDecimal fromBalanceAfter;
    private BigDecimal toBalanceAfter;
    private LocalDateTime timestamp;
    private boolean success;
    private String message;
}

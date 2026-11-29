package com.xbank.opf.acl.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Typed domain request translated by the Anti-Corruption Layer into legacy core-banking payloads.
 */
public record CoreBankingRequest(
        String requestId,
        String accountId,
        CoreBankingOperation operation,
        BigDecimal amount,
        String currency,
        String correlationId
) {
    public CoreBankingRequest {
        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException("requestId must not be blank");
        }
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("accountId must not be blank");
        }
        Objects.requireNonNull(operation, "operation must not be null");
        if (operation == CoreBankingOperation.PAYMENT_POSTING) {
            Objects.requireNonNull(amount, "amount is required for PAYMENT_POSTING");
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("amount must be positive for PAYMENT_POSTING");
            }
        }
        requestId = requestId.trim();
        accountId = accountId.trim();
        currency = (currency == null || currency.isBlank()) ? "AED" : currency.trim().toUpperCase();
        correlationId = (correlationId == null || correlationId.isBlank()) ? requestId : correlationId.trim();
    }

    public static CoreBankingRequest accountInquiry(String requestId, String accountId) {
        return new CoreBankingRequest(requestId, accountId, CoreBankingOperation.ACCOUNT_INQUIRY, null, "AED", requestId);
    }
}

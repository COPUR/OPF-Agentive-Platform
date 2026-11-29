package com.xbank.opf.acl.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Typed domain response translated back from legacy core-banking XML payloads.
 */
public record CoreBankingResponse(
        String requestId,
        String accountId,
        String status,
        String statusCode,
        BigDecimal availableBalance,
        String currency,
        String coreReference,
        String errorMessage
) {
    public CoreBankingResponse {
        Objects.requireNonNull(requestId, "requestId must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(statusCode, "statusCode must not be null");
    }

    public boolean isSuccess() {
        return "SUCCESS".equalsIgnoreCase(status);
    }
}

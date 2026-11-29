package com.xbank.opf.mediator.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable payment initiation command validated before transactional outbox persistence.
 */
public record PaymentCommand(
        String idempotencyKey,
        String sourceAccountId,
        String destinationIban,
        BigDecimal amount,
        String currency,
        String consentId
) {
    public PaymentCommand {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("idempotencyKey must not be blank");
        }
        if (sourceAccountId == null || sourceAccountId.isBlank()) {
            throw new IllegalArgumentException("sourceAccountId must not be blank");
        }
        if (destinationIban == null || destinationIban.isBlank()) {
            throw new IllegalArgumentException("destinationIban must not be blank");
        }
        Objects.requireNonNull(amount, "amount must not be null");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (currency == null || currency.isBlank() || currency.trim().length() != 3) {
            throw new IllegalArgumentException("currency must be a 3-letter ISO code");
        }
        if (consentId == null || consentId.isBlank()) {
            throw new IllegalArgumentException("consentId must not be blank");
        }
        idempotencyKey = idempotencyKey.trim();
        sourceAccountId = sourceAccountId.trim();
        destinationIban = destinationIban.trim();
        currency = currency.trim().toUpperCase();
        consentId = consentId.trim();
    }
}

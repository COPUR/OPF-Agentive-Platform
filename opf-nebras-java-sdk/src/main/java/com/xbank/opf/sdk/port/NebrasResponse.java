package com.xbank.opf.sdk.port;

import java.util.Objects;

/**
 * Typed response returned by {@link NebrasTransportPort}.
 */
public record NebrasResponse(
        int statusCode,
        String intentId,
        String rawBody
) {
    public NebrasResponse {
        rawBody = rawBody == null ? "" : rawBody;
    }

    public boolean isSuccess() {
        return statusCode >= 200 && statusCode < 300;
    }

    public String requireIntentId() {
        if (intentId == null || intentId.isBlank()) {
            throw new IllegalStateException("Nebras response missing intentId (status=" + statusCode + ")");
        }
        return Objects.requireNonNull(intentId);
    }
}

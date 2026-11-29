package com.xbank.opf.cognitive.domain;

import java.util.Map;

/**
 * Result of PII tokenization: sanitized text safe for LLM prompt context plus
 * a detached token vault kept outside the prompt for deterministic reconstruction.
 */
public record SanitizedPayload(
        String sanitizedText,
        Map<String, String> tokenVault
) {
    public SanitizedPayload {
        sanitizedText = sanitizedText == null ? "" : sanitizedText;
        tokenVault = tokenVault == null ? Map.of() : Map.copyOf(tokenVault);
    }
}

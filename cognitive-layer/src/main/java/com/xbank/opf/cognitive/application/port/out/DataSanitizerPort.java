package com.xbank.opf.cognitive.application.port.out;

import com.xbank.opf.cognitive.domain.SanitizedPayload;

import java.util.Map;

/**
 * Hexagonal port for scrubbing, tokenizing, and deterministically reconstructing
 * sensitive UAE Open Finance PII and financial data outside LLM prompt contexts.
 */
public interface DataSanitizerPort {

    /**
     * Irreversibly scrubs PII/financial values with category redaction placeholders.
     */
    String scrubPii(String rawPrompt);

    /**
     * Replaces sensitive entities with deterministic tokens and returns a detached token vault.
     */
    SanitizedPayload tokenize(String rawPrompt);

    /**
     * Deterministically reconstructs original values from a tokenized output using the detached vault.
     */
    String reconstruct(String tokenizedText, Map<String, String> tokenVault);
}

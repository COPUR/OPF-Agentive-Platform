package com.xbank.opf.cognitive;

import com.xbank.opf.cognitive.adapter.out.llm.Agent3Scoper;
import com.xbank.opf.cognitive.application.port.out.DataSanitizerPort;
import com.xbank.opf.cognitive.domain.SanitizedPayload;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DataSanitizerTest {

    private final DataSanitizerPort sanitizer = new Agent3Scoper();

    @Test
    public void testPiiScrubbing() {
        String rawPrompt = "Transfer 100 AED from account 9934123 to EID 784-1234-5678901-2";

        String scrubbedPrompt = sanitizer.scrubPii(rawPrompt);

        assertFalse(scrubbedPrompt.contains("9934123"));
        assertFalse(scrubbedPrompt.contains("784-1234-5678901-2"));
        assertFalse(scrubbedPrompt.contains("100 AED"));
        assertTrue(scrubbedPrompt.contains("[HASH_ACCT]"));
        assertTrue(scrubbedPrompt.contains("[HASH_EID]"));
        assertTrue(scrubbedPrompt.contains("[HASH_AMOUNT]"));
    }

    @Test
    public void testScrubsAllSupportedUaeFinancialPiiCategories() {
        String rawPrompt = "Customer EID 784-1990-1234567-8 with IBAN AE070331234567890123456, "
                + "account ACCT-9934123, email ali.customer@xbank.ae, phone +971 50 123 4567 "
                + "requested AED 12,500.75 transfer from 050-987-6543.";

        String scrubbed = sanitizer.scrubPii(rawPrompt);

        assertFalse(scrubbed.contains("784-1990-1234567-8"));
        assertFalse(scrubbed.contains("AE070331234567890123456"));
        assertFalse(scrubbed.contains("ACCT-9934123"));
        assertFalse(scrubbed.contains("ali.customer@xbank.ae"));
        assertFalse(scrubbed.contains("+971 50 123 4567"));
        assertFalse(scrubbed.contains("050-987-6543"));
        assertFalse(scrubbed.contains("AED 12,500.75"));

        assertTrue(scrubbed.contains("[HASH_EID]"));
        assertTrue(scrubbed.contains("[HASH_IBAN]"));
        assertTrue(scrubbed.contains("[HASH_ACCT]"));
        assertTrue(scrubbed.contains("[HASH_EMAIL]"));
        assertTrue(scrubbed.contains("[HASH_PHONE]"));
        assertTrue(scrubbed.contains("[HASH_AMOUNT]"));
    }

    @Test
    public void testTokenizeAndDeterministicReconstructRoundTrip() {
        String rawPrompt = "Pay 2,450.00 AED to IBAN AE07 0331 2345 6789 0123 456 for EID 784-1988-7654321-1 "
                + "and notify user@example.ae or +971501234567 from ACCT-7654321 (confirm EID 784-1988-7654321-1).";

        SanitizedPayload payload = sanitizer.tokenize(rawPrompt);

        assertFalse(payload.sanitizedText().contains("784-1988-7654321-1"));
        assertFalse(payload.sanitizedText().contains("AE07 0331 2345 6789 0123 456"));
        assertFalse(payload.sanitizedText().contains("user@example.ae"));
        assertFalse(payload.sanitizedText().contains("+971501234567"));
        assertFalse(payload.sanitizedText().contains("2,450.00 AED"));
        assertFalse(payload.sanitizedText().contains("ACCT-7654321"));

        // Duplicate EID reuses the same deterministic token
        assertEquals(6, payload.tokenVault().size());
        assertEquals("784-1988-7654321-1", payload.tokenVault().get("[TOK_EID_1]"));

        String reconstructed = sanitizer.reconstruct(payload.sanitizedText(), payload.tokenVault());
        assertEquals(rawPrompt, reconstructed);
    }

    @Test
    public void testHandlesNullAndEmptyInputsSafely() {
        assertEquals("", sanitizer.scrubPii(null));
        assertEquals("", sanitizer.scrubPii(""));
        SanitizedPayload empty = sanitizer.tokenize(null);
        assertEquals("", empty.sanitizedText());
        assertTrue(empty.tokenVault().isEmpty());
        assertEquals("", sanitizer.reconstruct(null, empty.tokenVault()));
    }
}

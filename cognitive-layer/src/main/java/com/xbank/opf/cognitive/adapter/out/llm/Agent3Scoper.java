package com.xbank.opf.cognitive.adapter.out.llm;

import com.xbank.opf.cognitive.application.port.out.DataSanitizerPort;
import com.xbank.opf.cognitive.domain.SanitizedPayload;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PII sanitizer and reversible tokenizer implementing {@link DataSanitizerPort}.
 * Covers UAE Emirates IDs, UAE IBANs, email addresses, UAE phone numbers,
 * monetary amounts, and account references.
 */
@Service
public class Agent3Scoper implements DataSanitizerPort {

    private record Rule(String category, String hashPlaceholder, Pattern pattern) {}

    private static final List<Rule> RULES = List.of(
            new Rule("EID", "[HASH_EID]", Pattern.compile("\\b784-\\d{4}-\\d{7}-\\d\\b")),
            new Rule("IBAN", "[HASH_IBAN]", Pattern.compile("\\bAE\\d{2}(?:[\\s-]?\\d){19}\\b")),
            new Rule("EMAIL", "[HASH_EMAIL]", Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b")),
            new Rule("PHONE", "[HASH_PHONE]", Pattern.compile("(?:\\+971|00971)(?:[\\s-]?\\d){8,9}\\b|\\b05\\d(?:[\\s-]?\\d){7}\\b")),
            new Rule("AMOUNT", "[HASH_AMOUNT]", Pattern.compile(
                    "\\b(?:(?:AED|USD|EUR|GBP|SAR)\\s?(?:\\d{1,3}(?:,\\d{3})+|\\d+)(?:\\.\\d{1,2})?|(?:\\d{1,3}(?:,\\d{3})+|\\d+)(?:\\.\\d{1,2})?\\s?(?:AED|USD|EUR|GBP|SAR))\\b")),
            new Rule("ACCT", "[HASH_ACCT]", Pattern.compile("\\b(?:ACCT[-_]?|ACC[-_]?)\\d{6,16}\\b|\\b\\d{7,16}\\b"))
    );

    @Override
    public String scrubPii(String rawPrompt) {
        if (rawPrompt == null || rawPrompt.isEmpty()) {
            return rawPrompt == null ? "" : rawPrompt;
        }
        String sanitized = rawPrompt;
        for (Rule rule : RULES) {
            sanitized = rule.pattern().matcher(sanitized).replaceAll(Matcher.quoteReplacement(rule.hashPlaceholder()));
        }
        return sanitized;
    }

    @Override
    public SanitizedPayload tokenize(String rawPrompt) {
        if (rawPrompt == null || rawPrompt.isEmpty()) {
            return new SanitizedPayload("", Map.of());
        }
        String current = rawPrompt;
        Map<String, String> tokenVault = new LinkedHashMap<>();
        Map<String, String> reverseLookup = new LinkedHashMap<>();

        for (Rule rule : RULES) {
            Matcher matcher = rule.pattern().matcher(current);
            StringBuilder buffer = new StringBuilder();
            int sequence = 1;
            while (matcher.find()) {
                String original = matcher.group();
                String lookupKey = rule.category() + ":" + original;
                String token = reverseLookup.get(lookupKey);
                if (token == null) {
                    token = "[TOK_" + rule.category() + "_" + sequence++ + "]";
                    reverseLookup.put(lookupKey, token);
                    tokenVault.put(token, original);
                }
                matcher.appendReplacement(buffer, Matcher.quoteReplacement(token));
            }
            matcher.appendTail(buffer);
            current = buffer.toString();
        }
        return new SanitizedPayload(current, tokenVault);
    }

    @Override
    public String reconstruct(String tokenizedText, Map<String, String> tokenVault) {
        if (tokenizedText == null || tokenizedText.isEmpty() || tokenVault == null || tokenVault.isEmpty()) {
            return tokenizedText == null ? "" : tokenizedText;
        }
        String restored = tokenizedText;
        for (Map.Entry<String, String> entry : tokenVault.entrySet()) {
            restored = restored.replace(entry.getKey(), entry.getValue());
        }
        return restored;
    }
}

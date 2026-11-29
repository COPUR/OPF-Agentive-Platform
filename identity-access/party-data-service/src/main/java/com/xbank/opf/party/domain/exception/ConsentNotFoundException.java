package com.xbank.opf.party.domain.exception;

public class ConsentNotFoundException extends RuntimeException {
    public ConsentNotFoundException(String consentId) {
        super("Consent not found: " + consentId);
    }
}

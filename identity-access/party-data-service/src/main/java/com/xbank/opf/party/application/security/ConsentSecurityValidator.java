package com.xbank.opf.party.application.security;

import com.xbank.opf.party.domain.exception.ConsentSecurityException;
import com.xbank.opf.party.domain.model.ConsentDocument;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;

/**
 * Security validator enforcing CBUAE Open Finance consent scope allow-lists,
 * OAuth2 scope coverage, TPP client ownership binding, and DPoP proof structure.
 */
@Component
public class ConsentSecurityValidator {

    public static final Set<String> ALLOWED_SCOPES = Set.of(
            "openid",
            "accounts:read",
            "balances:read",
            "transactions:read",
            "payments:write",
            "party:read"
    );

    public void validateRequestedScopes(Set<String> requestedScopes) {
        if (requestedScopes == null || requestedScopes.isEmpty()) {
            throw new ConsentSecurityException("At least one Open Finance scope is required");
        }
        for (String scope : requestedScopes) {
            if (scope == null || scope.isBlank() || !ALLOWED_SCOPES.contains(scope)) {
                throw new ConsentSecurityException("Unsupported or invalid Open Finance scope: " + scope);
            }
        }
    }

    public void validateRequiredScopes(Set<String> grantedScopes, Set<String> requiredScopes) {
        if (requiredScopes == null || requiredScopes.isEmpty()) {
            return;
        }
        if (grantedScopes == null || !grantedScopes.containsAll(requiredScopes)) {
            throw new ConsentSecurityException(
                    "Insufficient scopes: required " + requiredScopes + " but granted " + grantedScopes);
        }
    }

    public void validateTppOwnership(ConsentDocument consent, String callerTppClientId) {
        if (consent == null) {
            throw new ConsentSecurityException("Consent must not be null");
        }
        if (callerTppClientId == null || callerTppClientId.isBlank()) {
            throw new ConsentSecurityException("Caller TPP client ID is required");
        }
        if (!consent.getTppClientId().equals(callerTppClientId)) {
            throw new ConsentSecurityException(
                    "TPP client " + callerTppClientId + " is not authorised to access consent " + consent.getConsentId());
        }
    }

    public void validateDpopProof(String dpopHeader) {
        if (dpopHeader == null || dpopHeader.isBlank()) {
            throw new ConsentSecurityException("Missing DPoP proof header");
        }
        String[] parts = dpopHeader.trim().split("\\.");
        if (parts.length != 3 || parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()) {
            throw new ConsentSecurityException("Malformed DPoP proof: expected compact JWS with 3 segments");
        }
        try {
            String headerJson = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            if (!headerJson.contains("dpop+jwt")) {
                throw new ConsentSecurityException("DPoP proof header must declare typ=dpop+jwt");
            }
        } catch (IllegalArgumentException ex) {
            throw new ConsentSecurityException("Malformed base64url DPoP header");
        }
    }
}

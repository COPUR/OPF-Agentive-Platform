package com.xbank.opf.party.infrastructure.adapter.in.web;

import com.xbank.opf.party.application.security.ConsentSecurityValidator;
import com.xbank.opf.party.application.service.ConsentManagementService;
import com.xbank.opf.party.domain.model.ConsentDocument;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@RestController
@RequestMapping("/internal/sca")
public class ConsentController {

    private final ConsentManagementService consentManagementService;
    private final ConsentSecurityValidator securityValidator;

    public ConsentController(
            ConsentManagementService consentManagementService,
            ConsentSecurityValidator securityValidator
    ) {
        this.consentManagementService = Objects.requireNonNull(consentManagementService, "consentManagementService must not be null");
        this.securityValidator = Objects.requireNonNull(securityValidator, "securityValidator must not be null");
    }

    @PostMapping("/consent")
    public Map<String, Object> generateConsent(
            @RequestHeader(value = "X-TPP-Client-Id", defaultValue = "default-tpp") String tppClientId,
            @RequestHeader(value = "DPoP", required = false) String dpopHeader,
            @RequestBody(required = false) Map<String, Object> requestBody
    ) {
        if (dpopHeader != null && !dpopHeader.isBlank()) {
            securityValidator.validateDpopProof(dpopHeader);
        }
        String partyId = requestBody != null && requestBody.get("partyId") != null
                ? requestBody.get("partyId").toString()
                : "party-default";
        Set<String> scopes = extractScopes(requestBody);
        Instant expiresAt = Instant.now().plus(90, ChronoUnit.DAYS);

        ConsentDocument consent = consentManagementService.createConsent(partyId, tppClientId, scopes, expiresAt);
        return toResponse(consent);
    }

    @PostMapping("/consent/{consentId}/authorise")
    public Map<String, Object> authoriseConsent(
            @PathVariable String consentId,
            @RequestHeader("X-TPP-Client-Id") String tppClientId,
            @RequestHeader("DPoP") String dpopHeader,
            @RequestBody(required = false) Map<String, Object> requestBody
    ) {
        securityValidator.validateDpopProof(dpopHeader);
        Set<String> grantedScopes = extractScopes(requestBody);
        ConsentDocument consent = consentManagementService.authoriseConsent(consentId, tppClientId, grantedScopes);
        return toResponse(consent);
    }

    @DeleteMapping("/consent/{consentId}")
    public Map<String, Object> revokeConsent(
            @PathVariable String consentId,
            @RequestHeader(value = "X-TPP-Client-Id", defaultValue = "default-tpp") String tppClientId
    ) {
        ConsentDocument consent = consentManagementService.revokeConsent(consentId, tppClientId);
        return toResponse(consent);
    }

    @GetMapping("/consent/{consentId}")
    public Map<String, Object> getConsent(@PathVariable String consentId) {
        return toResponse(consentManagementService.getConsent(consentId));
    }

    private Set<String> extractScopes(Map<String, Object> requestBody) {
        if (requestBody == null || !(requestBody.get("scopes") instanceof Iterable<?> iterable)) {
            return Set.of("accounts:read");
        }
        java.util.LinkedHashSet<String> scopes = new java.util.LinkedHashSet<>();
        for (Object item : iterable) {
            if (item != null) {
                scopes.add(item.toString());
            }
        }
        return scopes;
    }

    private Map<String, Object> toResponse(ConsentDocument consent) {
        return Map.of(
                "consentId", consent.getConsentId(),
                "partyId", consent.getPartyId(),
                "tppClientId", consent.getTppClientId(),
                "status", consent.getStatus().name(),
                "scopes", consent.getScopes()
        );
    }
}

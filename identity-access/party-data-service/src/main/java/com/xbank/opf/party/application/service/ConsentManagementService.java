package com.xbank.opf.party.application.service;

import com.xbank.opf.party.application.security.ConsentSecurityValidator;
import com.xbank.opf.party.domain.exception.ConsentNotFoundException;
import com.xbank.opf.party.domain.exception.InvalidConsentStateException;
import com.xbank.opf.party.domain.model.ConsentDocument;
import com.xbank.opf.party.domain.model.ConsentStatus;
import com.xbank.opf.party.domain.port.out.ConsentRepositoryPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Application service governing typed Open Finance consent lifecycle transitions
 * (AWAITING_AUTHORISATION -> AUTHORISED -> REVOKED / EXPIRED) and security checks.
 */
@Service
public class ConsentManagementService {

    private final ConsentRepositoryPort consentRepository;
    private final ConsentSecurityValidator securityValidator;
    private final Clock clock;

    @Autowired
    public ConsentManagementService(
            ConsentRepositoryPort consentRepository,
            ConsentSecurityValidator securityValidator
    ) {
        this(consentRepository, securityValidator, Clock.systemUTC());
    }

    public ConsentManagementService(
            ConsentRepositoryPort consentRepository,
            ConsentSecurityValidator securityValidator,
            Clock clock
    ) {
        this.consentRepository = Objects.requireNonNull(consentRepository, "consentRepository must not be null");
        this.securityValidator = Objects.requireNonNull(securityValidator, "securityValidator must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public ConsentDocument createConsent(String partyId, String tppClientId, Set<String> scopes, Instant expiresAt) {
        if (partyId == null || partyId.isBlank()) {
            throw new IllegalArgumentException("partyId must not be blank");
        }
        if (tppClientId == null || tppClientId.isBlank()) {
            throw new IllegalArgumentException("tppClientId must not be blank");
        }
        securityValidator.validateRequestedScopes(scopes);

        Instant now = clock.instant();
        if (expiresAt == null || !expiresAt.isAfter(now)) {
            throw new IllegalArgumentException("expiresAt must be in the future");
        }

        ConsentDocument consent = new ConsentDocument(
                "c-" + UUID.randomUUID(),
                partyId.trim(),
                tppClientId.trim(),
                scopes,
                ConsentStatus.AWAITING_AUTHORISATION,
                now,
                expiresAt
        );
        return consentRepository.save(consent);
    }

    public ConsentDocument authoriseConsent(String consentId, String callerTppClientId, Set<String> grantedScopes) {
        ConsentDocument consent = getConsent(consentId);
        securityValidator.validateTppOwnership(consent, callerTppClientId);
        securityValidator.validateRequestedScopes(grantedScopes);
        securityValidator.validateRequiredScopes(grantedScopes, consent.getScopes());

        Instant now = clock.instant();
        try {
            consent.authorise(now);
        } catch (InvalidConsentStateException ex) {
            if (consent.getStatus() == ConsentStatus.EXPIRED) {
                consentRepository.save(consent);
            }
            throw ex;
        }
        return consentRepository.save(consent);
    }

    public ConsentDocument revokeConsent(String consentId, String callerTppClientId) {
        ConsentDocument consent = getConsent(consentId);
        securityValidator.validateTppOwnership(consent, callerTppClientId);
        consent.revoke(clock.instant());
        return consentRepository.save(consent);
    }

    public ConsentDocument expireConsent(String consentId) {
        ConsentDocument consent = getConsent(consentId);
        consent.expire(clock.instant());
        return consentRepository.save(consent);
    }

    public ConsentDocument getConsent(String consentId) {
        if (consentId == null || consentId.isBlank()) {
            throw new IllegalArgumentException("consentId must not be blank");
        }
        return consentRepository.findById(consentId)
                .orElseThrow(() -> new ConsentNotFoundException(consentId));
    }
}

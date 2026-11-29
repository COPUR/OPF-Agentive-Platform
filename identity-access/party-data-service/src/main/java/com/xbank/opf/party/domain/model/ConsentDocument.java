package com.xbank.opf.party.domain.model;

import com.xbank.opf.party.domain.exception.InvalidConsentStateException;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Typed MongoDB document representing an Open Finance consent aggregate
 * with explicit state-transition invariants.
 */
@Document(collection = "consents")
public class ConsentDocument {

    @Id
    private String consentId;

    @Indexed
    private String partyId;

    @Indexed
    private String tppClientId;

    private Set<String> scopes;
    private ConsentStatus status;
    private Instant createdAt;
    private Instant expiresAt;
    private Instant authorisedAt;
    private Instant revokedAt;

    public ConsentDocument() {
        this.scopes = new LinkedHashSet<>();
    }

    public ConsentDocument(
            String consentId,
            String partyId,
            String tppClientId,
            Set<String> scopes,
            ConsentStatus status,
            Instant createdAt,
            Instant expiresAt
    ) {
        this.consentId = Objects.requireNonNull(consentId, "consentId must not be null");
        this.partyId = Objects.requireNonNull(partyId, "partyId must not be null");
        this.tppClientId = Objects.requireNonNull(tppClientId, "tppClientId must not be null");
        this.scopes = new LinkedHashSet<>(Objects.requireNonNull(scopes, "scopes must not be null"));
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt must not be null");
    }

    public void authorise(Instant now) {
        Objects.requireNonNull(now, "now must not be null");
        if (this.status != ConsentStatus.AWAITING_AUTHORISATION) {
            throw new InvalidConsentStateException(
                    "Cannot authorise consent " + consentId + " from state " + status);
        }
        if (!now.isBefore(this.expiresAt)) {
            this.status = ConsentStatus.EXPIRED;
            throw new InvalidConsentStateException(
                    "Cannot authorise consent " + consentId + " because it expired at " + expiresAt);
        }
        this.status = ConsentStatus.AUTHORISED;
        this.authorisedAt = now;
    }

    public void revoke(Instant now) {
        Objects.requireNonNull(now, "now must not be null");
        if (this.status != ConsentStatus.AWAITING_AUTHORISATION && this.status != ConsentStatus.AUTHORISED) {
            throw new InvalidConsentStateException(
                    "Cannot revoke consent " + consentId + " from terminal state " + status);
        }
        this.status = ConsentStatus.REVOKED;
        this.revokedAt = now;
    }

    public void expire(Instant now) {
        Objects.requireNonNull(now, "now must not be null");
        if (this.status != ConsentStatus.AWAITING_AUTHORISATION && this.status != ConsentStatus.AUTHORISED) {
            throw new InvalidConsentStateException(
                    "Cannot expire consent " + consentId + " from terminal state " + status);
        }
        if (now.isBefore(this.expiresAt)) {
            throw new InvalidConsentStateException(
                    "Cannot expire consent " + consentId + " before expiresAt " + expiresAt);
        }
        this.status = ConsentStatus.EXPIRED;
    }

    public String getConsentId() {
        return consentId;
    }

    public void setConsentId(String consentId) {
        this.consentId = consentId;
    }

    public String getPartyId() {
        return partyId;
    }

    public void setPartyId(String partyId) {
        this.partyId = partyId;
    }

    public String getTppClientId() {
        return tppClientId;
    }

    public void setTppClientId(String tppClientId) {
        this.tppClientId = tppClientId;
    }

    public Set<String> getScopes() {
        return Collections.unmodifiableSet(scopes);
    }

    public void setScopes(Set<String> scopes) {
        this.scopes = scopes == null ? new LinkedHashSet<>() : new LinkedHashSet<>(scopes);
    }

    public ConsentStatus getStatus() {
        return status;
    }

    public void setStatus(ConsentStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getAuthorisedAt() {
        return authorisedAt;
    }

    public void setAuthorisedAt(Instant authorisedAt) {
        this.authorisedAt = authorisedAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(Instant revokedAt) {
        this.revokedAt = revokedAt;
    }
}

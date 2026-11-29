package com.xbank.opf.party.domain.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Typed MongoDB document representing a Third-Party Provider (TPP) onboarding application.
 */
@Document(collection = "tppApplications")
public class TppApplicationDocument {

    @Id
    private String applicationId;

    @Indexed(unique = true)
    private String tppName;

    private String cbuaeLicenseNumber;
    private String clientId;
    private String status;
    private Set<String> approvedScopes;
    private Instant createdAt;

    public TppApplicationDocument() {
        this.approvedScopes = new LinkedHashSet<>();
    }

    public TppApplicationDocument(
            String applicationId,
            String tppName,
            String cbuaeLicenseNumber,
            String clientId,
            String status,
            Set<String> approvedScopes,
            Instant createdAt
    ) {
        this.applicationId = Objects.requireNonNull(applicationId, "applicationId must not be null");
        this.tppName = Objects.requireNonNull(tppName, "tppName must not be null");
        this.cbuaeLicenseNumber = cbuaeLicenseNumber;
        this.clientId = clientId;
        this.status = status == null ? "PENDING_REVIEW" : status;
        this.approvedScopes = approvedScopes == null ? new LinkedHashSet<>() : new LinkedHashSet<>(approvedScopes);
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getTppName() {
        return tppName;
    }

    public void setTppName(String tppName) {
        this.tppName = tppName;
    }

    public String getCbuaeLicenseNumber() {
        return cbuaeLicenseNumber;
    }

    public void setCbuaeLicenseNumber(String cbuaeLicenseNumber) {
        this.cbuaeLicenseNumber = cbuaeLicenseNumber;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Set<String> getApprovedScopes() {
        return Collections.unmodifiableSet(approvedScopes);
    }

    public void setApprovedScopes(Set<String> approvedScopes) {
        this.approvedScopes = approvedScopes == null ? new LinkedHashSet<>() : new LinkedHashSet<>(approvedScopes);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

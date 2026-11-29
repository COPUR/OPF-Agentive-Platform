package com.xbank.opf.party.domain.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Objects;

/**
 * Typed MongoDB document representing a verified customer party profile.
 */
@Document(collection = "partyProfiles")
public class PartyProfileDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    private String nationalId;

    private String fullName;
    private String email;
    private String kycStatus;
    private Instant createdAt;

    public PartyProfileDocument() {
    }

    public PartyProfileDocument(String id, String nationalId, String fullName, String email, String kycStatus, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.nationalId = Objects.requireNonNull(nationalId, "nationalId must not be null");
        this.fullName = Objects.requireNonNull(fullName, "fullName must not be null");
        this.email = email;
        this.kycStatus = kycStatus == null ? "VERIFIED" : kycStatus;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getKycStatus() {
        return kycStatus;
    }

    public void setKycStatus(String kycStatus) {
        this.kycStatus = kycStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

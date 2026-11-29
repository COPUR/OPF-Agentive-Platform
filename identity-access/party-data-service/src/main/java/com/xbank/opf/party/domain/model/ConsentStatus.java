package com.xbank.opf.party.domain.model;

/**
 * Lifecycle states of an Open Finance consent under CBUAE SCA rules.
 */
public enum ConsentStatus {
    AWAITING_AUTHORISATION,
    AUTHORISED,
    REVOKED,
    EXPIRED
}

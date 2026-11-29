package com.xbank.opf.party.application.service;

import com.xbank.opf.party.application.security.ConsentSecurityValidator;
import com.xbank.opf.party.domain.exception.ConsentNotFoundException;
import com.xbank.opf.party.domain.exception.ConsentSecurityException;
import com.xbank.opf.party.domain.exception.InvalidConsentStateException;
import com.xbank.opf.party.domain.model.ConsentDocument;
import com.xbank.opf.party.domain.model.ConsentStatus;
import com.xbank.opf.party.domain.port.out.ConsentRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ConsentManagementServiceTest {

    private InMemoryConsentRepository repository;
    private ConsentSecurityValidator validator;
    private MutableClock clock;
    private ConsentManagementService service;

    @BeforeEach
    public void setUp() {
        repository = new InMemoryConsentRepository();
        validator = new ConsentSecurityValidator();
        clock = new MutableClock(Instant.parse("2026-06-01T10:00:00Z"));
        service = new ConsentManagementService(repository, validator, clock);
    }

    @Test
    public void testFullLifecycleAwaitingToAuthorisedToRevoked() {
        Instant expiresAt = clock.instant().plus(30, ChronoUnit.DAYS);
        ConsentDocument created = service.createConsent(
                "party-001", "tpp-fintech-1", Set.of("accounts:read", "balances:read"), expiresAt);

        assertEquals(ConsentStatus.AWAITING_AUTHORISATION, created.getStatus());
        assertNotNull(created.getConsentId());

        ConsentDocument authorised = service.authoriseConsent(
                created.getConsentId(), "tpp-fintech-1", Set.of("accounts:read", "balances:read", "openid"));
        assertEquals(ConsentStatus.AUTHORISED, authorised.getStatus());
        assertNotNull(authorised.getAuthorisedAt());

        ConsentDocument revoked = service.revokeConsent(created.getConsentId(), "tpp-fintech-1");
        assertEquals(ConsentStatus.REVOKED, revoked.getStatus());
        assertNotNull(revoked.getRevokedAt());
    }

    @Test
    public void testAuthorisedConsentTransitionsToExpiredAfterExpiryTime() {
        Instant expiresAt = clock.instant().plus(1, ChronoUnit.HOURS);
        ConsentDocument created = service.createConsent(
                "party-002", "tpp-fintech-1", Set.of("accounts:read"), expiresAt);
        service.authoriseConsent(created.getConsentId(), "tpp-fintech-1", Set.of("accounts:read"));

        // Attempting to expire before expiresAt must fail
        assertThrows(InvalidConsentStateException.class, () -> service.expireConsent(created.getConsentId()));

        // Advance clock past expiry
        clock.advanceTo(expiresAt.plusSeconds(1));
        ConsentDocument expired = service.expireConsent(created.getConsentId());
        assertEquals(ConsentStatus.EXPIRED, expired.getStatus());
    }

    @Test
    public void testCannotAuthoriseAfterExpiryAndPersistsExpiredState() {
        Instant expiresAt = clock.instant().plus(10, ChronoUnit.MINUTES);
        ConsentDocument created = service.createConsent(
                "party-003", "tpp-fintech-1", Set.of("accounts:read"), expiresAt);

        clock.advanceTo(expiresAt.plusSeconds(5));
        assertThrows(InvalidConsentStateException.class,
                () -> service.authoriseConsent(created.getConsentId(), "tpp-fintech-1", Set.of("accounts:read")));

        assertEquals(ConsentStatus.EXPIRED, service.getConsent(created.getConsentId()).getStatus());
    }

    @Test
    public void testTerminalStatesCannotTransitionAgain() {
        Instant expiresAt = clock.instant().plus(7, ChronoUnit.DAYS);
        ConsentDocument created = service.createConsent(
                "party-004", "tpp-fintech-1", Set.of("payments:write"), expiresAt);
        service.authoriseConsent(created.getConsentId(), "tpp-fintech-1", Set.of("payments:write"));
        service.revokeConsent(created.getConsentId(), "tpp-fintech-1");

        assertThrows(InvalidConsentStateException.class,
                () -> service.authoriseConsent(created.getConsentId(), "tpp-fintech-1", Set.of("payments:write")));
        assertThrows(InvalidConsentStateException.class,
                () -> service.revokeConsent(created.getConsentId(), "tpp-fintech-1"));
    }

    @Test
    public void testRejectsUnsupportedScopesAndInsufficientGrantedScopes() {
        Instant expiresAt = clock.instant().plus(1, ChronoUnit.DAYS);

        assertThrows(ConsentSecurityException.class,
                () -> service.createConsent("party-005", "tpp-1", Set.of("admin:wildcard"), expiresAt));

        ConsentDocument created = service.createConsent(
                "party-005", "tpp-1", Set.of("accounts:read", "payments:write"), expiresAt);
        assertThrows(ConsentSecurityException.class,
                () -> service.authoriseConsent(created.getConsentId(), "tpp-1", Set.of("accounts:read")));
    }

    @Test
    public void testRejectsCrossTppAccessAndUnknownConsent() {
        Instant expiresAt = clock.instant().plus(1, ChronoUnit.DAYS);
        ConsentDocument created = service.createConsent(
                "party-006", "tpp-owner", Set.of("accounts:read"), expiresAt);

        assertThrows(ConsentSecurityException.class,
                () -> service.authoriseConsent(created.getConsentId(), "tpp-intruder", Set.of("accounts:read")));
        assertThrows(ConsentSecurityException.class,
                () -> service.revokeConsent(created.getConsentId(), "tpp-intruder"));
        assertThrows(ConsentNotFoundException.class,
                () -> service.getConsent("c-does-not-exist"));
    }

    private static class InMemoryConsentRepository implements ConsentRepositoryPort {
        private final Map<String, ConsentDocument> store = new LinkedHashMap<>();

        @Override
        public ConsentDocument save(ConsentDocument consent) {
            store.put(consent.getConsentId(), consent);
            return consent;
        }

        @Override
        public Optional<ConsentDocument> findById(String consentId) {
            return Optional.ofNullable(store.get(consentId));
        }

        @Override
        public List<ConsentDocument> findByPartyId(String partyId) {
            return store.values().stream()
                    .filter(c -> partyId.equals(c.getPartyId()))
                    .toList();
        }
    }

    private static class MutableClock extends Clock {
        private Instant current;

        private MutableClock(Instant initial) {
            this.current = initial;
        }

        void advanceTo(Instant instant) {
            this.current = instant;
        }

        @Override
        public java.time.ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current;
        }
    }
}

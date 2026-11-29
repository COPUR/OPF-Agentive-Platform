package com.xbank.opf.party.infrastructure.adapter.in.web;

import com.xbank.opf.party.application.security.ConsentSecurityValidator;
import com.xbank.opf.party.application.service.ConsentManagementService;
import com.xbank.opf.party.domain.exception.ConsentSecurityException;
import com.xbank.opf.party.domain.model.ConsentDocument;
import com.xbank.opf.party.domain.model.ConsentStatus;
import com.xbank.opf.party.domain.model.PartyProfileDocument;
import com.xbank.opf.party.infrastructure.adapter.out.persistence.PartyDataMongoRepository;
import com.xbank.opf.party.infrastructure.adapter.out.persistence.PartyDataRepositoryAdapter;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

public class ConsentControllerTest {

    private static String sampleDpop() {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"typ\":\"dpop+jwt\",\"alg\":\"PS256\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"htm\":\"POST\"}".getBytes(StandardCharsets.UTF_8));
        return header + "." + payload + ".sig";
    }

    @Test
    public void testGenerateAndAuthoriseConsentThroughController() {
        ConsentManagementService service = Mockito.mock(ConsentManagementService.class);
        ConsentSecurityValidator validator = new ConsentSecurityValidator();
        ConsentController controller = new ConsentController(service, validator);

        Instant now = Instant.now();
        ConsentDocument created = new ConsentDocument(
                "c-101", "party-1", "tpp-alpha", Set.of("accounts:read"),
                ConsentStatus.AWAITING_AUTHORISATION, now, now.plus(30, ChronoUnit.DAYS));
        ConsentDocument authorised = new ConsentDocument(
                "c-101", "party-1", "tpp-alpha", Set.of("accounts:read"),
                ConsentStatus.AUTHORISED, now, now.plus(30, ChronoUnit.DAYS));

        Mockito.when(service.createConsent(eq("party-1"), eq("tpp-alpha"), eq(Set.of("accounts:read")), any(Instant.class)))
                .thenReturn(created);
        Mockito.when(service.authoriseConsent("c-101", "tpp-alpha", Set.of("accounts:read")))
                .thenReturn(authorised);

        Map<String, Object> createResp = controller.generateConsent(
                "tpp-alpha", sampleDpop(), Map.of("partyId", "party-1", "scopes", List.of("accounts:read")));
        assertEquals("c-101", createResp.get("consentId"));
        assertEquals("AWAITING_AUTHORISATION", createResp.get("status"));

        Map<String, Object> authResp = controller.authoriseConsent(
                "c-101", "tpp-alpha", sampleDpop(), Map.of("scopes", List.of("accounts:read")));
        assertEquals("AUTHORISED", authResp.get("status"));
    }

    @Test
    public void testAuthoriseRejectsInvalidDpopBeforeCallingService() {
        ConsentManagementService service = Mockito.mock(ConsentManagementService.class);
        ConsentController controller = new ConsentController(service, new ConsentSecurityValidator());

        assertThrows(ConsentSecurityException.class,
                () -> controller.authoriseConsent("c-101", "tpp-alpha", "bad-dpop", Map.of()));
        Mockito.verifyNoInteractions(service);
    }

    @Test
    public void testPartyDataRepositoryAdapterReturnsTypedPartyProfile() {
        PartyDataMongoRepository mongoRepo = Mockito.mock(PartyDataMongoRepository.class);
        PartyProfileDocument profile = new PartyProfileDocument(
                "p-1", "784-1990-1234567-8", "Fatima Al Mansoori", "fatima@xbank.ae", "VERIFIED", Instant.now());
        Mockito.when(mongoRepo.findByNationalId("784-1990-1234567-8")).thenReturn(Optional.of(profile));

        PartyDataRepositoryAdapter adapter = new PartyDataRepositoryAdapter(mongoRepo);
        Optional<PartyProfileDocument> found = adapter.findByNationalId("784-1990-1234567-8");

        assertTrue(found.isPresent());
        assertEquals("Fatima Al Mansoori", found.get().getFullName());
    }
}

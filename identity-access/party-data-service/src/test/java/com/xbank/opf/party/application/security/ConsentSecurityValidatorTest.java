package com.xbank.opf.party.application.security;

import com.xbank.opf.party.domain.exception.ConsentSecurityException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ConsentSecurityValidatorTest {

    private final ConsentSecurityValidator validator = new ConsentSecurityValidator();

    @Test
    public void testAcceptsValidDpopJwtHeader() {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"typ\":\"dpop+jwt\",\"alg\":\"PS256\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"htm\":\"POST\",\"htu\":\"https://api.xbank.ae/internal/sca/consent\"}".getBytes(StandardCharsets.UTF_8));
        String validDpop = header + "." + payload + ".signature-part";

        assertDoesNotThrow(() -> validator.validateDpopProof(validDpop));
    }

    @Test
    public void testRejectsMalformedOrWrongTypeDpopProof() {
        assertThrows(ConsentSecurityException.class, () -> validator.validateDpopProof(null));
        assertThrows(ConsentSecurityException.class, () -> validator.validateDpopProof("not-a-jwt"));

        String wrongTypHeader = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"typ\":\"JWT\",\"alg\":\"RS256\"}".getBytes(StandardCharsets.UTF_8));
        assertThrows(ConsentSecurityException.class,
                () -> validator.validateDpopProof(wrongTypHeader + ".payload.sig"));
    }

    @Test
    public void testScopeValidationAcceptsAllowedAndRejectsEmpty() {
        assertDoesNotThrow(() -> validator.validateRequestedScopes(Set.of("accounts:read", "party:read")));
        assertThrows(ConsentSecurityException.class, () -> validator.validateRequestedScopes(Set.of()));
    }
}

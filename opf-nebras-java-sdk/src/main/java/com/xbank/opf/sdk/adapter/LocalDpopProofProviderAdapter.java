package com.xbank.opf.sdk.adapter;

import com.xbank.opf.sdk.port.DpopProofProviderPort;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

/**
 * Default local DPoP proof provider producing a structurally valid RFC 9449 dpop+jwt token
 * for offline/sandbox usage when no HSM/JOSE signer is injected.
 */
public class LocalDpopProofProviderAdapter implements DpopProofProviderPort {

    @Override
    public String generateProof(String httpMethod, String targetUri, String clientId, String privateKeyPem) {
        String headerJson = "{\"typ\":\"dpop+jwt\",\"alg\":\"PS256\"}";
        String payloadJson = "{\"htm\":\"" + httpMethod
                + "\",\"htu\":\"" + targetUri
                + "\",\"sub\":\"" + clientId
                + "\",\"jti\":\"" + UUID.randomUUID()
                + "\",\"iat\":" + Instant.now().getEpochSecond() + "}";
        String encodedHeader = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        String mockSig = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(("local-dpop-sig-" + clientId).getBytes(StandardCharsets.UTF_8));
        return encodedHeader + "." + encodedPayload + "." + mockSig;
    }
}

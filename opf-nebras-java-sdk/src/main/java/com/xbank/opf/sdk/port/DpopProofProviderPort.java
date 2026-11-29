package com.xbank.opf.sdk.port;

/**
 * Outbound cryptographic port for generating RFC 9449 DPoP proof JWTs bound to HTTP method and target URI.
 */
public interface DpopProofProviderPort {

    String generateProof(String httpMethod, String targetUri, String clientId, String privateKeyPem);
}

package com.xbank.opf.cognitive.application.port.in;

/**
 * Inbound hexagonal use case for Open Finance AISP account retrieval.
 */
public interface FetchAccountsUseCase {

    /**
     * Fetches account data for the given user within the provided authorization context.
     *
     * @param userId              non-blank customer or PSU identifier
     * @param authorizationHeader optional Bearer authorization header from the inbound API request
     * @return account payload produced by the underlying workflow boundary
     */
    String fetchAccounts(String userId, String authorizationHeader);
}

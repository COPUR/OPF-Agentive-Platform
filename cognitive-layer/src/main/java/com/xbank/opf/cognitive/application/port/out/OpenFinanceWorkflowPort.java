package com.xbank.opf.cognitive.application.port.out;

/**
 * Outbound hexagonal port decoupling AISP account retrieval from workflow orchestration engines
 * (e.g., Temporal vs. local sandbox adapters).
 */
public interface OpenFinanceWorkflowPort {

    /**
     * Executes the account-fetch workflow for the specified user identifier.
     *
     * @param userId non-blank customer or PSU identifier
     * @return account payload resolved by the workflow adapter
     */
    String fetchAccountsForUser(String userId);
}

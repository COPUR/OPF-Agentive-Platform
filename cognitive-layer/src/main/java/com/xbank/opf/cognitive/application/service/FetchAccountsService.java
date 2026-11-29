package com.xbank.opf.cognitive.application.service;

import com.xbank.opf.cognitive.application.port.in.FetchAccountsUseCase;
import com.xbank.opf.cognitive.application.port.out.OpenFinanceWorkflowPort;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Application service implementing {@link FetchAccountsUseCase} via {@link OpenFinanceWorkflowPort}.
 */
@Service
public class FetchAccountsService implements FetchAccountsUseCase {

    private final OpenFinanceWorkflowPort workflowPort;

    public FetchAccountsService(OpenFinanceWorkflowPort workflowPort) {
        this.workflowPort = Objects.requireNonNull(workflowPort, "workflowPort must not be null");
    }

    @Override
    public String fetchAccounts(String userId, String authorizationHeader) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be blank");
        }
        if (authorizationHeader != null && !authorizationHeader.isBlank()
                && !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization header must use Bearer scheme");
        }
        return workflowPort.fetchAccountsForUser(userId.trim());
    }
}

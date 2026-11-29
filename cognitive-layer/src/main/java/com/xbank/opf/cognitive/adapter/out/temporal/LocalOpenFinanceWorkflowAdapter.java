package com.xbank.opf.cognitive.adapter.out.temporal;

import com.xbank.opf.cognitive.application.port.out.OpenFinanceWorkflowPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * Default local/sandbox adapter implementing {@link OpenFinanceWorkflowPort}
 * when no Temporal {@code WorkflowClient} bean is active in the Spring context.
 */
@Component
@ConditionalOnMissingBean(OpenFinanceWorkflowPort.class)
public class LocalOpenFinanceWorkflowAdapter implements OpenFinanceWorkflowPort {

    @Override
    public String fetchAccountsForUser(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be blank");
        }
        return "local-account-data-for-" + userId.trim();
    }
}

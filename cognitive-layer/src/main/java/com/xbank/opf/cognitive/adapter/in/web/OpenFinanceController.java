package com.xbank.opf.cognitive.adapter.in.web;

import com.xbank.opf.cognitive.adapter.out.temporal.TemporalOpenFinanceWorkflowAdapter;
import com.xbank.opf.cognitive.application.port.in.FetchAccountsUseCase;
import com.xbank.opf.cognitive.application.service.FetchAccountsService;
import io.temporal.client.WorkflowClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/open-banking/v3.1")
public class OpenFinanceController {

    private static final String DEFAULT_USER_ID = "userId-1234";

    private final FetchAccountsUseCase fetchAccountsUseCase;

    @Autowired
    public OpenFinanceController(FetchAccountsUseCase fetchAccountsUseCase) {
        this.fetchAccountsUseCase = Objects.requireNonNull(fetchAccountsUseCase, "fetchAccountsUseCase must not be null");
    }

    /**
     * Backwards-compatible constructor delegating through the hexagonal use case and Temporal adapter.
     */
    public OpenFinanceController(WorkflowClient workflowClient) {
        this(new FetchAccountsService(new TemporalOpenFinanceWorkflowAdapter(workflowClient)));
    }

    @GetMapping("/aisp/accounts")
    public Map<String, Object> getAccounts(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        String accountsPayload = fetchAccountsUseCase.fetchAccounts(DEFAULT_USER_ID, authHeader);

        return Map.of(
                "Data", Map.of("Account", accountsPayload),
                "Links", Map.of("Self", "/open-banking/v3.1/aisp/accounts"),
                "Meta", Map.of("TotalPages", 1)
        );
    }
}

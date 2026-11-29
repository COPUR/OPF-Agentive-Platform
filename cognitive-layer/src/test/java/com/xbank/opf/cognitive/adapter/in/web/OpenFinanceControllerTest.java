package com.xbank.opf.cognitive.adapter.in.web;

import com.xbank.opf.cognitive.adapter.out.temporal.OpenFinanceWorkflow;
import com.xbank.opf.cognitive.application.port.in.FetchAccountsUseCase;
import com.xbank.opf.cognitive.domain.RequirementDocument;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

public class OpenFinanceControllerTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetAccountsDelegatesToUseCase() {
        FetchAccountsUseCase useCase = Mockito.mock(FetchAccountsUseCase.class);
        Mockito.when(useCase.fetchAccounts("userId-1234", "Bearer token-xyz"))
                .thenReturn("HEXAGONAL_ACCOUNTS");

        OpenFinanceController controller = new OpenFinanceController(useCase);
        Map<String, Object> response = controller.getAccounts("Bearer token-xyz");

        assertNotNull(response);
        Map<String, Object> data = (Map<String, Object>) response.get("Data");
        assertEquals("HEXAGONAL_ACCOUNTS", data.get("Account"));
        Map<String, Object> links = (Map<String, Object>) response.get("Links");
        assertEquals("/open-banking/v3.1/aisp/accounts", links.get("Self"));
        Mockito.verify(useCase).fetchAccounts("userId-1234", "Bearer token-xyz");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testBackwardsCompatibleWorkflowClientConstructorStartsWorkflowBeforeQuery() {
        WorkflowClient mockClient = Mockito.mock(WorkflowClient.class);
        OpenFinanceWorkflow mockWorkflow = Mockito.mock(OpenFinanceWorkflow.class);

        Mockito.when(mockClient.newWorkflowStub(eq(OpenFinanceWorkflow.class), any(WorkflowOptions.class)))
                .thenReturn(mockWorkflow);
        Mockito.when(mockWorkflow.executeAgenticWorkflow(any(RequirementDocument.class)))
                .thenReturn(List.of("step-done"));
        Mockito.when(mockWorkflow.fetchAccountsIntent("userId-1234"))
                .thenReturn("MOCKED_ACCOUNTS");

        OpenFinanceController controller = new OpenFinanceController(mockClient);
        Map<String, Object> response = controller.getAccounts("Bearer token");

        assertNotNull(response);
        Map<String, Object> data = (Map<String, Object>) response.get("Data");
        assertEquals("MOCKED_ACCOUNTS", data.get("Account"));

        InOrder inOrder = Mockito.inOrder(mockWorkflow);
        inOrder.verify(mockWorkflow).executeAgenticWorkflow(any(RequirementDocument.class));
        inOrder.verify(mockWorkflow).fetchAccountsIntent("userId-1234");
    }
}

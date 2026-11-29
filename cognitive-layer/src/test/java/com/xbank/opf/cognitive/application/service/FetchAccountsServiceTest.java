package com.xbank.opf.cognitive.application.service;

import com.xbank.opf.cognitive.application.port.out.OpenFinanceWorkflowPort;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

public class FetchAccountsServiceTest {

    @Test
    public void testFetchAccountsDelegatesToWorkflowPort() {
        OpenFinanceWorkflowPort workflowPort = Mockito.mock(OpenFinanceWorkflowPort.class);
        Mockito.when(workflowPort.fetchAccountsForUser("user-42")).thenReturn("accounts-payload-42");

        FetchAccountsService service = new FetchAccountsService(workflowPort);
        String result = service.fetchAccounts(" user-42 ", "Bearer valid-jwt");

        assertEquals("accounts-payload-42", result);
        Mockito.verify(workflowPort).fetchAccountsForUser("user-42");
    }

    @Test
    public void testFetchAccountsAllowsMissingAuthorizationHeaderInSandbox() {
        OpenFinanceWorkflowPort workflowPort = Mockito.mock(OpenFinanceWorkflowPort.class);
        Mockito.when(workflowPort.fetchAccountsForUser("user-42")).thenReturn("sandbox-accounts");

        FetchAccountsService service = new FetchAccountsService(workflowPort);
        assertEquals("sandbox-accounts", service.fetchAccounts("user-42", null));
    }

    @Test
    public void testFetchAccountsRejectsBlankUserId() {
        OpenFinanceWorkflowPort workflowPort = Mockito.mock(OpenFinanceWorkflowPort.class);
        FetchAccountsService service = new FetchAccountsService(workflowPort);

        assertThrows(IllegalArgumentException.class, () -> service.fetchAccounts("   ", "Bearer jwt"));
        assertThrows(IllegalArgumentException.class, () -> service.fetchAccounts(null, "Bearer jwt"));
        Mockito.verifyNoInteractions(workflowPort);
    }

    @Test
    public void testFetchAccountsRejectsNonBearerAuthorizationHeader() {
        OpenFinanceWorkflowPort workflowPort = Mockito.mock(OpenFinanceWorkflowPort.class);
        FetchAccountsService service = new FetchAccountsService(workflowPort);

        assertThrows(IllegalArgumentException.class, () -> service.fetchAccounts("user-42", "Basic abc123"));
        Mockito.verifyNoInteractions(workflowPort);
    }
}

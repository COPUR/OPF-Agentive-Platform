package com.xbank.opf.cognitive.adapter.out.temporal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LocalOpenFinanceWorkflowAdapterTest {

    @Test
    public void testFetchAccountsForUserReturnsDeterministicLocalPayload() {
        LocalOpenFinanceWorkflowAdapter adapter = new LocalOpenFinanceWorkflowAdapter();

        String result = adapter.fetchAccountsForUser(" user-99 ");
        assertEquals("local-account-data-for-user-99", result);
    }

    @Test
    public void testFetchAccountsForUserRejectsBlankUserId() {
        LocalOpenFinanceWorkflowAdapter adapter = new LocalOpenFinanceWorkflowAdapter();

        assertThrows(IllegalArgumentException.class, () -> adapter.fetchAccountsForUser(null));
        assertThrows(IllegalArgumentException.class, () -> adapter.fetchAccountsForUser("  "));
    }
}

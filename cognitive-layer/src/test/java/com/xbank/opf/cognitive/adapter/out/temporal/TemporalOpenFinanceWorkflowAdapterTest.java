package com.xbank.opf.cognitive.adapter.out.temporal;

import com.xbank.opf.cognitive.domain.RequirementDocument;
import com.xbank.opf.cognitive.domain.StructuredTask;
import io.temporal.client.WorkflowClient;
import io.temporal.testing.TestWorkflowEnvironment;
import io.temporal.worker.Worker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TemporalOpenFinanceWorkflowAdapterTest {

    private TestWorkflowEnvironment testEnv;
    private WorkflowClient workflowClient;

    @BeforeEach
    public void setUp() {
        testEnv = TestWorkflowEnvironment.newInstance();
        Worker worker = testEnv.newWorker(TemporalOpenFinanceWorkflowAdapter.DEFAULT_TASK_QUEUE);
        worker.registerWorkflowImplementationTypes(OpenFinanceWorkflowImpl.class);
        worker.registerActivitiesImplementations(new AgentExecutionActivity() {
            @Override
            public List<StructuredTask> parseRequirements(RequirementDocument document) {
                return List.of(new StructuredTask("t1", "Fetch", "Fetch accounts", Map.of(), 1));
            }

            @Override
            public String executeIsolatedTask(StructuredTask task) {
                return "ok-" + task.taskId();
            }
        });
        workflowClient = testEnv.getWorkflowClient();
        testEnv.start();
    }

    @AfterEach
    public void tearDown() {
        testEnv.close();
    }

    @Test
    public void testFetchAccountsExecutesWorkflowThenQueriesIntent() {
        TemporalOpenFinanceWorkflowAdapter adapter = new TemporalOpenFinanceWorkflowAdapter(workflowClient);

        String result = adapter.fetchAccountsForUser("user-777");
        assertEquals("mocked-account-data-for-user-777", result);
    }

    @Test
    public void testFetchAccountsRejectsBlankUserId() {
        TemporalOpenFinanceWorkflowAdapter adapter = new TemporalOpenFinanceWorkflowAdapter(workflowClient);

        assertThrows(IllegalArgumentException.class, () -> adapter.fetchAccountsForUser(" "));
    }
}

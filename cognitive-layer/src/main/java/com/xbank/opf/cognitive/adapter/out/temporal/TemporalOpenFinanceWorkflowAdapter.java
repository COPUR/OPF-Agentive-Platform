package com.xbank.opf.cognitive.adapter.out.temporal;

import com.xbank.opf.cognitive.application.port.out.OpenFinanceWorkflowPort;
import com.xbank.opf.cognitive.domain.RequirementDocument;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

/**
 * Temporal adapter implementing {@link OpenFinanceWorkflowPort}.
 * Starts and executes the workflow before querying {@link OpenFinanceWorkflow#fetchAccountsIntent(String)}
 * so queries are never issued against an unstarted workflow execution.
 */
@Component
@ConditionalOnBean(WorkflowClient.class)
public class TemporalOpenFinanceWorkflowAdapter implements OpenFinanceWorkflowPort {

    public static final String DEFAULT_TASK_QUEUE = "OPEN_FINANCE_QUEUE";

    private final WorkflowClient workflowClient;
    private final String taskQueue;

    public TemporalOpenFinanceWorkflowAdapter(WorkflowClient workflowClient) {
        this(workflowClient, DEFAULT_TASK_QUEUE);
    }

    public TemporalOpenFinanceWorkflowAdapter(WorkflowClient workflowClient, String taskQueue) {
        this.workflowClient = Objects.requireNonNull(workflowClient, "workflowClient must not be null");
        this.taskQueue = (taskQueue == null || taskQueue.isBlank()) ? DEFAULT_TASK_QUEUE : taskQueue;
    }

    @Override
    public String fetchAccountsForUser(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be blank");
        }
        String sanitizedUserId = userId.trim();
        String workflowId = "accounts-fetch-" + UUID.randomUUID();
        OpenFinanceWorkflow workflow = workflowClient.newWorkflowStub(
                OpenFinanceWorkflow.class,
                WorkflowOptions.newBuilder()
                        .setTaskQueue(taskQueue)
                        .setWorkflowId(workflowId)
                        .build()
        );

        RequirementDocument intentDoc = new RequirementDocument(
                workflowId,
                "AISP fetch accounts for user " + sanitizedUserId,
                "open-finance-aisp"
        );
        workflow.executeAgenticWorkflow(intentDoc);
        return workflow.fetchAccountsIntent(sanitizedUserId);
    }
}

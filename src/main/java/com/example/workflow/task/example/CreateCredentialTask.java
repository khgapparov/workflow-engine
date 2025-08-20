package com.example.workflow.task.example;

import com.example.workflow.exception.AutoRetryFailureException;
import com.example.workflow.exception.SkipRetryFailureException;
import com.example.workflow.model.WorkflowContext;
import com.example.workflow.model.WorkflowData;
import com.example.workflow.task.WorkflowTask;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Example task that creates credentials with various failure scenarios.
 * Demonstrates successful execution, auto-retry, and skip scenarios.
 */
@Component
@Scope("prototype")
public class CreateCredentialTask extends WorkflowTask {

    private static final AtomicInteger executionCount = new AtomicInteger(0);
    private static final Random random = new Random();

    public CreateCredentialTask() {
        super("create-credential-task");
    }

    @Override
    public void execute(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logInfo("Starting credential creation for workflow: " + context.runId());

        // Simulate different scenarios based on execution count
        int count = executionCount.getAndIncrement();
        
        switch (count % 4) {
            case 0:
                // Successful execution
                executeSuccessScenario(context, data);
                break;
            case 1:
                // Auto-retry scenario (transient failure)
                executeAutoRetryScenario(context, data);
                break;
            case 2:
                // Skip scenario (non-transient failure)
                executeSkipScenario(context, data);
                break;
            case 3:
                // Another successful execution
                executeSuccessScenario(context, data);
                break;
        }

        getPrimitiveOperations().logInfo("Completed credential creation for workflow: " + context.runId());
    }

    private void executeSuccessScenario(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logInfo("Creating credentials successfully...");
        
        // Simulate some work
        try {
            Thread.sleep(100 + random.nextInt(200));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Store the created credential
        String credentialId = "cred-" + System.currentTimeMillis() + "-" + random.nextInt(1000);
        data.put("credentialId", credentialId);
        data.put("credentialCreatedAt", System.currentTimeMillis());

        getPrimitiveOperations().logInfo("Successfully created credential: " + credentialId);
    }

    private void executeAutoRetryScenario(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logWarning("Encountering transient issue during credential creation...");
        
        // Simulate a transient failure that should be retried
        if (random.nextDouble() < 0.7) { // 70% chance of failure to demonstrate retry
            getPrimitiveOperations().logWarning("Transient network issue - credential service temporarily unavailable");
            throw new AutoRetryFailureException("Credential service temporarily unavailable - will retry");
        }

        // If we get here, the retry succeeded
        executeSuccessScenario(context, data);
    }

    private void executeSkipScenario(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logWarning("Encountering non-transient issue during credential creation...");
        
        // Simulate a non-transient failure that should skip the task
        if (random.nextDouble() < 0.8) { // 80% chance of failure to demonstrate skip
            getPrimitiveOperations().logError("Credential creation failed due to invalid parameters - skipping task");
            throw new SkipRetryFailureException("Invalid credential parameters - cannot proceed with creation");
        }

        // If we get here, the task should proceed (rare case)
        executeSuccessScenario(context, data);
    }

    /**
     * Reset the execution counter for testing purposes.
     */
    public static void resetExecutionCount() {
        executionCount.set(0);
    }
}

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
 * Example task that creates documents with various failure scenarios.
 * Demonstrates successful execution, auto-retry, and skip scenarios.
 */
@Component
@Scope("prototype")
public class CreateDocumentTask extends WorkflowTask {

    private static final AtomicInteger executionCount = new AtomicInteger(0);
    private static final Random random = new Random();

    public CreateDocumentTask() {
        super("create-document-task");
    }

    @Override
    public void execute(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logInfo("Starting document creation for workflow: " + context.runId());

        // Check if we have required device information
        if (!data.containsKey("deviceId")) {
            getPrimitiveOperations().logWarning("No device information available - document creation may proceed with default values");
            // Continue anyway, as document creation might not strictly require a device
        }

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

        getPrimitiveOperations().logInfo("Completed document creation for workflow: " + context.runId());
    }

    private void executeSuccessScenario(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logInfo("Creating document successfully...");
        
        // Simulate some work
        try {
            Thread.sleep(200 + random.nextInt(300));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Create document, optionally linking to device if available
        String documentId = "doc-" + System.currentTimeMillis() + "-" + random.nextInt(1000);
        String documentType = "configuration";
        
        data.put("documentId", documentId);
        data.put("documentType", documentType);
        data.put("documentCreatedAt", System.currentTimeMillis());

        if (data.containsKey("deviceId")) {
            String deviceId = (String) data.get("deviceId");
            data.put("documentForDevice", deviceId);
            getPrimitiveOperations().logInfo("Successfully created document: " + documentId + " for device: " + deviceId);
        } else {
            getPrimitiveOperations().logInfo("Successfully created standalone document: " + documentId);
        }
    }

    private void executeAutoRetryScenario(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logWarning("Encountering transient issue during document creation...");
        
        // Simulate a transient failure that should be retried
        if (random.nextDouble() < 0.5) { // 50% chance of failure to demonstrate retry
            getPrimitiveOperations().logWarning("Document storage service temporarily unavailable - will retry");
            throw new AutoRetryFailureException("Document storage service unavailable - will retry");
        }

        // If we get here, the retry succeeded
        executeSuccessScenario(context, data);
    }

    private void executeSkipScenario(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logWarning("Encountering non-transient issue during document creation...");
        
        // Simulate a non-transient failure that should skip the task
        if (random.nextDouble() < 0.7) { // 70% chance of failure to demonstrate skip
            getPrimitiveOperations().logError("Document template not found - skipping document creation");
            throw new SkipRetryFailureException("Required document template not available - cannot create document");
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

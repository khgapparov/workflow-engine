package com.example.workflow.task.example;

import com.example.workflow.exception.AutoRetryFailureException;
import com.example.workflow.exception.ManualRetryFailureException;
import com.example.workflow.model.WorkflowContext;
import com.example.workflow.model.WorkflowData;
import com.example.workflow.task.WorkflowTask;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Example task that creates devices with various failure scenarios.
 * Demonstrates successful execution, auto-retry, and manual retry scenarios.
 */
@Component
@Scope("prototype")
public class CreateDeviceTask extends WorkflowTask {

    private static final AtomicInteger executionCount = new AtomicInteger(0);
    private static final Random random = new Random();

    public CreateDeviceTask() {
        super("create-device-task");
    }

    @Override
    public void execute(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logInfo("Starting device creation for workflow: " + context.runId());

        // Check if we have required credentials
        if (!data.containsKey("credentialId")) {
            getPrimitiveOperations().logError("Cannot create device without credentials - manual intervention required");
            throw new ManualRetryFailureException("Missing credentials for device creation - manual intervention required");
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
                // Manual retry scenario (critical failure)
                executeManualRetryScenario(context, data);
                break;
            case 3:
                // Another successful execution
                executeSuccessScenario(context, data);
                break;
        }

        getPrimitiveOperations().logInfo("Completed device creation for workflow: " + context.runId());
    }

    private void executeSuccessScenario(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logInfo("Creating device successfully...");
        
        // Simulate some work
        try {
            Thread.sleep(150 + random.nextInt(250));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Create device using credentials
        String credentialId = (String) data.get("credentialId");
        String deviceId = "device-" + System.currentTimeMillis() + "-" + random.nextInt(1000);
        
        data.put("deviceId", deviceId);
        data.put("deviceCreatedAt", System.currentTimeMillis());
        data.put("deviceCredential", credentialId);

        getPrimitiveOperations().logInfo("Successfully created device: " + deviceId + " using credential: " + credentialId);
    }

    private void executeAutoRetryScenario(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logWarning("Encountering transient issue during device creation...");
        
        // Simulate a transient failure that should be retried
        if (random.nextDouble() < 0.6) { // 60% chance of failure to demonstrate retry
            getPrimitiveOperations().logWarning("Device provisioning service temporarily overloaded - will retry");
            throw new AutoRetryFailureException("Device provisioning service overloaded - will retry");
        }

        // If we get here, the retry succeeded
        executeSuccessScenario(context, data);
    }

    private void executeManualRetryScenario(WorkflowContext context, WorkflowData data) {
        getPrimitiveOperations().logWarning("Encountering critical issue during device creation...");
        
        // Simulate a critical failure that requires manual intervention
        if (random.nextDouble() < 0.9) { // 90% chance of failure to demonstrate manual retry
            getPrimitiveOperations().logError("Device hardware configuration invalid - manual intervention required");
            throw new ManualRetryFailureException("Invalid device hardware configuration - manual review required");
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

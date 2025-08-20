package com.example.workflow.runner;

import com.example.workflow.model.WorkflowData;
import com.example.workflow.model.WorkflowExecutionResult;
import com.example.workflow.service.WorkflowExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * CommandLineRunner that demonstrates the workflow execution engine.
 * Submits multiple workflow instances and demonstrates different scenarios:
 * - Successful execution
 * - Auto-retry scenarios
 * - Task skipping scenarios
 * - Manual retry (paused workflow) scenarios
 */
@Component
public class WorkflowDemoRunner implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(WorkflowDemoRunner.class);

    private final WorkflowExecutor workflowExecutor;

    public WorkflowDemoRunner(WorkflowExecutor workflowExecutor) {
        this.workflowExecutor = workflowExecutor;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("Starting Workflow Demo Runner...");

        // Demonstrate successful execution
        demonstrateSuccessfulWorkflow();

        // Demonstrate auto-retry scenario
        demonstrateAutoRetryWorkflow();

        // Demonstrate skip scenario
        demonstrateSkipWorkflow();

        // Demonstrate manual retry (paused) scenario
        demonstrateManualRetryWorkflow();

        // Wait for all workflows to complete or reach terminal state
        waitForWorkflowsCompletion();

        logger.info("Workflow Demo Runner completed.");
    }

    /**
     * Demonstrates a successful workflow execution.
     */
    private void demonstrateSuccessfulWorkflow() {
        logger.info("=== Demonstrating Successful Workflow Execution ===");
        
        String runId = workflowExecutor.submitWorkflow("device-document-creation-workflow");
        logger.info("Submitted successful workflow with runId: {}", runId);
        
        // Set success scenario flags in the workflow data
        WorkflowData data = workflowExecutor.getStateManagement().getData(runId);
        if (data != null) {
            data.put("credentialSuccess", true);
            data.put("deviceSuccess", true);
            data.put("documentSuccess", true);
            workflowExecutor.getStateManagement().saveData(runId, data);
        }
    }

    /**
     * Demonstrates auto-retry scenario where tasks fail transiently but eventually succeed.
     */
    private void demonstrateAutoRetryWorkflow() {
        logger.info("=== Demonstrating Auto-Retry Workflow Execution ===");
        
        String runId = workflowExecutor.submitWorkflow("device-document-creation-workflow");
        logger.info("Submitted auto-retry workflow with runId: {}", runId);
        
        // Set auto-retry scenario flags
        WorkflowData data = workflowExecutor.getStateManagement().getData(runId);
        if (data != null) {
            data.put("credentialAutoRetry", true);
            data.put("deviceAutoRetry", true);
            data.put("documentAutoRetry", true);
            workflowExecutor.getStateManagement().saveData(runId, data);
        }
    }

    /**
     * Demonstrates skip scenario where tasks should be skipped due to non-transient errors.
     */
    private void demonstrateSkipWorkflow() {
        logger.info("=== Demonstrating Skip Workflow Execution ===");
        
        String runId = workflowExecutor.submitWorkflow("device-document-creation-workflow");
        logger.info("Submitted skip workflow with runId: {}", runId);
        
        // Set skip scenario flags
        WorkflowData data = workflowExecutor.getStateManagement().getData(runId);
        if (data != null) {
            data.put("credentialSkip", true);
            data.put("deviceSkip", true);
            data.put("documentSkip", true);
            workflowExecutor.getStateManagement().saveData(runId, data);
        }
    }

    /**
     * Demonstrates manual retry scenario where critical errors pause the workflow.
     */
    private void demonstrateManualRetryWorkflow() {
        logger.info("=== Demonstrating Manual Retry (Paused) Workflow Execution ===");
        
        String runId = workflowExecutor.submitWorkflow("device-document-creation-workflow");
        logger.info("Submitted manual retry workflow with runId: {}", runId);
        
        // Set manual retry scenario flags
        WorkflowData data = workflowExecutor.getStateManagement().getData(runId);
        if (data != null) {
            data.put("credentialManualRetry", true);
            data.put("deviceManualRetry", true);
            data.put("documentManualRetry", true);
            workflowExecutor.getStateManagement().saveData(runId, data);
        }
    }

    /**
     * Waits for all submitted workflows to reach terminal or paused state.
     */
    private void waitForWorkflowsCompletion() {
        logger.info("Waiting for workflows to complete...");
        
        int maxWaitTime = 120; // 2 minutes max wait
        int checkInterval = 2; // Check every 2 seconds
        
        for (int i = 0; i < maxWaitTime / checkInterval; i++) {
            try {
                TimeUnit.SECONDS.sleep(checkInterval);
                
                // Check if all workflows are in terminal or paused state
                boolean allCompleted = checkAllWorkflowsCompleted();
                
                if (allCompleted) {
                    logger.info("All workflows have reached terminal or paused state.");
                    break;
                }
                
                if (i % 5 == 0) { // Log progress every 10 seconds
                    logger.info("Still waiting for workflows to complete... ({} seconds elapsed)", i * checkInterval);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Workflow waiting was interrupted");
                break;
            }
        }
        
        // Log final results
        logFinalWorkflowResults();
    }

    /**
     * Checks if all submitted workflows have reached terminal or paused state.
     */
    private boolean checkAllWorkflowsCompleted() {
        // In a real implementation, we would track all submitted runIds
        // For this demo, we'll assume the executor handles this internally
        return false; // Simplified implementation
    }

    /**
     * Logs the final results of all workflow executions.
     */
    private void logFinalWorkflowResults() {
        logger.info("=== Final Workflow Execution Results ===");
        
        // In a real implementation, we would retrieve and log results for all runIds
        // For this demo, we'll just log a summary message
        logger.info("Workflow execution completed. Check logs for detailed execution results.");
        logger.info("Expected outcomes:");
        logger.info("- Successful workflow: COMPLETED status");
        logger.info("- Auto-retry workflow: COMPLETED status (after retries)");
        logger.info("- Skip workflow: COMPLETED status (with skipped tasks)");
        logger.info("- Manual retry workflow: PAUSED status (requires manual intervention)");
    }
}

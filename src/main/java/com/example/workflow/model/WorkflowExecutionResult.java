package com.example.workflow.model;

/**
 * Record representing the final outcome of a workflow execution.
 */
public record WorkflowExecutionResult(
        String runId,
        WorkflowStatus finalStatus,
        String errorMessage,
        WorkflowContext finalContext
) {

    /**
     * Creates a successful execution result.
     *
     * @param runId the execution run ID
     * @param finalContext the final context
     * @return a successful execution result
     */
    public static WorkflowExecutionResult success(String runId, WorkflowContext finalContext) {
        return new WorkflowExecutionResult(
                runId,
                WorkflowStatus.COMPLETED,
                null,
                finalContext
        );
    }

    /**
     * Creates a failed execution result.
     *
     * @param runId the execution run ID
     * @param errorMessage the error message
     * @param finalContext the final context
     * @return a failed execution result
     */
    public static WorkflowExecutionResult failure(String runId, String errorMessage, WorkflowContext finalContext) {
        return new WorkflowExecutionResult(
                runId,
                WorkflowStatus.FAILED,
                errorMessage,
                finalContext
        );
    }

    /**
     * Creates a paused execution result.
     *
     * @param runId the execution run ID
     * @param errorMessage the error message
     * @param finalContext the final context
     * @return a paused execution result
     */
    public static WorkflowExecutionResult paused(String runId, String errorMessage, WorkflowContext finalContext) {
        return new WorkflowExecutionResult(
                runId,
                WorkflowStatus.PAUSED,
                errorMessage,
                finalContext
        );
    }

    /**
     * Creates an execution result from a workflow context.
     *
     * @param context the workflow context
     * @return an execution result based on the context
     */
    public static WorkflowExecutionResult fromContext(WorkflowContext context) {
        return new WorkflowExecutionResult(
                context.runId(),
                context.status(),
                context.errorMessage(),
                context
        );
    }

    /**
     * Checks if the execution was successful.
     *
     * @return true if the execution completed successfully, false otherwise
     */
    public boolean isSuccess() {
        return finalStatus == WorkflowStatus.COMPLETED;
    }

    /**
     * Checks if the execution failed.
     *
     * @return true if the execution failed, false otherwise
     */
    public boolean isFailure() {
        return finalStatus == WorkflowStatus.FAILED;
    }

    /**
     * Checks if the execution was paused.
     *
     * @return true if the execution was paused, false otherwise
     */
    public boolean isPaused() {
        return finalStatus == WorkflowStatus.PAUSED;
    }
}

package com.example.workflow.exception;

/**
 * Exception for errors where the task should be skipped rather than retried.
 * This exception indicates that the task failed due to a non-transient condition
 * that won't be resolved by retrying, and the workflow should continue with the next task.
 */
public class SkipRetryFailureException extends WorkflowTaskFailureException {

    /**
     * Constructs a new skip-retry failure exception with the specified detail message.
     *
     * @param message the detail message
     */
    public SkipRetryFailureException(String message) {
        super(message);
    }

    /**
     * Constructs a new skip-retry failure exception with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public SkipRetryFailureException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new skip-retry failure exception with the specified cause.
     *
     * @param cause the cause of the exception
     */
    public SkipRetryFailureException(Throwable cause) {
        super(cause);
    }
}

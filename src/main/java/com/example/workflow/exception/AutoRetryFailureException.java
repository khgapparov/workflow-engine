package com.example.workflow.exception;

/**
 * Exception for transient errors that should trigger automatic retries.
 * This exception indicates that the task failed due to a temporary condition
 * and should be retried with exponential backoff.
 */
public class AutoRetryFailureException extends WorkflowTaskFailureException {

    /**
     * Constructs a new auto-retry failure exception with the specified detail message.
     *
     * @param message the detail message
     */
    public AutoRetryFailureException(String message) {
        super(message);
    }

    /**
     * Constructs a new auto-retry failure exception with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public AutoRetryFailureException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new auto-retry failure exception with the specified cause.
     *
     * @param cause the cause of the exception
     */
    public AutoRetryFailureException(Throwable cause) {
        super(cause);
    }
}

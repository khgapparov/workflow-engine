package com.example.workflow.exception;

/**
 * Exception for critical errors that should pause the workflow for manual intervention.
 * This exception indicates that the task failed due to a critical condition that requires
 * human intervention before the workflow can continue.
 */
public class ManualRetryFailureException extends WorkflowTaskFailureException {

    /**
     * Constructs a new manual-retry failure exception with the specified detail message.
     *
     * @param message the detail message
     */
    public ManualRetryFailureException(String message) {
        super(message);
    }

    /**
     * Constructs a new manual-retry failure exception with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public ManualRetryFailureException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new manual-retry failure exception with the specified cause.
     *
     * @param cause the cause of the exception
     */
    public ManualRetryFailureException(Throwable cause) {
        super(cause);
    }
}

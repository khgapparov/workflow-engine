package com.example.workflow.operation;

/**
 * Interface defining fundamental internal operations for workflow tasks.
 * These operations provide basic functionality that tasks can use.
 */
public interface PrimitiveOperations {

    /**
     * Logs an informational message.
     *
     * @param message the message to log
     */
    void logInfo(String message);

    /**
     * Logs a warning message.
     *
     * @param message the warning message to log
     */
    void logWarning(String message);

    /**
     * Logs an error message.
     *
     * @param message the error message to log
     */
    void logError(String message);

    /**
     * Logs a debug message.
     *
     * @param message the debug message to log
     */
    void logDebug(String message);

    /**
     * Gets the current timestamp in milliseconds.
     *
     * @return the current timestamp
     */
    long getCurrentTimestamp();

    /**
     * Sleeps for the specified number of milliseconds.
     *
     * @param millis the number of milliseconds to sleep
     * @throws InterruptedException if the sleep is interrupted
     */
    void sleep(long millis) throws InterruptedException;

    /**
     * Generates a random UUID.
     *
     * @return a random UUID string
     */
    String generateRandomId();

    /**
     * Validates that a condition is true.
     *
     * @param condition the condition to validate
     * @param message   the error message if validation fails
     * @throws IllegalArgumentException if the condition is false
     */
    void validate(boolean condition, String message);
}

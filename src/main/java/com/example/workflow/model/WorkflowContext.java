package com.example.workflow.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable record representing workflow execution metadata.
 * Contains information about the current state of workflow execution.
 */
public record WorkflowContext(
        String runId,
        String workflowDefinitionId,
        WorkflowStatus status,
        int currentStageIndex,
        int currentTaskIndex,
        Instant startTime,
        Instant endTime,
        String errorMessage,
        String lastAttemptedTask
) {

    /**
     * Factory method to create a new workflow execution context.
     *
     * @param workflowDefinitionId the ID of the workflow definition
     * @return a new WorkflowContext with initial state
     */
    public static WorkflowContext newExecution(String workflowDefinitionId) {
        return new WorkflowContext(
                UUID.randomUUID().toString(),
                workflowDefinitionId,
                WorkflowStatus.PENDING,
                -1,
                -1,
                null,
                null,
                null,
                null
        );
    }

    /**
     * Creates a new context with updated status.
     *
     * @param newStatus the new status
     * @return a new WorkflowContext with updated status
     */
    public WorkflowContext withStatus(WorkflowStatus newStatus) {
        return new WorkflowContext(
                runId,
                workflowDefinitionId,
                newStatus,
                currentStageIndex,
                currentTaskIndex,
                startTime,
                endTime,
                errorMessage,
                lastAttemptedTask
        );
    }

    /**
     * Creates a new context with updated stage and task indices.
     *
     * @param newStageIndex the new stage index
     * @param newTaskIndex the new task index
     * @return a new WorkflowContext with updated indices
     */
    public WorkflowContext withIndices(int newStageIndex, int newTaskIndex) {
        return new WorkflowContext(
                runId,
                workflowDefinitionId,
                status,
                newStageIndex,
                newTaskIndex,
                startTime,
                endTime,
                errorMessage,
                lastAttemptedTask
        );
    }

    /**
     * Creates a new context with updated error message.
     *
     * @param newErrorMessage the new error message
     * @return a new WorkflowContext with updated error message
     */
    public WorkflowContext withErrorMessage(String newErrorMessage) {
        return new WorkflowContext(
                runId,
                workflowDefinitionId,
                status,
                currentStageIndex,
                currentTaskIndex,
                startTime,
                endTime,
                newErrorMessage,
                lastAttemptedTask
        );
    }

    /**
     * Creates a new context with updated start time.
     *
     * @param newStartTime the new start time
     * @return a new WorkflowContext with updated start time
     */
    public WorkflowContext withStartTime(Instant newStartTime) {
        return new WorkflowContext(
                runId,
                workflowDefinitionId,
                status,
                currentStageIndex,
                currentTaskIndex,
                newStartTime,
                endTime,
                errorMessage,
                lastAttemptedTask
        );
    }

    /**
     * Creates a new context with updated end time.
     *
     * @param newEndTime the new end time
     * @return a new WorkflowContext with updated end time
     */
    public WorkflowContext withEndTime(Instant newEndTime) {
        return new WorkflowContext(
                runId,
                workflowDefinitionId,
                status,
                currentStageIndex,
                currentTaskIndex,
                startTime,
                newEndTime,
                errorMessage,
                lastAttemptedTask
        );
    }

    /**
     * Creates a new context with updated current task index.
     *
     * @param newTaskIndex the new task index
     * @return a new WorkflowContext with updated task index
     */
    public WorkflowContext withCurrentTaskIndex(int newTaskIndex) {
        return new WorkflowContext(
                runId,
                workflowDefinitionId,
                status,
                currentStageIndex,
                newTaskIndex,
                startTime,
                endTime,
                errorMessage,
                lastAttemptedTask
        );
    }

    /**
     * Creates a new context with updated last attempted task.
     *
     * @param newLastAttemptedTask the new last attempted task name
     * @return a new WorkflowContext with updated last attempted task
     */
    public WorkflowContext withLastAttemptedTask(String newLastAttemptedTask) {
        return new WorkflowContext(
                runId,
                workflowDefinitionId,
                status,
                currentStageIndex,
                currentTaskIndex,
                startTime,
                endTime,
                errorMessage,
                newLastAttemptedTask
        );
    }
}

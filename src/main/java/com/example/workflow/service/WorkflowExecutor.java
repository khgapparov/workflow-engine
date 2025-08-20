package com.example.workflow.service;

import com.example.workflow.exception.AutoRetryFailureException;
import com.example.workflow.exception.ManualRetryFailureException;
import com.example.workflow.exception.SkipRetryFailureException;
import com.example.workflow.exception.WorkflowTaskFailureException;
import com.example.workflow.model.*;
import com.example.workflow.operation.PrimitiveOperations;
import com.example.workflow.operation.ServiceOperations;
import com.example.workflow.queue.InMemoryWorkflowQueue;
import com.example.workflow.state.InMemoryStateManagement;
import com.example.workflow.task.WorkflowTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Core orchestration service for executing workflows asynchronously.
 * Manages thread pools, scheduled polling, and retry logic.
 */
@Service
public class WorkflowExecutor {

    private final InMemoryStateManagement stateManagement;
    private final InMemoryWorkflowQueue workflowQueue;
    private final PrimitiveOperations primitiveOperations;
    private final ServiceOperations serviceOperations;
    private final WorkflowRegistry workflowRegistry;

    private ThreadPoolExecutor taskExecutor;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    @Value("${workflow.executor.threadPool.coreSize:5}")
    private int corePoolSize;

    @Value("${workflow.executor.threadPool.maxSize:10}")
    private int maxPoolSize;

    @Value("${workflow.executor.threadPool.keepAliveSeconds:60}")
    private long keepAliveSeconds;

    @Value("${workflow.executor.queue.pollIntervalMs:1000}")
    private long pollIntervalMs;

    @Value("${workflow.executor.retry.maxAttempts:3}")
    private int maxRetryAttempts;

    @Value("${workflow.executor.retry.initialDelayMs:1000}")
    private long initialRetryDelayMs;

    @Value("${workflow.executor.retry.backoffMultiplier:2.0}")
    private double backoffMultiplier;

    @Autowired
    public WorkflowExecutor(InMemoryStateManagement stateManagement,
                           InMemoryWorkflowQueue workflowQueue,
                           PrimitiveOperations primitiveOperations,
                           ServiceOperations serviceOperations,
                           WorkflowRegistry workflowRegistry) {
        this.stateManagement = stateManagement;
        this.workflowQueue = workflowQueue;
        this.primitiveOperations = primitiveOperations;
        this.serviceOperations = serviceOperations;
        this.workflowRegistry = workflowRegistry;
    }

    @PostConstruct
    public void initialize() {
        this.taskExecutor = new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                keepAliveSeconds,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(),
                new WorkflowThreadFactory(),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );

        startScheduledPolling();
    }

    /**
     * Submits a workflow for execution and returns a run ID.
     *
     * @param workflow the workflow to execute
     * @return the unique run ID for this execution
     */
    public String submitWorkflow(Workflow workflow) {
        String runId = UUID.randomUUID().toString();
        WorkflowContext initialContext = WorkflowContext.newExecution(workflow.getId());
        WorkflowData initialData = new WorkflowData();

        stateManagement.saveContext(initialContext);
        stateManagement.saveData(runId, initialData);
        workflowQueue.enqueue(runId);

        primitiveOperations.logInfo("Submitted workflow " + workflow.getId() + " with run ID: " + runId);
        return runId;
    }

    /**
     * Submits a workflow by ID for execution and returns a run ID.
     *
     * @param workflowId the ID of the workflow to execute
     * @return the unique run ID for this execution
     * @throws IllegalArgumentException if the workflow is not found
     */
    public String submitWorkflow(String workflowId) {
        Workflow workflow = getWorkflowDefinition(workflowId);
        return submitWorkflow(workflow);
    }

    /**
     * Gets the state management component for direct data manipulation.
     * This is useful for setting up test scenarios before workflow execution.
     *
     * @return the state management component
     */
    public InMemoryStateManagement getStateManagement() {
        return stateManagement;
    }

    /**
     * Gets the execution result for a workflow run.
     *
     * @param runId the run ID to get results for
     * @return the execution result, or empty if not found or still running
     */
    public Optional<WorkflowExecutionResult> getWorkflowResult(String runId) {
        WorkflowContext context = stateManagement.getContext(runId);
        if (context == null) {
            return Optional.empty();
        }

        if (!context.status().isTerminal()) {
            return Optional.empty();
        }

        return Optional.of(WorkflowExecutionResult.fromContext(context));
    }

    /**
     * Starts the scheduled polling of the workflow queue.
     */
    private void startScheduledPolling() {
        scheduler.scheduleWithFixedDelay(this::processQueuedWorkflows,
                pollIntervalMs, pollIntervalMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Processes workflows from the queue.
     */
    private void processQueuedWorkflows() {
        if (!workflowQueue.isProcessingEnabled()) {
            return;
        }

        String runId;
        while ((runId = workflowQueue.dequeue()) != null) {
            final String currentRunId = runId;
            taskExecutor.submit(() -> executeWorkflow(currentRunId));
        }
    }

    /**
     * Executes a workflow for the given run ID.
     *
     * @param runId the workflow run ID to execute
     */
    private void executeWorkflow(String runId) {
        WorkflowContext context = stateManagement.getContext(runId);
        WorkflowData data = stateManagement.getData(runId);

        if (context == null || data == null) {
            primitiveOperations.logError("Workflow state not found for run ID: " + runId);
            return;
        }

        if (context.status().isTerminal()) {
            primitiveOperations.logInfo("Workflow already in terminal state for run ID: " + runId);
            return;
        }

        try {
            Workflow workflow = getWorkflowDefinition(context.workflowDefinitionId());
            executeNextTask(runId, context, data, workflow);
        } catch (Exception e) {
            primitiveOperations.logError("Unexpected error executing workflow " + runId + ": " + e.getMessage());
            WorkflowContext failedContext = context.withStatus(WorkflowStatus.FAILED)
                    .withErrorMessage("Unexpected execution error: " + e.getMessage())
                    .withEndTime(Instant.now());
            stateManagement.saveContext(failedContext);
        }
    }

    /**
     * Executes the next task in the workflow.
     */
    private void executeNextTask(String runId, WorkflowContext context, WorkflowData data, Workflow workflow) {
        if (context.currentTaskIndex() >= workflow.getTotalTaskCount()) {
            completeWorkflow(runId, context);
            return;
        }

        WorkflowTask task = workflow.getTaskByGlobalIndex(context.currentTaskIndex());
        final WorkflowContext initialContext = context.withStatus(WorkflowStatus.RUNNING);

        try {
            // Inject operations into the task
            task.setPrimitiveOperations(primitiveOperations);
            task.setServiceOperations(serviceOperations);

            // Execute with retry decorator
            executeWithRetry(() -> {
                try {
                    task.execute(initialContext, data);
                    return null;
                } catch (Exception e) {
                    throw new RuntimeException("Task execution failed", e);
                }
            }, task.getName());

            // Task completed successfully
            WorkflowContext nextContext = initialContext
                    .withCurrentTaskIndex(context.currentTaskIndex() + 1)
                    .withLastAttemptedTask(task.getName());

            stateManagement.saveContext(nextContext);
            stateManagement.saveData(runId, data);

            // Continue with next task
            workflowQueue.enqueue(runId);

        } catch (SkipRetryFailureException e) {
            // Skip this task and continue
            primitiveOperations.logWarning("Skipping task " + task.getName() + " due to: " + e.getMessage());
            WorkflowContext skipContext = initialContext
                    .withCurrentTaskIndex(context.currentTaskIndex() + 1)
                    .withLastAttemptedTask(task.getName());
            stateManagement.saveContext(skipContext);
            workflowQueue.enqueue(runId);

        } catch (ManualRetryFailureException e) {
            // Pause workflow for manual intervention
            primitiveOperations.logError("Pausing workflow due to manual retry required: " + e.getMessage());
            WorkflowContext pausedContext = initialContext
                    .withStatus(WorkflowStatus.PAUSED)
                    .withErrorMessage(e.getMessage())
                    .withLastAttemptedTask(task.getName());
            stateManagement.saveContext(pausedContext);

        } catch (Exception e) {
            // Unexpected error - fail the workflow
            primitiveOperations.logError("Workflow failed due to unexpected error: " + e.getMessage());
            WorkflowContext failedContext = initialContext
                    .withStatus(WorkflowStatus.FAILED)
                    .withErrorMessage(e.getMessage())
                    .withEndTime(Instant.now())
                    .withLastAttemptedTask(task.getName());
            stateManagement.saveContext(failedContext);
        }
    }

    /**
     * Decorator pattern for executing tasks with retry logic.
     */
    private <T> T executeWithRetry(Supplier<T> task, String taskName) {
        AtomicInteger attempt = new AtomicInteger(1);
        long delay = initialRetryDelayMs;

        while (true) {
            try {
                return task.get();
            } catch (AutoRetryFailureException e) {
                int currentAttempt = attempt.getAndIncrement();
                if (currentAttempt > maxRetryAttempts) {
                    primitiveOperations.logError("Task " + taskName + " failed after " + maxRetryAttempts + " attempts");
                    throw new RuntimeException("Max retry attempts exceeded for task: " + taskName, e);
                }

                primitiveOperations.logWarning("Retrying task " + taskName + " (attempt " + currentAttempt + "/" + maxRetryAttempts + ") after delay: " + delay + "ms");
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Retry interrupted for task: " + taskName, ie);
                }

                delay = (long) (delay * backoffMultiplier);
            }
        }
    }

    /**
     * Completes the workflow execution.
     */
    private void completeWorkflow(String runId, WorkflowContext context) {
        WorkflowContext completedContext = context
                .withStatus(WorkflowStatus.COMPLETED)
                .withEndTime(Instant.now());
        stateManagement.saveContext(completedContext);
        primitiveOperations.logInfo("Workflow completed successfully: " + runId);
    }

    /**
     * Retrieves workflow definition by ID.
     */
    private Workflow getWorkflowDefinition(String workflowId) {
        return workflowRegistry.getWorkflow(workflowId)
                .orElseThrow(() -> new IllegalArgumentException("Workflow not found: " + workflowId));
    }

    /**
     * Custom thread factory for workflow execution threads.
     */
    private static class WorkflowThreadFactory implements ThreadFactory {
        private final AtomicInteger threadNumber = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r, "workflow-executor-" + threadNumber.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        }
    }

    /**
     * Shuts down the executor services gracefully.
     */
    public void shutdown() {
        primitiveOperations.logInfo("Shutting down workflow executor");
        scheduler.shutdown();
        taskExecutor.shutdown();
        try {
            if (!taskExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                taskExecutor.shutdownNow();
            }
            if (!scheduler.awaitTermination(30, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            taskExecutor.shutdownNow();
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}

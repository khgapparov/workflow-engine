package com.example.workflow.task;

import com.example.workflow.model.WorkflowContext;
import com.example.workflow.model.WorkflowData;
import com.example.workflow.operation.PrimitiveOperations;
import com.example.workflow.operation.ServiceOperations;

/**
 * Abstract base class for all workflow tasks.
 * Defines the contract for task execution and provides dependency injection support.
 */
public abstract class WorkflowTask {

    protected PrimitiveOperations primitiveOperations;
    protected ServiceOperations serviceOperations;
    protected String name;

    /**
     * Constructs a new workflow task with the specified name.
     *
     * @param name the unique name of the task
     */
    protected WorkflowTask(String name) {
        this.name = name;
    }

    /**
     * Gets the unique name of this task.
     *
     * @return the task name
     */
    public String getName() {
        return name;
    }

    /**
     * Injects primitive operations into this task.
     *
     * @param primitiveOperations the primitive operations to inject
     */
    public void setPrimitiveOperations(PrimitiveOperations primitiveOperations) {
        this.primitiveOperations = primitiveOperations;
    }

    /**
     * Injects service operations into this task.
     *
     * @param serviceOperations the service operations to inject
     */
    public void setServiceOperations(ServiceOperations serviceOperations) {
        this.serviceOperations = serviceOperations;
    }

    /**
     * Executes the task with the provided context and data.
     * This method must be implemented by concrete task implementations.
     *
     * @param context the workflow execution context
     * @param data    the shared workflow data
     * @throws Exception if the task execution fails
     */
    public abstract void execute(WorkflowContext context, WorkflowData data) throws Exception;

    /**
     * Validates that the task has all required dependencies injected.
     *
     * @throws IllegalStateException if required dependencies are not injected
     */
    protected void validateDependencies() {
        if (primitiveOperations == null) {
            throw new IllegalStateException("PrimitiveOperations not injected into task: " + name);
        }
        if (serviceOperations == null) {
            throw new IllegalStateException("ServiceOperations not injected into task: " + name);
        }
    }

    /**
     * Gets the primitive operations instance.
     *
     * @return the primitive operations
     */
    protected PrimitiveOperations getPrimitiveOperations() {
        return primitiveOperations;
    }

    /**
     * Gets the service operations instance.
     *
     * @return the service operations
     */
    protected ServiceOperations getServiceOperations() {
        return serviceOperations;
    }

    @Override
    public String toString() {
        return "WorkflowTask{" +
                "name='" + name + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkflowTask that = (WorkflowTask) o;
        return name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}

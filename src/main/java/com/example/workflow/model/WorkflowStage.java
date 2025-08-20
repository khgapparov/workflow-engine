package com.example.workflow.model;

import com.example.workflow.task.WorkflowTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a stage in a workflow containing an ordered list of tasks.
 */
public class WorkflowStage {
    private final String name;
    private final List<WorkflowTask> tasks;

    /**
     * Constructs a new workflow stage with the specified name.
     *
     * @param name the name of the stage
     */
    public WorkflowStage(String name) {
        this.name = name;
        this.tasks = new ArrayList<>();
    }

    /**
     * Constructs a new workflow stage with the specified name and tasks.
     *
     * @param name  the name of the stage
     * @param tasks the list of tasks in this stage
     */
    public WorkflowStage(String name, List<WorkflowTask> tasks) {
        this.name = name;
        this.tasks = new ArrayList<>(tasks);
    }

    /**
     * Gets the name of this stage.
     *
     * @return the stage name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets an unmodifiable view of the tasks in this stage.
     *
     * @return the list of tasks
     */
    public List<WorkflowTask> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    /**
     * Adds a task to this stage.
     *
     * @param task the task to add
     * @return this stage for method chaining
     */
    public WorkflowStage addTask(WorkflowTask task) {
        tasks.add(task);
        return this;
    }

    /**
     * Adds multiple tasks to this stage.
     *
     * @param tasksToAdd the tasks to add
     * @return this stage for method chaining
     */
    public WorkflowStage addTasks(List<WorkflowTask> tasksToAdd) {
        tasks.addAll(tasksToAdd);
        return this;
    }

    /**
     * Gets the number of tasks in this stage.
     *
     * @return the number of tasks
     */
    public int getTaskCount() {
        return tasks.size();
    }

    /**
     * Gets a task by its index.
     *
     * @param index the index of the task
     * @return the task at the specified index
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    public WorkflowTask getTask(int index) {
        return tasks.get(index);
    }

    /**
     * Checks if this stage contains any tasks.
     *
     * @return true if the stage has tasks, false otherwise
     */
    public boolean hasTasks() {
        return !tasks.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkflowStage that = (WorkflowStage) o;
        return Objects.equals(name, that.name) && Objects.equals(tasks, that.tasks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, tasks);
    }

    @Override
    public String toString() {
        return "WorkflowStage{" +
                "name='" + name + '\'' +
                ", tasks=" + tasks +
                '}';
    }
}

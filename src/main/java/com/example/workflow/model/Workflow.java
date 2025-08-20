package com.example.workflow.model;

import com.example.workflow.task.WorkflowTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a complete workflow with a unique ID, description, and ordered stages.
 */
public class Workflow {
    private final String id;
    private final String description;
    private final List<WorkflowStage> stages;

    /**
     * Constructs a new workflow with the specified description.
     *
     * @param description the description of the workflow
     */
    public Workflow(String description) {
        this.id = UUID.randomUUID().toString();
        this.description = description;
        this.stages = new ArrayList<>();
    }

    /**
     * Constructs a new workflow with the specified ID and description.
     *
     * @param id          the unique ID of the workflow
     * @param description the description of the workflow
     */
    public Workflow(String id, String description) {
        this.id = id;
        this.description = description;
        this.stages = new ArrayList<>();
    }

    /**
     * Constructs a new workflow with the specified description and stages.
     *
     * @param description the description of the workflow
     * @param stages      the list of stages in this workflow
     */
    public Workflow(String description, List<WorkflowStage> stages) {
        this.id = UUID.randomUUID().toString();
        this.description = description;
        this.stages = new ArrayList<>(stages);
    }

    /**
     * Constructs a new workflow with the specified ID, description, and stages.
     *
     * @param id          the unique ID of the workflow
     * @param description the description of the workflow
     * @param stages      the list of stages in this workflow
     */
    public Workflow(String id, String description, List<WorkflowStage> stages) {
        this.id = id;
        this.description = description;
        this.stages = new ArrayList<>(stages);
    }

    /**
     * Gets the unique ID of this workflow.
     *
     * @return the workflow ID
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the description of this workflow.
     *
     * @return the workflow description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets an unmodifiable view of the stages in this workflow.
     *
     * @return the list of stages
     */
    public List<WorkflowStage> getStages() {
        return Collections.unmodifiableList(stages);
    }

    /**
     * Adds a stage to this workflow.
     *
     * @param stage the stage to add
     * @return this workflow for method chaining
     */
    public Workflow addStage(WorkflowStage stage) {
        stages.add(stage);
        return this;
    }

    /**
     * Adds multiple stages to this workflow.
     *
     * @param stagesToAdd the stages to add
     * @return this workflow for method chaining
     */
    public Workflow addStages(List<WorkflowStage> stagesToAdd) {
        stages.addAll(stagesToAdd);
        return this;
    }

    /**
     * Gets the number of stages in this workflow.
     *
     * @return the number of stages
     */
    public int getStageCount() {
        return stages.size();
    }

    /**
     * Gets a stage by its index.
     *
     * @param index the index of the stage
     * @return the stage at the specified index
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    public WorkflowStage getStage(int index) {
        return stages.get(index);
    }

    /**
     * Gets the total number of tasks across all stages.
     *
     * @return the total number of tasks
     */
    public int getTotalTaskCount() {
        return stages.stream()
                .mapToInt(WorkflowStage::getTaskCount)
                .sum();
    }

    /**
     * Gets a task by its global index across all stages.
     *
     * @param globalTaskIndex the global task index
     * @return the task at the specified global index
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    public WorkflowTask getTaskByGlobalIndex(int globalTaskIndex) {
        int currentIndex = 0;
        for (WorkflowStage stage : stages) {
            int stageTaskCount = stage.getTaskCount();
            if (globalTaskIndex < currentIndex + stageTaskCount) {
                return stage.getTask(globalTaskIndex - currentIndex);
            }
            currentIndex += stageTaskCount;
        }
        throw new IndexOutOfBoundsException("Global task index out of range: " + globalTaskIndex);
    }

    /**
     * Gets the stage and task indices for a given global task index.
     *
     * @param globalTaskIndex the global task index
     * @return an array containing [stageIndex, taskIndex]
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    public int[] getStageAndTaskIndices(int globalTaskIndex) {
        int currentIndex = 0;
        for (int stageIndex = 0; stageIndex < stages.size(); stageIndex++) {
            WorkflowStage stage = stages.get(stageIndex);
            int stageTaskCount = stage.getTaskCount();
            if (globalTaskIndex < currentIndex + stageTaskCount) {
                return new int[]{stageIndex, globalTaskIndex - currentIndex};
            }
            currentIndex += stageTaskCount;
        }
        throw new IndexOutOfBoundsException("Global task index out of range: " + globalTaskIndex);
    }

    /**
     * Checks if this workflow contains any stages.
     *
     * @return true if the workflow has stages, false otherwise
     */
    public boolean hasStages() {
        return !stages.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Workflow workflow = (Workflow) o;
        return Objects.equals(id, workflow.id) && 
               Objects.equals(description, workflow.description) && 
               Objects.equals(stages, workflow.stages);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, description, stages);
    }

    @Override
    public String toString() {
        return "Workflow{" +
                "id='" + id + '\'' +
                ", description='" + description + '\'' +
                ", stages=" + stages +
                '}';
    }
}

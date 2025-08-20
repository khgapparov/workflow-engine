# Workflow Engine UML Documentation

This directory contains comprehensive UML diagrams documenting the design and use case flows of the Workflow Engine system.

## Diagrams Overview

### 1. Class Diagram (`class_diagram.puml`)
- **Purpose**: Shows the static structure of the system including classes, interfaces, associations, and dependencies
- **Key Components**: 
  - Core models (Workflow, WorkflowStage, WorkflowTask)
  - Services (WorkflowExecutor, WorkflowRegistry)
  - State management and queue components
  - Exception hierarchy for different failure scenarios

### 2. State Diagram (`state_diagram.puml`)
- **Purpose**: Illustrates the state transitions of workflow execution
- **Key States**:
  - PENDING → RUNNING → terminal states (COMPLETED, FAILED, PAUSED, CANCELLED, SKIPPED)
  - Internal task execution states and failure handling transitions

### 3. Sequence Diagrams

#### Successful Workflow Execution (`sequence_successful_workflow.puml`)
- Shows the complete flow from workflow submission to successful completion
- Demonstrates task execution, state management, and queue operations

#### Auto-Retry Failure Scenario (`sequence_auto_retry.puml`)
- Illustrates automatic retry mechanism for transient failures
- Shows retry counting, scheduling, and re-queuing logic

#### Skip Retry Failure Scenario (`sequence_skip_retry.puml`)
- Demonstrates non-critical task skipping behavior
- Shows workflow continuation after task skipping

#### Manual Retry Failure Scenario (`sequence_manual_retry.puml`)
- Illustrates manual intervention requirement for critical failures
- Shows admin interaction and manual retry process

### 4. Use Case Diagram (`use_case_diagram.puml`)
- **Purpose**: Shows actor interactions and system functionality
- **Actors**:
  - Client Application: Submits and monitors workflows
  - System Administrator: Manages system and handles manual interventions
  - Workflow Engine: Automated execution and failure handling

## How to View the Diagrams

### Using PlantUML
1. Install PlantUML (VS Code extension recommended)
2. Open any `.puml` file in VS Code
3. Use the PlantUML preview feature to view the rendered diagram

### Online Viewer
You can also use online PlantUML viewers by copying the content to:
- https://www.plantuml.com/plantuml/uml/
- https://plantuml-editor.kkeisuke.com/

### Command Line
```bash
# Install PlantUML
brew install plantuml  # macOS
# or download from https://plantuml.com/download

# Generate PNG from PUML
plantuml class_diagram.puml
```

## Key Design Patterns

1. **Retry Pattern**: Multiple retry strategies (auto, skip, manual)
2. **State Pattern**: Workflow and task state management
3. **Command Pattern**: Task execution abstraction
4. **Observer Pattern**: State change notifications
5. **Factory Pattern**: Task creation and dependency injection

## Use Case Scenarios

### Normal Execution
1. Client submits workflow
2. Engine processes tasks sequentially
3. Successful completion with COMPLETED status

### Failure Handling
1. **Auto-Retry**: Transient failures with automatic retries
2. **Skip Retry**: Non-critical failures with task skipping
3. **Manual Retry**: Critical failures requiring admin intervention

### Administrative Actions
1. Workflow monitoring and status checking
2. Manual task retry operations
3. System configuration and health monitoring

## Related Code Files

The UML diagrams correspond to these main Java classes:
- `Workflow.java` - Core workflow model
- `WorkflowExecutor.java` - Main execution service
- `WorkflowTask.java` - Abstract task base class
- Exception classes for different failure types
- State management and queue implementations

## Version History

- **v1.0**: Initial UML documentation created
- Includes class, state, sequence, and use case diagrams
- Covers all major execution scenarios and failure modes

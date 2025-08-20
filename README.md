# Workflow Execution Engine

A robust, extensible, and asynchronous workflow execution engine built with Spring Boot 3.2.5 and Java 17. This engine provides a framework for defining, executing, and managing complex workflows with support for retry mechanisms, error handling, and state management.

## Features

- **Asynchronous Execution**: Built on ThreadPoolExecutor for concurrent workflow processing
- **Retry Mechanisms**: Exponential backoff retry logic with configurable limits
- **Error Handling**: Comprehensive exception hierarchy for different failure scenarios
- **State Management**: In-memory state persistence for workflow context and data
- **Extensible Design**: Easy to add new workflow tasks and operations
- **Spring Integration**: Full Spring Boot integration with dependency injection

## Architecture

### Core Components

- **Workflow**: Contains stages and tasks with unique ID and description
- **WorkflowStage**: Groups related tasks in execution order
- **WorkflowTask**: Abstract base class for all executable tasks
- **WorkflowContext**: Immutable record for workflow metadata and execution state
- **WorkflowData**: Serializable class for shared data between tasks
- **WorkflowStatus**: Enum with states (PENDING, RUNNING, COMPLETED, FAILED, PAUSED, SKIPPED, CANCELLED)

### Engine Components

- **WorkflowExecutor**: Core orchestration service with thread pool management
- **InMemoryStateManagement**: Manages workflow state using ConcurrentHashMap
- **InMemoryWorkflowQueue**: Queue for pending workflow executions
- **WorkflowRegistry**: Registry for workflow definitions
- **Operations Interfaces**: PrimitiveOperations and ServiceOperations for task dependencies

### Exception Hierarchy

- **WorkflowTaskFailureException**: Base exception for workflow failures
- **AutoRetryFailureException**: Transient errors that trigger automatic retries
- **SkipRetryFailureException**: Non-transient errors that cause task skipping
- **ManualRetryFailureException**: Critical errors that pause the workflow

## Getting Started

### Prerequisites

- Java 17 or later
- Maven 3.6 or later

### Building the Project

```bash
cd workflow-engine
mvn clean package
```

### Running the Application

```bash
mvn spring-boot:run
```

Or run the packaged JAR:

```bash
java -jar target/workflow-engine-1.0.0.jar
```

### Example Workflows

The application includes several example workflows:

1. **Device and Document Creation Workflow** (`device-document-creation-workflow`):
   - Credential creation stage
   - Device creation stage
   - Document creation stage

2. **Simplified Workflows** for testing specific scenarios:
   - `credential-only-workflow`
   - `device-only-workflow`
   - `document-only-workflow`

### Demonstration Scenarios

The CommandLineRunner demonstrates four execution scenarios:

1. **Successful Execution**: All tasks complete successfully
2. **Auto-Retry**: Tasks fail transiently but succeed after retries
3. **Skip Scenario**: Tasks fail with non-transient errors and are skipped
4. **Manual Retry**: Critical errors pause the workflow for manual intervention

## Configuration

### Application Properties

The engine is configured via `application.properties`:

```properties
# Thread pool configuration
workflow.executor.core-pool-size=5
workflow.executor.max-pool-size=10
workflow.executor.queue-capacity=100
workflow.executor.keep-alive-seconds=60

# Polling configuration
workflow.executor.poll-interval-ms=1000

# Retry configuration
workflow.executor.max-retries=3
workflow.executor.retry-delay-ms=1000
workflow.executor.max-retry-delay-ms=10000

# Logging configuration
logging.level.com.example.workflow=INFO
```

### Customizing Workflows

To create custom workflows:

1. Extend `WorkflowTask` abstract class
2. Implement the `execute()` method
3. Register the task as a Spring component with `@Scope("prototype")`
4. Add the task to a workflow stage in `WorkflowConfiguration`

Example task implementation:

```java
@Component
@Scope("prototype")
public class CustomTask extends WorkflowTask {
    
    public CustomTask() {
        super("custom-task");
    }
    
    @Override
    public void execute(WorkflowContext context, WorkflowData data) {
        // Task implementation
    }
}
```

## API Usage

### Submitting Workflows

```java
@Autowired
private WorkflowExecutor workflowExecutor;

String runId = workflowExecutor.submitWorkflow("workflow-id");
```

### Retrieving Results

```java
WorkflowExecutionResult result = workflowExecutor.getWorkflowResult(runId);
```

### Managing Workflow Data

```java
// Get workflow data
WorkflowData data = workflowExecutor.getStateManagement().getData(runId);

// Update workflow data
workflowExecutor.getStateManagement().saveData(runId, existingData -> {
    existingData.put("key", "value");
    return existingData;
});
```

## Error Handling

The engine provides different exception types for different scenarios:

- **AutoRetryFailureException**: Use for transient errors (network timeouts, temporary service unavailability)
- **SkipRetryFailureException**: Use for non-transient errors (invalid input, permanent failures)
- **ManualRetryFailureException**: Use for critical errors requiring human intervention

## Monitoring and Logging

The engine provides detailed logging at various levels:

- **INFO**: Workflow submission, completion, and major state changes
- **DEBUG**: Individual task execution and retry attempts
- **TRACE**: Detailed execution flow and data changes

## Performance Considerations

- The in-memory state management is suitable for development and testing
- For production use, consider implementing persistent storage
- Thread pool settings can be tuned based on expected workload
- Queue capacity should be set to handle peak loads

## Extending the Engine

### Adding Persistent Storage

Implement a custom `StateManagement` component that uses a database or distributed cache.

### Adding External Integrations

Extend `ServiceOperations` interface to add new external service methods.

### Adding New Task Types

Create new task classes that extend `WorkflowTask` and implement specific functionality.

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## Support

For issues and questions, please create an issue in the project repository.

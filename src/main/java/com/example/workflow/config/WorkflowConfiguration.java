package com.example.workflow.config;

import com.example.workflow.model.Workflow;
import com.example.workflow.model.WorkflowStage;
import com.example.workflow.service.WorkflowRegistry;
import com.example.workflow.task.example.CreateCredentialTask;
import com.example.workflow.task.example.CreateDeviceTask;
import com.example.workflow.task.example.CreateDocumentTask;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

/**
 * Configuration class that defines the example workflow structure.
 * Assembles tasks into stages and creates the complete workflow.
 */
@Configuration
public class WorkflowConfiguration {

    private final CreateCredentialTask createCredentialTask;
    private final CreateDeviceTask createDeviceTask;
    private final CreateDocumentTask createDocumentTask;
    private final WorkflowRegistry workflowRegistry;

    public WorkflowConfiguration(CreateCredentialTask createCredentialTask,
                                CreateDeviceTask createDeviceTask,
                                CreateDocumentTask createDocumentTask,
                                WorkflowRegistry workflowRegistry) {
        this.createCredentialTask = createCredentialTask;
        this.createDeviceTask = createDeviceTask;
        this.createDocumentTask = createDocumentTask;
        this.workflowRegistry = workflowRegistry;
    }

    /**
     * Creates the Device and Document Creation workflow.
     * This workflow demonstrates a typical device provisioning process with:
     * - Credential creation stage
     * - Device creation stage  
     * - Document creation stage
     */
    @Bean
    public Workflow deviceAndDocumentCreationWorkflow() {
        // Stage 1: Credential Creation
        WorkflowStage credentialStage = new WorkflowStage("credential-creation", Arrays.asList(
                createCredentialTask
        ));

        // Stage 2: Device Creation
        WorkflowStage deviceStage = new WorkflowStage("device-creation", Arrays.asList(
                createDeviceTask
        ));

        // Stage 3: Document Creation
        WorkflowStage documentStage = new WorkflowStage("document-creation", Arrays.asList(
                createDocumentTask
        ));

        Workflow workflow = new Workflow(
                "device-document-creation-workflow",
                "Workflow for creating device credentials, provisioning devices, and generating configuration documents",
                Arrays.asList(credentialStage, deviceStage, documentStage)
        );
        workflowRegistry.registerWorkflow(workflow);
        return workflow;
    }

    /**
     * Creates a simplified workflow for testing specific scenarios.
     * This workflow contains only credential creation for focused testing.
     */
    @Bean
    public Workflow credentialOnlyWorkflow() {
        WorkflowStage credentialStage = new WorkflowStage("credential-only", Arrays.asList(
                createCredentialTask
        ));

        Workflow workflow = new Workflow(
                "credential-only-workflow",
                "Simplified workflow for testing credential creation scenarios",
                Arrays.asList(credentialStage)
        );
        workflowRegistry.registerWorkflow(workflow);
        return workflow;
    }

    /**
     * Creates a device-only workflow for testing device creation scenarios.
     */
    @Bean
    public Workflow deviceOnlyWorkflow() {
        WorkflowStage deviceStage = new WorkflowStage("device-only", Arrays.asList(
                createDeviceTask
        ));

        Workflow workflow = new Workflow(
                "device-only-workflow",
                "Simplified workflow for testing device creation scenarios",
                Arrays.asList(deviceStage)
        );
        workflowRegistry.registerWorkflow(workflow);
        return workflow;
    }

    /**
     * Creates a document-only workflow for testing document creation scenarios.
     */
    @Bean
    public Workflow documentOnlyWorkflow() {
        WorkflowStage documentStage = new WorkflowStage("document-only", Arrays.asList(
                createDocumentTask
        ));

        Workflow workflow = new Workflow(
                "document-only-workflow",
                "Simplified workflow for testing document creation scenarios",
                Arrays.asList(documentStage)
        );
        workflowRegistry.registerWorkflow(workflow);
        return workflow;
    }
}

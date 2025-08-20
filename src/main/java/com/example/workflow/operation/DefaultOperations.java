package com.example.workflow.operation;

import com.example.workflow.exception.AutoRetryFailureException;
import com.example.workflow.exception.ManualRetryFailureException;
import com.example.workflow.exception.SkipRetryFailureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.UUID;

/**
 * Default implementation of both PrimitiveOperations and ServiceOperations.
 * Provides logging, simulation of external service calls, and controlled failures.
 */
@Component
public class DefaultOperations implements ServiceOperations {

    private static final Logger logger = LoggerFactory.getLogger(DefaultOperations.class);
    private static final Random random = new Random();

    @Override
    public void logInfo(String message) {
        logger.info(message);
    }

    @Override
    public void logWarning(String message) {
        logger.warn(message);
    }

    @Override
    public void logError(String message) {
        logger.error(message);
    }

    @Override
    public void logDebug(String message) {
        logger.debug(message);
    }

    @Override
    public long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    @Override
    public void sleep(long millis) throws InterruptedException {
        Thread.sleep(millis);
    }

    @Override
    public String generateRandomId() {
        return UUID.randomUUID().toString();
    }

    @Override
    public void validate(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    @Override
    public String createDevice(String deviceName, String deviceType) {
        logInfo("Creating device: " + deviceName + " of type: " + deviceType);
        
        // Simulate random failures for demonstration
        if (random.nextDouble() < 0.3) {
            throw new AutoRetryFailureException("Device service temporarily unavailable for: " + deviceName);
        }
        
        if (random.nextDouble() < 0.1) {
            throw new ManualRetryFailureException("Critical device configuration error for: " + deviceName);
        }
        
        String deviceId = "device-" + UUID.randomUUID().toString().substring(0, 8);
        logInfo("Successfully created device: " + deviceId);
        return deviceId;
    }

    @Override
    public String createCredential(String username, String password) {
        logInfo("Creating credential for user: " + username);
        
        // Simulate random failures for demonstration
        if (random.nextDouble() < 0.2) {
            throw new SkipRetryFailureException("Username already exists: " + username);
        }
        
        if (random.nextDouble() < 0.05) {
            throw new ManualRetryFailureException("Credential service authentication failed");
        }
        
        String credentialId = "cred-" + UUID.randomUUID().toString().substring(0, 8);
        logInfo("Successfully created credential: " + credentialId);
        return credentialId;
    }

    @Override
    public String createDocument(String documentName, String content) {
        logInfo("Creating document: " + documentName + " with content length: " + content.length());
        
        // Simulate random failures for demonstration
        if (random.nextDouble() < 0.4) {
            throw new AutoRetryFailureException("Document storage service busy for: " + documentName);
        }
        
        String documentId = "doc-" + UUID.randomUUID().toString().substring(0, 8);
        logInfo("Successfully created document: " + documentId);
        return documentId;
    }

    @Override
    public boolean validateDeviceConfiguration(String deviceId) {
        logInfo("Validating device configuration for: " + deviceId);
        
        // Simulate validation
        if (random.nextDouble() < 0.1) {
            logWarning("Device configuration validation failed for: " + deviceId);
            return false;
        }
        
        logInfo("Device configuration validated successfully for: " + deviceId);
        return true;
    }

    @Override
    public boolean sendNotification(String recipient, String message) {
        logInfo("Sending notification to: " + recipient + " - " + message);
        
        // Simulate notification service
        if (random.nextDouble() < 0.15) {
            logWarning("Notification service temporarily unavailable");
            return false;
        }
        
        logInfo("Notification sent successfully to: " + recipient);
        return true;
    }

    @Override
    public boolean checkServiceAvailability(String serviceName) {
        logInfo("Checking availability of service: " + serviceName);
        
        // Simulate service availability check
        if (random.nextDouble() < 0.2) {
            logWarning("Service " + serviceName + " is currently unavailable");
            return false;
        }
        
        logInfo("Service " + serviceName + " is available");
        return true;
    }

    @Override
    public String processBatchData(String batchData) {
        logInfo("Processing batch data of length: " + batchData.length());
        
        // Simulate batch processing
        if (random.nextDouble() < 0.25) {
            throw new AutoRetryFailureException("Batch processing service overloaded");
        }
        
        String result = "processed-" + UUID.randomUUID().toString().substring(0, 8);
        logInfo("Batch processing completed successfully: " + result);
        return result;
    }

    @Override
    public String uploadFile(String fileName, String content) {
        logInfo("Uploading file: " + fileName + " with size: " + content.length() + " bytes");
        
        // Simulate file upload
        if (random.nextDouble() < 0.35) {
            throw new AutoRetryFailureException("File upload service timeout for: " + fileName);
        }
        
        String fileId = "file-" + UUID.randomUUID().toString().substring(0, 8);
        logInfo("File uploaded successfully: " + fileId);
        return fileId;
    }
}

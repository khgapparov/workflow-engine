package com.example.workflow.operation;

/**
 * Interface defining service operations for external service interactions.
 * Extends PrimitiveOperations to include both internal and external operations.
 */
public interface ServiceOperations extends PrimitiveOperations {

    /**
     * Simulates creating a device in an external system.
     *
     * @param deviceName the name of the device to create
     * @param deviceType the type of the device
     * @return the created device ID
     */
    String createDevice(String deviceName, String deviceType);

    /**
     * Simulates creating a credential in an external system.
     *
     * @param username the username for the credential
     * @param password the password for the credential
     * @return the created credential ID
     */
    String createCredential(String username, String password);

    /**
     * Simulates creating a document in an external system.
     *
     * @param documentName the name of the document
     * @param content      the content of the document
     * @return the created document ID
     */
    String createDocument(String documentName, String content);

    /**
     * Simulates validating a device configuration.
     *
     * @param deviceId the device ID to validate
     * @return true if the configuration is valid, false otherwise
     */
    boolean validateDeviceConfiguration(String deviceId);

    /**
     * Simulates sending a notification.
     *
     * @param recipient the recipient of the notification
     * @param message   the notification message
     * @return true if the notification was sent successfully, false otherwise
     */
    boolean sendNotification(String recipient, String message);

    /**
     * Simulates checking service availability.
     *
     * @param serviceName the name of the service to check
     * @return true if the service is available, false otherwise
     */
    boolean checkServiceAvailability(String serviceName);

    /**
     * Simulates processing a batch of data.
     *
     * @param batchData the data to process
     * @return the processing result
     */
    String processBatchData(String batchData);

    /**
     * Simulates uploading a file to an external service.
     *
     * @param fileName the name of the file
     * @param content  the file content
     * @return the upload result or file ID
     */
    String uploadFile(String fileName, String content);
}

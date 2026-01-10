package hu.elte.inf.pet.fileorchestrator.constants;

import lombok.Getter;

/**
 * Enumeration of error messages for file-orchestrator module.
 * Contains error level messages for exceptional situations.
 */
@Getter
public enum ErrorMessage {

    // Machine Registration Errors
    REGISTRATION_FAILED("Registration failed"),
    REGISTRATION_FAILED_APPLICATION_WILL_CONTINUE("Registration failed, but application will continue to start"),
    FAILED_TO_REGISTER_UPDATE_MACHINE("Failed to register/update machine"),

    // Heartbeat Errors
    HEARTBEAT_UPDATE_FAILED("Heartbeat update failed"),
    MACHINE_NOT_FOUND_FOR_HEARTBEAT_UPDATE("Machine not found for heartbeat update: machineId={}"),

    // Machine Inactive Errors
    MACHINE_NOT_FOUND_FOR_MARKING_INACTIVE("Machine not found for marking inactive: machineId={}"),
    FAILED_TO_MARK_MACHINE_INACTIVE("Failed to mark machine inactive: machineId={}"),
    FAILED_TO_MARK_MACHINE_INACTIVE_ON_SHUTDOWN("Failed to mark machine as INACTIVE"),

    // Machine Identity Errors
    FAILED_TO_LOAD_MACHINE_IDENTITY("Failed to load machine identity, using hostname-based fallback"),
    WATCH_FOLDER_DOES_NOT_EXISTS("Watch Folder doesn't exists: {}"),

    // Shutdown Hook Errors
    SHUTDOWN_HOOK_EXECUTION_ERROR("Error during shutdown hook execution"),

    // Startup Scanner Errors
    STARTUP_SCAN_FAILED("Startup scan failed"),
    FAILED_TO_SCAN_DIRECTORY("Failed to scan directory: {}"),
    FAILED_TO_QUEUE_FILE("Failed to queue file: {}"),

    // File Watcher Errors
    FILE_WATCHER_FAILED("File watcher failed: {}"),
    DIRECTORY_REGISTRATION_FAILED("Failed to register directory: {}"),
    FILE_PROCESSING_FAILED("Failed to process file event: {}");

    private final String message;

    ErrorMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return message;
    }
}

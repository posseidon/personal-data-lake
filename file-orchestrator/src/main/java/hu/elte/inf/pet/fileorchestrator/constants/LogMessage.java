package hu.elte.inf.pet.fileorchestrator.constants;

import lombok.Getter;

/**
 * Enumeration of log messages for file-orchestrator module.
 * Contains informational, debug, and warning level messages.
 */
@Getter
public enum LogMessage {
    // System Properties
    FAILED_TO_GET_HOST_NAME("Failed to get hostname via InetAddress, trying environment variable"),

    // Machine Registration - Lifecycle
    MACHINE_REGISTRATION_IS_DISABLED("Machine registration is disabled"),
    STARTING_MACHINE_REGISTRATION("Starting registration..."),
    REGISTRATION_COMPLETED_SUCCESSFULLY("Machine and Watch folder registration completed successfully"),
    CREATING_NEW_MACHINE_REGISTRATION("Creating new machine registration: machineId={}, hostname={}"),
    UPDATING_EXISTING_MACHINE_REGISTRATION("Updating existing machine registration: machineId={}, hostname={}"),
    MACHINE_REGISTRATION_SUCCESSFUL("Registration successful: machineId={}, machineName={}, status={}"),

    // Heartbeat
    HEARTBEAT_UPDATED("Heartbeat updated: machineId={}, lastHeartbeat={}"),
    TRIGGERING_RE_REGISTRATION("Triggering re-registration..."),
    CANNOT_UPDATE_HEARTBEAT_MACHINE_NOT_YET_REGISTERED("Cannot update heartbeat: machine not yet registered"),
    FAILED_TO_UPDATE_HEARTBEAT("Failed to update heartbeat for machineId={}: {}"),

    // Machine Inactive
    CANNOT_MARK_INACTIVE_MACHINE_NOT_YET_REGISTERED("Cannot mark inactive: machine not yet registered"),
    MACHINE_MARKED_AS_INACTIVE("Machine marked as INACTIVE: machineId={}"),
    MACHINE_MARKED_AS_INACTIVE_SUCCESSFULLY("Machine marked as INACTIVE successfully"),
    MARKING_MACHINE_INACTIVE_ON_SHUTDOWN("Marking machine as INACTIVE on shutdown..."),

    // Shutdown Hook
    SHUTDOWN_HOOK_TIMED_OUT("Shutdown hook timed out after 5 seconds"),

    // Startup Scanner
    STARTING_STARTUP_SCAN("Starting startup scan..."),
    STARTUP_SCAN_COMPLETED("Startup scan completed: foundPending={}, scannedFiles={}, newFiles={}, queuedFiles={}"),
    QUEUING_PENDING_FILE("Queuing pending file: {}"),
    FOUND_NEW_FILE("Found new file: {}"),
    SKIPPING_EXISTING_FILE("Skipping existing file: {}"),

    // File Watcher
    FILE_WATCHER_STARTED("File watcher started for {} folder(s)"),
    WATCHING_DIRECTORY("Watching directory: {} (recursive: {})"),
    FILE_EVENT_DETECTED("File event: {} - {}"),
    OVERFLOW_DETECTED("Overflow detected, rescanning: {}");

    private final String message;

    LogMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return message;
    }
}

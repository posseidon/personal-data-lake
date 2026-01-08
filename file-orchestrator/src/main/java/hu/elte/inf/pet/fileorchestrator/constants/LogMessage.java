package hu.elte.inf.pet.fileorchestrator.constants;

/**
 * Enumeration of log messages for file-orchestrator module.
 * Contains informational, debug, and warning level messages.
 */
public enum LogMessage {

    // Machine Registration - Lifecycle
    MACHINE_REGISTRATION_IS_DISABLED("Machine registration is disabled"),
    STARTING_MACHINE_REGISTRATION("Starting machine registration..."),
    MACHINE_REGISTRATION_COMPLETED_SUCCESSFULLY("Machine registration completed successfully"),
    CREATING_NEW_MACHINE_REGISTRATION("Creating new machine registration: machineId={}, hostname={}"),
    UPDATING_EXISTING_MACHINE_REGISTRATION("Updating existing machine registration: machineId={}, hostname={}"),
    MACHINE_REGISTRATION_SUCCESSFUL("Machine registration successful: machineId={}, machineName={}, status={}"),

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
    SHUTDOWN_HOOK_TIMED_OUT("Shutdown hook timed out after 5 seconds");

    private final String message;

    LogMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return message;
    }
}

package hu.elte.inf.pet.fileorchestrator.constants;

/**
 * Enumeration of error messages for file-orchestrator module.
 * Contains error level messages for exceptional situations.
 */
public enum ErrorMessage {

    // Machine Registration Errors
    MACHINE_REGISTRATION_FAILED("Machine registration failed"),
    MACHINE_REGISTRATION_FAILED_APPLICATION_WILL_CONTINUE("Machine registration failed, but application will continue to start"),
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

    // Shutdown Hook Errors
    SHUTDOWN_HOOK_EXECUTION_ERROR("Error during shutdown hook execution");

    private final String message;

    ErrorMessage(String message) {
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

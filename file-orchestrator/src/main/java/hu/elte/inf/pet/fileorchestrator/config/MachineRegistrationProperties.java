package hu.elte.inf.pet.fileorchestrator.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "machine.registration")
public class MachineRegistrationProperties {
    private boolean enabled = true;

    private String machineName = "";

    private long heartbeatIntervalMs = 30000;

    public String machineName(String hostname){
            if (machineName != null && !machineName.isBlank()) {
                return sanitizeMachineName(machineName);
            }
            return sanitizeMachineName(hostname);
    }

    private String sanitizeMachineName(String name) {
        if (name == null || name.isBlank()) {
            return "unknown-machine";
        }
        String sanitized = name.trim();
        if (sanitized.length() > 255) {
            sanitized = sanitized.substring(0, 255);
        }
        return sanitized;
    }

}

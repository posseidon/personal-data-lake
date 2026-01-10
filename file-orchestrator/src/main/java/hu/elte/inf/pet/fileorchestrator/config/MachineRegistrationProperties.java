package hu.elte.inf.pet.fileorchestrator.config;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "machine.registration")
public class MachineRegistrationProperties {

    private String machineName = "";

    private long heartbeatIntervalMs = 30000;

    public String machineName(String hostname) {
        if (StringUtils.isNoneBlank(machineName)) {
            return sanitizeMachineName(machineName);
        }

        return sanitizeMachineName(hostname);
    }

    private String sanitizeMachineName(String name) {
        if (StringUtils.isBlank(name)) {
            return "UNKNOWN-MACHINE";
        }

        String sanitized = name.trim();
        if (sanitized.length() > 255) {
            sanitized = sanitized.substring(0, 255);
        }
        return sanitized;
    }

}

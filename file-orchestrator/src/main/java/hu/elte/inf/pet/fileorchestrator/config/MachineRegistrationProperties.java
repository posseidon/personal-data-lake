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
}

package hu.elte.inf.pet.fileorchestrator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

@Data
@Configuration
@ConfigurationProperties(prefix = "file-watcher.configs")
public class FileWatcherProperties {
    private long scanIntervalMs = 60000;

    private String basePath;
}

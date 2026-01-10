package hu.elte.inf.pet.fileorchestrator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Configuration
@ConfigurationProperties(prefix = "file-watcher")
public class FileWatcherProperties {

    private Configs configs = new Configs();
    private List<String> defaultExcludePatterns = new ArrayList<>();

    @Data
    public static class Configs {
        private long scanIntervalMs = 60000;
        private String basePath;
    }
}

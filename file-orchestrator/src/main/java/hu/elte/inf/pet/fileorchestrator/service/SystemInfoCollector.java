package hu.elte.inf.pet.fileorchestrator.service;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class SystemInfoCollector {

    private final BuildProperties buildProperties;

    public SystemInfoCollector(@Autowired(required = false) BuildProperties buildProperties) {
        this.buildProperties = buildProperties;
    }

    public String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            log.warn("Failed to get hostname via InetAddress, trying environment variable", e);
            String hostname = System.getenv("HOSTNAME");
            if (hostname != null && !hostname.isBlank()) {
                return hostname;
            }
            log.warn("Failed to get hostname from environment, using default");
            return "unknown-host";
        }
    }

    public String getOsName() {
        return System.getProperty("os.name");
    }

    public String getOsVersion() {
        return System.getProperty("os.version");
    }

    public String getJavaVersion() {
        return System.getProperty("java.version");
    }

    public String getServiceVersion() {
        // Try BuildProperties first (from build-info goal)
        if (buildProperties != null) {
            return buildProperties.getVersion();
        }

        // Fallback to manifest
        String version = getClass().getPackage().getImplementationVersion();
        if (version != null) {
            return version;
        }

        // Final fallback for development
        return "1.0.0-SNAPSHOT";
    }
}

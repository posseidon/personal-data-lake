package hu.elte.inf.pet.fileorchestrator.service;

import hu.elte.inf.pet.fileorchestrator.constants.LogMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;

@Slf4j
@Component
public class SystemInfoCollector {
    private static final String HOST_NAME_ENV = "HOSTNAME";
    private static final String DEFAULT_HOSTNAME = "unknown-host";
    private static final String OS_NAME_ENV = "os.name";
    private static final String OS_VERSION_ENV = "os.version";
    private static final String JAVA_VERSION_ENV = "java.version";
    private static final String DEFAULT_SERVICE_VERSION = "1.0.0-SNAPSHOT";

    private final BuildProperties buildProperties;

    public SystemInfoCollector(@Autowired(required = false) BuildProperties buildProperties) {
        this.buildProperties = buildProperties;
    }

    public String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            log.warn(LogMessage.FAILED_TO_GET_HOST_NAME.getMessage(), e);
            String hostname = System.getenv(HOST_NAME_ENV);
            if (hostname != null && !hostname.isBlank()) {
                return hostname;
            }
            log.warn("Failed to get hostname from environment, using default");
            return DEFAULT_HOSTNAME;
        }
    }

    public String getOsName() {
        return System.getProperty(OS_NAME_ENV);
    }

    public String getOsVersion() {
        return System.getProperty(OS_VERSION_ENV);
    }

    public String getJavaVersion() {
        return System.getProperty(JAVA_VERSION_ENV);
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
        return DEFAULT_SERVICE_VERSION;
    }
}

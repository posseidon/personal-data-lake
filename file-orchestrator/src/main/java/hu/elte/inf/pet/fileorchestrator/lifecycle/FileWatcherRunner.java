package hu.elte.inf.pet.fileorchestrator.lifecycle;

import hu.elte.inf.pet.fileorchestrator.config.MachineRegistrationProperties;
import hu.elte.inf.pet.fileorchestrator.service.FileWatcherOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Lifecycle component that starts the File Watcher after machine registration
 * and startup scanning have completed.
 */
@Slf4j
@Component
@Order(3) // Run after StartupScannerRunner (order 2)
@RequiredArgsConstructor
public class FileWatcherRunner implements ApplicationRunner {

    private final FileWatcherOrchestrator orchestrator;
    private final MachineRegistrationProperties properties;

    @Override
    public void run(ApplicationArguments args) {
        try {
            log.info("Starting file watcher...");
            orchestrator.startWatching();
        } catch (Exception e) {
            log.error("Failed to start file watcher, application will continue", e);
        }
    }
}

package hu.elte.inf.pet.fileorchestrator.service;

import com.personaldatalake.domain.entity.WatchFolderConfig;
import com.personaldatalake.domain.utility.MachineIdentity;
import hu.elte.inf.pet.fileorchestrator.config.FileWatcherProperties;
import hu.elte.inf.pet.fileorchestrator.repository.WatchFolderConfigRepository;
import hu.elte.inf.pet.fileorchestrator.watcher.DirectoryWatcherTask;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Orchestrates multiple file watchers, managing their lifecycle and coordinating
 * between watch folder configurations and watcher tasks.
 * Uses Spring's event publishing mechanism for decoupled event processing.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileWatcherOrchestrator {

    private static final UUID machineId = MachineIdentity.loadOrCreate();

    private final WatchFolderConfigRepository configRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final FileWatcherProperties fileWatcherProperties;

    private final List<DirectoryWatcherTask> activeWatchers = new CopyOnWriteArrayList<>();
    private ExecutorService watcherExecutor;

    @PostConstruct
    public void init() {
        // Create thread pool for watchers
        this.watcherExecutor = Executors.newCachedThreadPool(runnable -> {
            Thread thread = new Thread(runnable);
            thread.setName("file-watcher-" + thread.getId());
            thread.setDaemon(false);
            return thread;
        });

        // Register shutdown hook for graceful cleanup
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown, "file-watcher-shutdown-hook"));
        log.info("FileWatcherOrchestrator initialized");
    }

    /**
     * Starts watching all enabled watch folder configurations for the current machine.
     */
    public void startWatching() {
        log.info("Starting file watchers for machine: {}", machineId);

        // Load enabled configurations for this machine
        List<WatchFolderConfig> configs = configRepository.findByMachineIdAndIsEnabledTrue(machineId.toString());

        if (configs.isEmpty()) {
            log.warn("No enabled watch folder configurations found for machine: {}", machineId);
            return;
        }

        // Create and start a watcher task for each configuration
        for (WatchFolderConfig config : configs) {
            try {
                DirectoryWatcherTask task = new DirectoryWatcherTask(config, eventPublisher, fileWatcherProperties.getDefaultExcludePatterns());
                activeWatchers.add(task);
                watcherExecutor.submit(task);
                log.info("Started watcher for: {} (alias: {})", config.getFolderPath(), config.getFolderAlias());
            } catch (Exception e) {
                log.error("Failed to start watcher for: {}", config.getFolderPath(), e);
            }
        }

        log.info("File watcher started for {} folder(s)", activeWatchers.size());
    }

    /**
     * Gracefully shuts down all active watchers.
     */
    public void shutdown() {
        log.info("Shutting down FileWatcherOrchestrator... ({} active watchers)", activeWatchers.size());

        // Stop all watcher tasks
        activeWatchers.forEach(DirectoryWatcherTask::stop);

        // Shutdown executor and wait for tasks to complete
        if (watcherExecutor != null) {
            watcherExecutor.shutdown();
            try {
                if (!watcherExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                    log.warn("Watcher executor did not terminate in time, forcing shutdown");
                    watcherExecutor.shutdownNow();

                    // Wait a bit more for forced shutdown
                    if (!watcherExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                        log.error("Watcher executor did not terminate after forced shutdown");
                    }
                }
            } catch (InterruptedException e) {
                log.error("Interrupted during watcher shutdown", e);
                watcherExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        activeWatchers.clear();
        log.info("FileWatcherOrchestrator shut down successfully");
    }
}

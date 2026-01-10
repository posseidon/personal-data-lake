package hu.elte.inf.pet.fileorchestrator.watcher;

import com.personaldatalake.domain.entity.WatchFolderConfig;
import com.personaldatalake.domain.utility.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.context.ApplicationEventPublisher;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static java.nio.file.StandardWatchEventKinds.*;

/**
 * Spring-aware runnable task that monitors a directory for file system events using Java NIO WatchService.
 * Handles recursive watching, applies filters, and publishes events through Spring's event system.
 * Implements DisposableBean for proper Spring lifecycle management.
 */
@Slf4j
public class DirectoryWatcherTask implements Runnable, DisposableBean {

    private final WatchFolderConfig config;
    private final ApplicationEventPublisher eventPublisher;
    private final FileEventFilter filter;

    private WatchService watchService;
    private final Map<WatchKey, Path> watchKeyPathMap = new ConcurrentHashMap<>();
    private volatile boolean running = true;

    public DirectoryWatcherTask(WatchFolderConfig config, ApplicationEventPublisher eventPublisher, List<String> defaultExcludePatterns) {
        this.config = config;
        this.eventPublisher = eventPublisher;
        this.filter = new FileEventFilter(config, defaultExcludePatterns);
    }

    @Override
    public void run() {
        try {
            if (!initializeWatchService()) {
                return;
            }

            log.info("Started watching: {} (recursive: {})", config.getFolderPath(), config.getIsRecursive());

            runEventLoop();

        } catch (IOException e) {
            log.error("WatchService failed for {}", config.getFolderPath(), e);
        } finally {
            closeWatchService();
            log.info("Stopped watching: {}", config.getFolderPath());
        }
    }

    /**
     * Initializes the watch service and registers directories.
     *
     * @return true if initialization succeeded, false otherwise
     */
    private boolean initializeWatchService() throws IOException {
        watchService = FileSystems.getDefault().newWatchService();
        Path rootPath = Paths.get(config.getFolderPath());

        if (!validateRootPath(rootPath)) {
            return false;
        }

        registerDirectory(rootPath);

        if (Boolean.TRUE.equals(config.getIsRecursive())) {
            registerSubdirectories(rootPath);
        }

        return true;
    }

    /**
     * Validates that the root path exists and is a directory.
     */
    private boolean validateRootPath(Path rootPath) {
        FileUtil.PathValidationResult validation = FileUtil.validateDirectory(rootPath);
        if (!validation.isValid()) {
            log.error(validation.getErrorMessage());
        }
        return validation.isValid();
    }

    /**
     * Main event loop that polls for watch events.
     */
    private void runEventLoop() {
        while (running) {
            pollAndProcessEvents()
                    .ifPresent(this::processWatchKey);
        }
    }

    /**
     * Polls for the next watch key with timeout.
     *
     * @return Optional containing the WatchKey if available, empty if timed out or interrupted
     */
    private Optional<WatchKey> pollAndProcessEvents() {
        try {
            WatchKey key = watchService.poll(1, TimeUnit.SECONDS);
            return Optional.ofNullable(key);
        } catch (InterruptedException e) {
            log.info("Watcher interrupted for: {}", config.getFolderPath());
            Thread.currentThread().interrupt();
            running = false;
            return Optional.empty();
        }
    }

    /**
     * Processes a watch key and all its events.
     */
    private void processWatchKey(WatchKey key) {
        Path dir = watchKeyPathMap.get(key);

        if (dir == null) {
            log.warn("WatchKey not found in map, resetting");
            key.reset();
            return;
        }

        key.pollEvents().forEach(event -> processEvent(dir, event));

        resetWatchKey(key, dir);
    }

    /**
     * Resets the watch key and handles invalid keys.
     */
    private void resetWatchKey(WatchKey key, Path dir) {
        boolean valid = key.reset();

        if (!valid) {
            watchKeyPathMap.remove(key);
            log.warn("WatchKey no longer valid for: {}", dir);
        }
    }

    /**
     * Processes a single watch event.
     */
    private void processEvent(Path dir, WatchEvent<?> event) {
        WatchEvent.Kind<?> kind = event.kind();

        if (kind == OVERFLOW) {
            log.warn("OVERFLOW event detected for {}, performing rescan", dir);
            handleOverflow(dir);
            return;
        }

        @SuppressWarnings("unchecked")
        WatchEvent<Path> pathEvent = (WatchEvent<Path>) event;
        Path filePath = dir.resolve(pathEvent.context());

        log.info("File event detected: {} - {}", kind.name(), filePath);

        handleNewDirectoryIfNeeded(filePath, kind);

        if (filter.shouldProcess(filePath, kind.name())) {
            publishFileEvent(filePath, kind.name());
        }
    }

    /**
     * Handles registration of newly created directories for recursive watching.
     */
    private void handleNewDirectoryIfNeeded(Path filePath, WatchEvent.Kind<?> kind) {
        if (kind != ENTRY_CREATE || !FileUtil.isDirectory(filePath) || !Boolean.TRUE.equals(config.getIsRecursive())) {
            return;
        }

        try {
            registerDirectory(filePath);
            registerSubdirectories(filePath);
            log.debug("Registered new directory: {}", filePath);
        } catch (IOException e) {
            log.error("Failed to register new directory: {}", filePath, e);
        }
    }

    /**
     * Publishes a file event to the Spring event system.
     */
    private void publishFileEvent(Path filePath, String eventType) {
        FileEvent fileEvent = new FileEvent(this, filePath, eventType, config);
        eventPublisher.publishEvent(fileEvent);
        log.info("Published event for: {}", filePath);
    }

    /**
     * Handles OVERFLOW events by rescanning the directory.
     */
    private void handleOverflow(Path dir) {
        log.info("Performing directory rescan due to overflow: {}", dir);

        int maxDepth = Boolean.TRUE.equals(config.getIsRecursive()) ? Integer.MAX_VALUE : 1;

        try (Stream<Path> pathStream = Files.walk(dir, maxDepth)) {
            pathStream
                    .filter(FileUtil::isRegularFile)
                    .filter(filter::shouldProcessPath)
                    .forEach(path -> publishFileEvent(path, "CREATE"));

            log.info("Rescan completed for: {}", dir);
        } catch (IOException e) {
            log.error("Failed to rescan directory on overflow: {}", dir, e);
        }
    }

    /**
     * Registers a single directory with the WatchService.
     */
    private void registerDirectory(Path dir) throws IOException {
        WatchEvent.Kind<?>[] events = getWatchEvents();
        WatchKey key = dir.register(watchService, events);
        watchKeyPathMap.put(key, dir);
        log.debug("Registered directory: {}", dir);
    }

    /**
     * Recursively registers all subdirectories using try-with-resources for proper resource management.
     */
    private void registerSubdirectories(Path start) {
        try (Stream<Path> pathStream = Files.walk(start)) {
            pathStream
                    .filter(FileUtil::isDirectory)
                    .filter(path -> !path.equals(start))
                    .forEach(this::registerDirectorySafely);
        } catch (IOException e) {
            log.error("Failed to walk subdirectories from: {}", start, e);
        }
    }

    /**
     * Safely registers a directory, logging errors without propagating exceptions.
     */
    private void registerDirectorySafely(Path dir) {
        try {
            registerDirectory(dir);
        } catch (IOException e) {
            log.warn("Failed to register subdirectory: {}", dir, e);
        }
    }

    /**
     * Determines which watch events to register based on configuration.
     * Uses Java 21 enhanced switch expressions for cleaner code.
     */
    private WatchEvent.Kind<?>[] getWatchEvents() {
        List<WatchEvent.Kind<?>> kinds = config.getWatchEvents().stream()
                .map(this::mapEventNameToKind)
                .flatMap(Optional::stream)
                .toList();

        if (kinds.isEmpty()) {
            log.warn("No valid watch events configured, using defaults (CREATE, MODIFY)");
            return new WatchEvent.Kind<?>[]{ENTRY_CREATE, ENTRY_MODIFY};
        }

        return kinds.toArray(new WatchEvent.Kind<?>[0]);
    }

    /**
     * Maps event name string to WatchEvent.Kind using enhanced switch expression.
     */
    private Optional<WatchEvent.Kind<?>> mapEventNameToKind(String eventName) {
        return Optional.ofNullable(switch (eventName) {
            case "CREATE" -> ENTRY_CREATE;
            case "MODIFY" -> ENTRY_MODIFY;
            case "DELETE" -> ENTRY_DELETE;
            default -> {
                log.warn("Unknown watch event type: {}", eventName);
                yield null;
            }
        });
    }

    /**
     * Stops the watcher task.
     */
    public void stop() {
        log.info("Stopping watcher for: {}", config.getFolderPath());
        running = false;
    }

    /**
     * Closes the WatchService.
     */
    private void closeWatchService() {
        if (watchService != null) {
            try {
                watchService.close();
                log.debug("WatchService closed for: {}", config.getFolderPath());
            } catch (IOException e) {
                log.error("Error closing WatchService for: {}", config.getFolderPath(), e);
            }
        }
    }

    /**
     * Spring lifecycle callback for cleanup.
     * Called when the bean is destroyed.
     */
    @Override
    public void destroy() {
        log.info("Destroying DirectoryWatcherTask for: {}", config.getFolderPath());
        stop();
        closeWatchService();
    }
}

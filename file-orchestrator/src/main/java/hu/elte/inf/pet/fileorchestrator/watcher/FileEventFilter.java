package hu.elte.inf.pet.fileorchestrator.watcher;

import com.personaldatalake.domain.entity.WatchFolderConfig;
import com.personaldatalake.domain.utility.FileUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;

/**
 * Filters file events based on configuration rules from WatchFolderConfig.
 * Applies include/exclude patterns, file size constraints, and event type filtering.
 */
@Slf4j
@RequiredArgsConstructor
public class FileEventFilter {

    private final WatchFolderConfig config;
    private final List<PathMatcher> includeMatchers;
    private final List<PathMatcher> excludeMatchers;

    public FileEventFilter(WatchFolderConfig config, List<String> defaultExcludePatterns) {
        this.config = config;
        var fs = FileSystems.getDefault();

        this.includeMatchers = config.getIncludePatterns().stream()
                .map(pattern -> fs.getPathMatcher("glob:" + pattern))
                .toList();

        List<String> allExcludePatterns = new java.util.ArrayList<>(config.getExcludePatterns());
        if (defaultExcludePatterns != null) {
            allExcludePatterns.addAll(defaultExcludePatterns);
        }

        this.excludeMatchers = allExcludePatterns.stream()
                .map(pattern -> fs.getPathMatcher("glob:" + pattern))
                .toList();
    }

    /**
     * Determines if a file event should be processed based on all filter criteria.
     *
     * @param filePath  the path to the file
     * @param eventType the event type (ENTRY_CREATE, ENTRY_MODIFY, ENTRY_DELETE)
     * @return true if the event should be processed, false otherwise
     */
    public boolean shouldProcess(Path filePath, String eventType) {
        // 1. Check event type filter
        if (!config.getWatchEvents().contains(eventType)) {
            log.info("Event type {} not in watch events for {}", eventType, filePath);
            return false;
        }

        // 2. Check if file exists (might be deleted)
        if (!FileUtil.exists(filePath) && !"DELETE".equals(eventType)) {
            log.info("File does not exist: {}", filePath);
            return false;
        }

        // 3. Check if it's a regular file (only for existing files)
        if (FileUtil.exists(filePath) && !FileUtil.isRegularFile(filePath)) {
            log.info("Not a regular file: {}", filePath);
            return false;
        }

        // 4. Check include pattern
        if (!matchesIncludePattern(filePath)) {
            log.info("File excluded by include pattern: {}", filePath);
            return false;
        }

        // 5. Check exclude pattern
        if (matchesExcludePattern(filePath)) {
            log.info("File excluded by exclude pattern: {}", filePath);
            return false;
        }

        // 6. Check file size (only for existing files)
        if (FileUtil.exists(filePath) && !matchesSizeConstraints(filePath)) {
            log.info("File excluded by size constraints: {}", filePath);
            return false;
        }

        return true;
    }

    /**
     * Simplified method for checking if a path should be processed (assumes CREATE event).
     *
     * @param filePath the path to check
     * @return true if the path should be processed
     */
    public boolean shouldProcessPath(Path filePath) {
        return shouldProcess(filePath, "ENTRY_CREATE");
    }

    private boolean matchesIncludePattern(Path filePath) {
        if (includeMatchers.isEmpty()) {
            return true;
        }

        Path fileName = filePath.getFileName();
        return includeMatchers.stream()
                .anyMatch(matcher -> matcher.matches(fileName));
    }

    private boolean matchesExcludePattern(Path filePath) {
        if (excludeMatchers.isEmpty()) {
            return false;
        }

        Path fileName = filePath.getFileName();
        return excludeMatchers.stream()
                .anyMatch(matcher -> matcher.matches(fileName));
    }

    private boolean matchesSizeConstraints(Path filePath) {
        FileUtil.PathValidationResult validation = FileUtil.validateFileSize(
                filePath,
                config.getMinFileSizeBytes(),
                config.getMaxFileSizeBytes()
        );

        if (!validation.isValid()) {
            log.debug(validation.getErrorMessage());
        }

        return validation.isValid();
    }
}

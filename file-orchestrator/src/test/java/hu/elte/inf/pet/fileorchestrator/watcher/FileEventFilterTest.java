package hu.elte.inf.pet.fileorchestrator.watcher;

import com.personaldatalake.domain.entity.WatchFolderConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileEventFilterTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldProcess_shouldExcludeDefaultPatterns() throws IOException {
        // Given
        WatchFolderConfig config = WatchFolderConfig.builder()
                .folderPath(tempDir.toString())
                .excludePatterns(Collections.emptyList()) // No custom excludes
                .includePatterns(List.of("*"))
                .watchEvents(List.of("ENTRY_CREATE"))
                .minFileSizeBytes(0L)
                .build();

        // This is how it is currently instantiated (with defaults)
        List<String> defaultExcludePatterns = List.of(".DS_Store");
        FileEventFilter filter = new FileEventFilter(config, defaultExcludePatterns);

        // Create the file so it passes existence check
        Path dsStorePath = tempDir.resolve(".DS_Store");
        Files.createFile(dsStorePath);

        // When
        boolean result = filter.shouldProcess(dsStorePath, "ENTRY_CREATE");

        // Then
        // NEW BEHAVIOR (FIXED): it should return false because default patterns are applied
        assertFalse(result, "It should NOT process .DS_Store because default patterns are applied");
    }
}
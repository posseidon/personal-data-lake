# Usage Example: Default Exclude Patterns

## Basic Usage

### 1. Using Default Patterns

```java
@Service
@RequiredArgsConstructor
public class WatchFolderSetupService {

    private final FileWatcherProperties fileWatcherProperties;
    private final WatchFolderConfigRepository repository;

    public void setupDefaultWatcher(String folderPath, String machineId) {
        WatchFolderConfig config = WatchFolderConfig.builder()
            .folderPath(folderPath)
            .folderAlias("My Files")
            .machineId(machineId)
            .isEnabled(true)
            .isRecursive(true)

            // Apply default exclude patterns
            .excludePatterns(fileWatcherProperties.getDefaultExcludePatterns())

            .includePatterns(List.of("*"))
            .watchEvents(List.of("CREATE", "MODIFY", "DELETE"))
            .build();

        repository.save(config);
    }
}
```

### 2. Adding Custom Patterns

```java
public void setupCustomWatcher(String folderPath, String machineId) {
    // Start with default patterns
    List<String> excludePatterns = new ArrayList<>(
        fileWatcherProperties.getDefaultExcludePatterns()
    );

    // Add application-specific patterns
    excludePatterns.add("*.log");
    excludePatterns.add("*.cache");
    excludePatterns.add("draft_*");

    WatchFolderConfig config = WatchFolderConfig.builder()
        .folderPath(folderPath)
        .machineId(machineId)
        .excludePatterns(excludePatterns)
        .includePatterns(List.of("*"))
        .build();

    repository.save(config);
}
```

### 3. Using Only Custom Patterns (No Defaults)

```java
public void setupMinimalWatcher(String folderPath, String machineId) {
    // Don't use defaults, specify only what you need
    WatchFolderConfig config = WatchFolderConfig.builder()
        .folderPath(folderPath)
        .machineId(machineId)
        .excludePatterns(List.of("*.tmp", "*.log")) // Only these
        .includePatterns(List.of("*"))
        .build();

    repository.save(config);
}
```

### 4. Selective File Types Only

```java
public void setupSelectiveWatcher(String folderPath, String machineId) {
    WatchFolderConfig config = WatchFolderConfig.builder()
        .folderPath(folderPath)
        .machineId(machineId)

        // Include ONLY specific file types
        .includePatterns(List.of("*.pdf", "*.docx", "*.xlsx"))

        // Still exclude temp files
        .excludePatterns(fileWatcherProperties.getDefaultExcludePatterns())

        .build();

    repository.save(config);
}
```

## REST API Example

### Controller to View Patterns

```java
@RestController
@RequestMapping("/api/watcher")
@RequiredArgsConstructor
public class WatcherConfigController {

    private final FileWatcherProperties fileWatcherProperties;

    @GetMapping("/default-exclude-patterns")
    public List<String> getDefaultExcludePatterns() {
        return fileWatcherProperties.getDefaultExcludePatterns();
    }
}
```

**Response:**
```json
[
  "*.tmp",
  "*.temp",
  "~$*",
  ".~lock.*",
  ".DS_Store",
  "Thumbs.db",
  "desktop.ini",
  ".Spotlight-V100",
  ".Trashes",
  "*.lock",
  "*.lck",
  "*.bak",
  "*.backup",
  "*~",
  "*.swp",
  "*.swo",
  ".*.swp"
]
```

## Complete Example

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class FileWatcherInitializationService {

    private final FileWatcherProperties fileWatcherProperties;
    private final WatchFolderConfigRepository repository;
    private final MachineIdentity machineIdentity;

    @PostConstruct
    public void initializeWatcher() {
        String machineId = machineIdentity.loadOrCreate().toString();
        String basePath = fileWatcherProperties.getConfigs().getBasePath();

        // Check if config already exists
        Optional<WatchFolderConfig> existing = repository
            .findByMachineId(machineId)
            .stream()
            .findFirst();

        if (existing.isEmpty()) {
            createWatchFolderConfig(basePath, machineId);
        } else {
            log.info("Watch folder config already exists for machine: {}", machineId);
        }
    }

    private void createWatchFolderConfig(String basePath, String machineId) {
        // Get default exclude patterns
        List<String> excludePatterns = new ArrayList<>(
            fileWatcherProperties.getDefaultExcludePatterns()
        );

        // Add any additional custom patterns
        excludePatterns.add("*.log");

        WatchFolderConfig config = WatchFolderConfig.builder()
            .folderPath(basePath)
            .folderAlias("Ingestion Folder")
            .description("Main ingestion directory")
            .machineId(machineId)
            .isEnabled(true)
            .isRecursive(true)
            .excludePatterns(excludePatterns)
            .includePatterns(List.of("*"))
            .watchEvents(List.of("CREATE", "MODIFY", "DELETE"))
            .minFileSizeBytes(1024L)        // Skip files < 1KB
            .maxFileSizeBytes(100_000_000L) // Skip files > 100MB
            .processingPriority(5)
            .scanIntervalSeconds(60)
            .debounceDelayMs(500)
            .build();

        repository.save(config);

        log.info("Created watch folder config for: {}", basePath);
        log.info("Excluding {} patterns", excludePatterns.size());
    }
}
```

## Testing Patterns

```java
@SpringBootTest
@RequiredArgsConstructor
class FileWatcherPatternsTest {

    private final FileWatcherProperties fileWatcherProperties;

    @Test
    void testDefaultPatternsLoaded() {
        List<String> patterns = fileWatcherProperties.getDefaultExcludePatterns();

        assertThat(patterns).isNotEmpty();
        assertThat(patterns).contains("*.tmp", ".DS_Store", "~$*");
    }

    @Test
    void testPatternMatching() {
        List<String> patterns = fileWatcherProperties.getDefaultExcludePatterns();

        FileSystem fs = FileSystems.getDefault();
        PathMatcher[] matchers = patterns.stream()
            .map(p -> fs.getPathMatcher("glob:" + p))
            .toArray(PathMatcher[]::new);

        // Test files that should be excluded
        assertPatternMatches(matchers, "temp.tmp", true);
        assertPatternMatches(matchers, ".DS_Store", true);
        assertPatternMatches(matchers, "~$Document.docx", true);

        // Test files that should NOT be excluded
        assertPatternMatches(matchers, "document.pdf", false);
        assertPatternMatches(matchers, "photo.jpg", false);
    }

    private void assertPatternMatches(PathMatcher[] matchers, String filename, boolean shouldMatch) {
        Path path = Path.of(filename);
        boolean matches = Arrays.stream(matchers)
            .anyMatch(m -> m.matches(path.getFileName()));

        assertThat(matches).isEqualTo(shouldMatch);
    }
}
```

## Configuration Override

### Via Environment Variable

```yaml
file-watcher:
  default-exclude-patterns:
    - "*.tmp"
    - "*.temp"
    - "${CUSTOM_EXCLUDE_PATTERN:*.log}"
```

### Via Application Properties

```properties
file-watcher.default-exclude-patterns[0]=*.tmp
file-watcher.default-exclude-patterns[1]=*.temp
file-watcher.default-exclude-patterns[2]=~$*
file-watcher.default-exclude-patterns[3]=.DS_Store
```

## What Gets Excluded

With default patterns, these files are **excluded**:

- ✅ `temp.tmp`, `data.temp` - Temporary files
- ✅ `~$Document.docx` - Office temp files
- ✅ `.DS_Store`, `Thumbs.db` - System metadata
- ✅ `file.lock`, `database.lck` - Lock files
- ✅ `backup.bak`, `document.txt~` - Backup files
- ✅ `.file.swp` - Editor swap files

These files are **processed**:

- ✅ `document.pdf`
- ✅ `photo.jpg`
- ✅ `spreadsheet.xlsx`
- ✅ `presentation.pptx`
- ✅ `script.py`
- ✅ `archive.zip`
- ✅ `video.mp4`

## See Also

- [DEFAULT_EXCLUDE_PATTERNS.md](DEFAULT_EXCLUDE_PATTERNS.md) - Complete documentation
- [FileCategory.java](../domain/src/main/java/com/personaldatalake/domain/enums/FileCategory.java) - File categorization
- [FileEventFilter.java](../file-orchestrator/src/main/java/hu/elte/inf/pet/fileorchestrator/watcher/FileEventFilter.java) - Pattern implementation

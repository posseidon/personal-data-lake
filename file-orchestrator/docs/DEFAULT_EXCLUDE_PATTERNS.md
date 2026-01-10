# Default Exclude Patterns

## Overview

The File Orchestrator automatically excludes common temporary and system files from processing. These patterns are defined in `application.yml` and can be accessed programmatically via `FileWatcherProperties`.

## Default Patterns

The following file patterns are excluded by default:

### Temporary Files
- `*.tmp` - Generic temporary files
- `*.temp` - Temporary files with .temp extension
- `*.swp` - Vim swap files
- `*.swo` - Vim swap files (alternative)
- `.*.swp` - Hidden swap files

### Office Application Temp Files
- `~$*` - Microsoft Office temporary files (e.g., `~$Document.docx`)
- `.~lock.*` - LibreOffice lock files

### System Files
- `.DS_Store` - macOS Finder metadata
- `Thumbs.db` - Windows thumbnail cache
- `desktop.ini` - Windows folder configuration
- `.Spotlight-V100` - macOS Spotlight index
- `.Trashes` - macOS trash folder

### Lock Files
- `*.lock` - Generic lock files
- `*.lck` - Lock files with .lck extension

### Backup Files
- `*.bak` - Backup files
- `*.backup` - Backup files with .backup extension
- `*~` - Backup suffix (common in Unix/Linux editors)

## Configuration

Patterns are defined in `application.yml`:

```yaml
file-watcher:
  default-exclude-patterns:
    - "*.tmp"
    - "*.temp"
    - "~$*"
    # ... more patterns
```

## Usage

### Accessing Default Patterns in Code

```java
@Autowired
private FileWatcherProperties fileWatcherProperties;

// Get default exclude patterns
List<String> defaultPatterns = fileWatcherProperties.getDefaultExcludePatterns();
```

### Using with WatchFolderConfig

```java
WatchFolderConfig config = WatchFolderConfig.builder()
    .folderPath("/data/files")
    .excludePatterns(fileWatcherProperties.getDefaultExcludePatterns())
    .includePatterns(List.of("*"))
    .isEnabled(true)
    .isRecursive(true)
    .build();
```

### Combining with Custom Patterns

```java
List<String> excludePatterns = new ArrayList<>(
    fileWatcherProperties.getDefaultExcludePatterns()
);

// Add custom patterns
excludePatterns.add("*.log");
excludePatterns.add("draft_*");
excludePatterns.add("temp/**");

WatchFolderConfig config = WatchFolderConfig.builder()
    .folderPath("/data/files")
    .excludePatterns(excludePatterns)
    .build();
```

### Using Only Specific Patterns

```java
// Start fresh without defaults
WatchFolderConfig config = WatchFolderConfig.builder()
    .folderPath("/data/files")
    .excludePatterns(List.of("*.tmp", "*.log")) // Only exclude these
    .includePatterns(List.of("*.pdf", "*.docx")) // Only include these
    .build();
```

## Pattern Syntax

Uses glob pattern syntax:

| Pattern | Matches | Example |
|---------|---------|---------|
| `*.tmp` | Files ending with .tmp | `file.tmp`, `data.tmp` |
| `~$*` | Files starting with ~$ | `~$Document.docx` |
| `.DS_Store` | Exact filename | `.DS_Store` |
| `temp_*` | Files starting with temp_ | `temp_backup.zip` |
| `*~` | Files ending with ~ | `document.txt~` |
| `.*.swp` | Hidden files ending with .swp | `.file.swp` |

## Why These Patterns?

### Temporary Files
Temporary files are transient and not intended for permanent storage. Processing them wastes resources and may cause issues when they're deleted mid-processing.

### System Files
System metadata files (like `.DS_Store`, `Thumbs.db`) are automatically created by operating systems and contain no user data worth archiving.

### Lock Files
Lock files indicate that a file is in use by an application. They're automatically deleted when the application closes and should not be processed.

### Backup Files
Backup files created by editors and applications are duplicates of existing files and typically don't need separate processing.

## Filtering Pipeline

```
File Detected → FileEventFilter (pattern) → FileCategory (MIME) → Processing
                     ↓                              ↓
              Exclude by pattern          Categorize by content
```

1. **FileEventFilter** applies these patterns BEFORE MIME detection
2. Files matching patterns are excluded immediately (no I/O)
3. Remaining files proceed to MIME detection and categorization
4. Files with `FileCategory.OTHER` can be handled separately

## Customization

### Adding Global Patterns

Edit `application.yml`:

```yaml
file-watcher:
  default-exclude-patterns:
    - "*.tmp"
    - "*.temp"
    # Add your custom patterns
    - "*.log"
    - "*.cache"
```

### Environment-Specific Patterns

Use environment variables or profiles:

```yaml
file-watcher:
  default-exclude-patterns:
    - "*.tmp"
    - "~$*"
    # Development-only exclusions
    - "${DEV_EXCLUDE_PATTERNS:}"
```

## Performance Impact

Using exclude patterns significantly improves performance:

- ✅ **Reduced I/O**: Excluded files skip MIME detection
- ✅ **Faster scanning**: Fewer files to process during directory walks
- ✅ **Lower storage**: Unwanted files never enter the database
- ✅ **Better accuracy**: Filters out noise from actual content

## Troubleshooting

### Pattern Not Working

1. **Check syntax**: Use glob patterns, not regex
   - ✅ `*.tmp` (correct)
   - ❌ `.*\.tmp` (wrong - this is regex)

2. **Case sensitivity**: Patterns are case-sensitive on Linux/macOS
   - May need both `*.TMP` and `*.tmp`

3. **Test patterns**: Enable debug logging
   ```yaml
   logging:
     level:
       hu.elte.inf.pet.fileorchestrator.watcher.FileEventFilter: DEBUG
   ```

### Files Still Being Processed

If excluded files are still processed:

1. Verify the pattern is in `excludePatterns` list
2. Check that `includePatterns` isn't overriding
3. Ensure pattern matches filename (not full path)
4. Check for typos in pattern

## Examples

### Basic Setup

```java
@Service
@RequiredArgsConstructor
public class WatchFolderSetupService {

    private final FileWatcherProperties fileWatcherProperties;
    private final WatchFolderConfigRepository repository;

    public void setupWatcher(String folderPath, String machineId) {
        WatchFolderConfig config = WatchFolderConfig.builder()
            .folderPath(folderPath)
            .machineId(machineId)
            .excludePatterns(fileWatcherProperties.getDefaultExcludePatterns())
            .includePatterns(List.of("*"))
            .isEnabled(true)
            .isRecursive(true)
            .build();

        repository.save(config);
    }
}
```

### With Additional Patterns

```java
public void setupWatcherWithCustomExclusions(String folderPath, String machineId) {
    List<String> excludePatterns = new ArrayList<>(
        fileWatcherProperties.getDefaultExcludePatterns()
    );

    // Add application-specific exclusions
    excludePatterns.add("*.log");
    excludePatterns.add("cache/**");
    excludePatterns.add("*_draft.*");

    WatchFolderConfig config = WatchFolderConfig.builder()
        .folderPath(folderPath)
        .machineId(machineId)
        .excludePatterns(excludePatterns)
        .includePatterns(List.of("*"))
        .build();

    repository.save(config);
}
```

### REST API to View Patterns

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

## See Also

- [FileCategory.java](../domain/src/main/java/com/personaldatalake/domain/enums/FileCategory.java) - File type categorization
- [FileEventFilter.java](../file-orchestrator/src/main/java/hu/elte/inf/pet/fileorchestrator/watcher/FileEventFilter.java) - Pattern filtering implementation
- [WatchFolderConfig.java](../domain/src/main/java/com/personaldatalake/domain/entity/WatchFolderConfig.java) - Configuration entity

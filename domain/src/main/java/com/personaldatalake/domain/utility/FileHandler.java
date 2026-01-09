package com.personaldatalake.domain.utility;

import com.personaldatalake.domain.enums.FileCategory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.tika.Tika;
import org.apache.tika.config.TikaConfig;
import org.apache.tika.exception.TikaException;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class FileHandler {

    private final Path path;
    private final Tika tika;

    public FileHandler(String filePath) throws IOException {
        log.debug("Initializing FileHandler with path: {}", filePath);

        // Initialize Tika with custom configuration
        Tika tikaInstance;
        try {
            TikaConfig config = new TikaConfig(getClass().getClassLoader().getResourceAsStream("tika-config.xml"));
            tikaInstance = new Tika(config);
            log.debug("Tika initialized with custom configuration");
        } catch (TikaException | IOException | SAXException e) {
            log.warn("Failed to load custom Tika configuration, using default: {}", e.getMessage());
            tikaInstance = new Tika();
        }
        this.tika = tikaInstance;

        this.path = Paths.get(filePath);
        if (!path.isAbsolute()) {
            log.error("File path must be absolute: {}", filePath);
            throw new IllegalArgumentException("File path must be absolute: " + filePath);
        }
        if (!Files.exists(path)) {
            log.error("File does not exist: {}", filePath);
            throw new IllegalArgumentException("File does not exist: " + filePath);
        }
        if (!Files.isDirectory(path)) {
            log.error("Path is not a directory: {}", filePath);
            throw new IllegalArgumentException("Path is not a directory: " + filePath);
        }

        log.info("FileHandler initialized successfully for directory: {}", path);
    }

    public Map<FileCategory, List<Pair<Path, String>>> processFiles() {
        log.info("Starting file processing for directory: {}", path);

        List<Path> files = listAllFiles(path);
        log.info("Found {} files to process", files.size());

        Map<FileCategory, List<Pair<Path, String>>> fileCategories = categorizeFiles(files);
        log.info("Files categorized into {} categories", fileCategories.size());
        return fileCategories;
    }

    /**
     * Categorizes files based on their MIME type.
     *
     * @param files the list of file paths to categorize
     * @return a map where keys are FileCategory and values are lists of file path and MIME type pairs
     */
    private Map<FileCategory, List<Pair<Path, String>>> categorizeFiles(List<Path> files) {
        log.debug("Categorizing {} files", files.size());

        return files.stream()
                .map(file -> {
                    String mimeType;
                    try {
                        mimeType = tika.detect(file);
                    } catch (IOException e) {
                        mimeType = "UNKNOWN";
                    }
                    FileCategory category = FileCategory.fromMimeType(mimeType);
                    return Pair.of(category, Pair.of(file, mimeType));
                })
                .collect(Collectors.groupingBy(
                        Pair::getLeft,
                        Collectors.mapping(Pair::getRight, Collectors.toList())
                ));
    }

    /**
     * Lists all files in the directory and its subdirectories.
     *
     * @param start the directory to list files from
     * @return a list of file paths
     */
    private List<Path> listAllFiles(Path start) {
        List<Path> result = new java.util.ArrayList<>();
        walkSafe(start, result);
        return result;
    }

    private void walkSafe(Path dir, List<Path> result) {
        try (var stream = Files.list(dir)) {
            for (Path entry : (Iterable<Path>) stream::iterator) {
                try {
                    if (Files.isDirectory(entry)) {
                        log.trace("Entering directory: {}", entry);
                        walkSafe(entry, result);
                    } else if (Files.isRegularFile(entry)) {
                        result.add(entry);
                        log.trace("Found file: {}", entry);
                    }
                } catch (Exception e) {
                    log.debug("Skipping entry {} due to exception: {}", entry, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.debug("Skipping directory {} due to exception: {}", dir, e.getMessage());
        }
    }
}

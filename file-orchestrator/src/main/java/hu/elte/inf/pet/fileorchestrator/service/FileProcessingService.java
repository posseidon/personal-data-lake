package hu.elte.inf.pet.fileorchestrator.service;

import com.personaldatalake.domain.entity.FileProcessingRecord;
import com.personaldatalake.domain.enums.StageStatus;
import com.personaldatalake.domain.utility.FileUtil;
import hu.elte.inf.pet.fileorchestrator.repository.FileProcessingRecordRepository;
import hu.elte.inf.pet.fileorchestrator.watcher.FileEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Service for processing file events and managing FileProcessingRecord entries.
 * Handles CREATE, MODIFY, and DELETE events detected by the File Watcher.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FileProcessingService {

    private final FileProcessingRecordRepository fileProcessingRecordRepository;
    private final FileRecordFactory fileRecordFactory;

    /**
     * Processes a file event by delegating to the appropriate handler.
     * Listens for FileEvent published through Spring's event system.
     * Async execution prevents blocking the event publisher.
     *
     * @param event the file event to process
     */
    @EventListener
    @Async
    @Transactional
    public void processFileEvent(FileEvent event) {
        Path filePath = event.getFilePath();
        String eventType = event.getEventType();

        try {
            switch (eventType) {
                case "ENTRY_CREATE" -> handleCreate(filePath, event);
                case "ENTRY_MODIFY" -> handleModify(filePath, event);
                case "ENTRY_DELETE" -> handleDelete(filePath, event);
                default -> log.warn("Unknown event type: {} for file: {}", eventType, filePath);
            }
        } catch (Exception e) {
            log.error("Failed to process file event {} for: {}", eventType, filePath, e);
        }
    }

    /**
     * Handles CREATE events by creating a new FileProcessingRecord if the file doesn't already exist.
     */
    private void handleCreate(Path filePath, FileEvent event) throws IOException {
        String absolutePath = filePath.toAbsolutePath().toString();

        // Check if file already exists in database
        if (fileProcessingRecordRepository.existsByFilePath(absolutePath)) {
            log.debug("File already in database, skipping: {}", absolutePath);
            return;
        }

        // Create new record
        FileProcessingRecord processingRecord = fileRecordFactory.createRecord(filePath, event.getConfig().getId());
        fileProcessingRecordRepository.save(processingRecord);
        log.info("Queued new file: {} (category: {}, size: {} bytes)",
                absolutePath, processingRecord.getFileCategory(), processingRecord.getFileSizeBytes());
    }

    /**
     * Handles MODIFY events by updating the file record if the hash has changed.
     * Per user preference: updates in-place and preserves current pipeline stage.
     */
    private void handleModify(Path filePath, FileEvent event) throws IOException {
        String absolutePath = filePath.toAbsolutePath().toString();

        // Find existing record
        Optional<FileProcessingRecord> existingRecord =
                fileProcessingRecordRepository.findByFilePath(absolutePath);

        if (existingRecord.isEmpty()) {
            // File modified but not in database - treat as create
            log.debug("Modified file not in database, treating as CREATE: {}", absolutePath);
            handleCreate(filePath, event);
            return;
        }

        // Calculate new hash and check if content changed
        String newHash = FileUtil.calculateFileSha256(filePath.toAbsolutePath());
        FileProcessingRecord record = existingRecord.get();

        if (newHash.equals(record.getFileHashSha256())) {
            log.debug("File modified but hash unchanged, skipping: {}", absolutePath);
            return;
        }

        // Hash changed - update record
        record.setFileHashSha256(newHash);
        record.setFileSizeBytes(Files.size(filePath));

        // Only clear error state if currently failed
        if (record.getStageStatus() == StageStatus.FAILED) {
            record.setRetryCount(0);
            record.setLastErrorMessage(null);
            log.info("File modified and was in FAILED state, cleared retry count: {}", absolutePath);
        }

        // Note: We preserve currentStage and stageStatus as per user preference
        fileProcessingRecordRepository.save(record);
        log.info("File modified, updated hash and size (stage preserved): {} (stage: {})",
                absolutePath, record.getCurrentStage());
    }

    /**
     * Handles DELETE events by removing the file record from the database.
     * Per user preference: hard delete the record.
     */
    private void handleDelete(Path filePath, FileEvent event) {
        String absolutePath = filePath.toAbsolutePath().toString();

        Optional<FileProcessingRecord> existingRecord =
                fileProcessingRecordRepository.findByFilePath(absolutePath);

        if (existingRecord.isPresent()) {
            fileProcessingRecordRepository.delete(existingRecord.get());
            log.info("File deleted, removed from database: {}", absolutePath);
        } else {
            log.debug("Deleted file not in database: {}", absolutePath);
        }
    }
}

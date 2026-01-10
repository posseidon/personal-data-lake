package hu.elte.inf.pet.fileorchestrator.service;

import com.personaldatalake.domain.entity.FileProcessingRecord;
import com.personaldatalake.domain.entity.WatchFolderConfig;
import com.personaldatalake.domain.enums.FileCategory;
import com.personaldatalake.domain.enums.StageStatus;
import com.personaldatalake.domain.utility.FileHandler;
import com.personaldatalake.domain.utility.MachineIdentity;
import hu.elte.inf.pet.fileorchestrator.config.FileWatcherProperties;
import hu.elte.inf.pet.fileorchestrator.repository.FileProcessingRecordRepository;
import hu.elte.inf.pet.fileorchestrator.repository.WatchFolderConfigRepository;
import hu.elte.inf.pet.fileorchestrator.watcher.FileEventFilter;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

import static hu.elte.inf.pet.fileorchestrator.constants.ErrorMessage.FAILED_TO_QUEUE_FILE;
import static hu.elte.inf.pet.fileorchestrator.constants.ErrorMessage.STARTUP_SCAN_FAILED;
import static hu.elte.inf.pet.fileorchestrator.constants.LogMessage.*;

@Slf4j
@Service
@Transactional(readOnly = true)
public class StartupScannerService {

    private final FileProcessingRecordRepository fileProcessingRecordRepository;
    private final FileWatcherProperties fileWatcherProperties;
    private final FileRecordFactory fileRecordFactory;
    private final FileEventFilter fileEventFilter;

    public StartupScannerService(final WatchFolderConfigRepository configRepository,
                                 FileProcessingRecordRepository fileProcessingRecordRepository,
                                 FileWatcherProperties fileWatcherProperties,
                                 FileRecordFactory fileRecordFactory) {
        this.fileProcessingRecordRepository = fileProcessingRecordRepository;
        this.fileWatcherProperties = fileWatcherProperties;
        this.fileRecordFactory = fileRecordFactory;

        UUID machineId = MachineIdentity.loadOrCreate();
        WatchFolderConfig watchFolderConfig =
                configRepository.findByMachineId(machineId.toString()).stream().findFirst().orElse(new WatchFolderConfig());
        this.fileEventFilter = new FileEventFilter(watchFolderConfig, fileWatcherProperties.getDefaultExcludePatterns());
    }

    @Transactional
    public void performStartupScan() {
        log.info(STARTING_STARTUP_SCAN.getMessage());

        int pendingStageCount = 0;
        int scannedCount = 0;
        int newFilesCount = 0;
        int queuedCount = 0;

        try {
            // Step 1: Query database for PENDING files
            List<FileProcessingRecord> pendingStageRecords =
                    fileProcessingRecordRepository.findByStageStatus(StageStatus.PENDING);
            Set<@NotBlank String> pendingFilePaths = pendingStageRecords.stream()
                    .map(FileProcessingRecord::getFilePath)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // Step 2: Scan filesystem for new files not in database
            FileHandler fileHandler = new FileHandler(fileWatcherProperties.getConfigs().getBasePath());
            Map<FileCategory, List<Pair<Path, String>>> fileCategoryListMap = fileHandler.processFiles();
            Set<FileProcessingRecord> newProcessingRecords = fileCategoryListMap.entrySet().stream()
                    .flatMap(entry -> {
                        FileCategory fileCategory = entry.getKey();
                        List<Pair<Path, String>> pathMimeTypePairs = entry.getValue();
                        return pathMimeTypePairs.stream()
                                .map(pathMimeTypePair -> {
                                    Path filePath = pathMimeTypePair.getKey();
                                    String mimeType = pathMimeTypePair.getValue();
                                    if (pendingFilePaths.contains(filePath.toString())) {return null;}
                                    if (!fileEventFilter.shouldProcessPath(filePath)) {return null;}
                                    try {
                                        log.debug(FOUND_NEW_FILE.getMessage(), filePath);
                                        return fileRecordFactory.createRecord(filePath, mimeType, fileCategory, null);
                                    } catch (Exception e) {
                                        log.error(FAILED_TO_QUEUE_FILE.getMessage(), filePath, e);
                                        return null;
                                    }
                                });
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            fileProcessingRecordRepository.saveAll(newProcessingRecords);
            log.info(STARTUP_SCAN_COMPLETED.getMessage(), pendingStageCount, scannedCount, newFilesCount, queuedCount);
        } catch (Exception e) {
            log.error(STARTUP_SCAN_FAILED.getMessage(), e);
        }
    }
}

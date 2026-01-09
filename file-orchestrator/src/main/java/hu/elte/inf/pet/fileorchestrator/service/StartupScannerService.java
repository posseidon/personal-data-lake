package hu.elte.inf.pet.fileorchestrator.service;

import com.personaldatalake.domain.entity.FileProcessingRecord;
import com.personaldatalake.domain.enums.FileCategory;
import com.personaldatalake.domain.enums.PipelineStage;
import com.personaldatalake.domain.enums.StageStatus;
import com.personaldatalake.domain.utility.FileHandler;
import com.personaldatalake.domain.utility.FileUtil;
import com.personaldatalake.domain.utility.MachineIdentity;
import hu.elte.inf.pet.fileorchestrator.config.FileWatcherProperties;
import hu.elte.inf.pet.fileorchestrator.repository.FileProcessingRecordRepository;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static hu.elte.inf.pet.fileorchestrator.constants.ErrorMessage.FAILED_TO_QUEUE_FILE;
import static hu.elte.inf.pet.fileorchestrator.constants.ErrorMessage.STARTUP_SCAN_FAILED;
import static hu.elte.inf.pet.fileorchestrator.constants.LogMessage.*;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StartupScannerService {

    private final FileProcessingRecordRepository fileProcessingRecordRepository;
    private final FileWatcherProperties fileWatcherProperties;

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
            String machineId = MachineIdentity.loadOrCreate().toString();
            FileHandler fileHandler = new FileHandler(fileWatcherProperties.getBasePath());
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
                                    try {
                                        log.debug(FOUND_NEW_FILE.getMessage(), filePath);
                                        return createFileRecord(filePath, machineId, fileCategory, mimeType);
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

    private FileProcessingRecord createFileRecord(Path filePath, String machineId, FileCategory fileCategory,
                                                  String mimeType) throws IOException {
        Path absolutePath = filePath.toAbsolutePath();
        String fileHashSha256 = FileUtil.calculateFileSha256(absolutePath);
        String fileName = filePath.getFileName().toString();
        String fileExtension = getFileExtension(fileName);
        long fileSize = Files.size(absolutePath);


        return FileProcessingRecord.builder()
                .filePath(absolutePath.toString())
                .fileName(fileName)
                .fileCategory(fileCategory.name())
                .mimeType(mimeType)
                .fileExtension(fileExtension)
                .fileSizeBytes(fileSize)
                .detectedByMachineId(machineId)
                .fileHashSha256(fileHashSha256)
                .currentStage(PipelineStage.IGNITION)
                .stageStatus(StageStatus.PENDING)
                .detectedAt(OffsetDateTime.now())
                .build();
    }

    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1);
        }
        return "";
    }
}

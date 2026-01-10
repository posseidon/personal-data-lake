package hu.elte.inf.pet.fileorchestrator.service;

import com.personaldatalake.domain.entity.FileProcessingRecord;
import com.personaldatalake.domain.enums.FileCategory;
import com.personaldatalake.domain.enums.PipelineStage;
import com.personaldatalake.domain.enums.StageStatus;
import com.personaldatalake.domain.utility.FileUtil;
import com.personaldatalake.domain.utility.MachineIdentity;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.UUID;

@Slf4j
@Component
public class FileRecordFactory {

    private final Tika tika = new Tika();

    /**
     * Creates a FileProcessingRecord with MIME type detection.
     *
     * @param filePath             the path of the file
     * @param sourceFolderConfigId optional source folder config ID (can be null)
     * @return the new FileProcessingRecord
     * @throws IOException if file reading fails
     */
    public FileProcessingRecord createRecord(Path filePath, UUID sourceFolderConfigId) throws IOException {
        Path absolutePath = filePath.toAbsolutePath();
        String mimeType = detectMimeType(absolutePath);
        FileCategory fileCategory = FileCategory.fromMimeType(mimeType);
        return createRecord(filePath, mimeType, fileCategory, sourceFolderConfigId);
    }

    /**
     * Creates a FileProcessingRecord with provided MIME type and category.
     *
     * @param filePath             the path of the file
     * @param mimeType             the MIME type of the file
     * @param fileCategory         the category of the file
     * @param sourceFolderConfigId optional source folder config ID (can be null)
     * @return the new FileProcessingRecord
     * @throws IOException if file reading fails
     */
    public FileProcessingRecord createRecord(Path filePath, String mimeType, FileCategory fileCategory, UUID sourceFolderConfigId) throws IOException {
        Path absolutePath = filePath.toAbsolutePath();
        UUID machineId = MachineIdentity.loadOrCreate();

        String fileHashSha256 = FileUtil.calculateFileSha256(absolutePath);
        String fileName = filePath.getFileName().toString();
        String fileExtension = FileUtil.getFileExtension(fileName);
        long fileSize = Files.size(absolutePath);

        return FileProcessingRecord.builder()
                .filePath(absolutePath.toString())
                .fileName(fileName)
                .fileCategory(fileCategory.name())
                .mimeType(mimeType)
                .fileExtension(fileExtension)
                .fileSizeBytes(fileSize)
                .detectedByMachineId(machineId.toString())
                .fileHashSha256(fileHashSha256)
                .sourceFolderConfigId(sourceFolderConfigId)
                .currentStage(PipelineStage.IGNITION)
                .stageStatus(StageStatus.PENDING)
                .detectedAt(OffsetDateTime.now())
                .build();
    }

    private String detectMimeType(Path path) {
        try {
            return tika.detect(path);
        } catch (IOException e) {
            log.warn("Failed to detect MIME type for {}, using default", path, e);
            return "application/octet-stream";
        }
    }
}
package com.personaldatalake.domain.entity;

import com.personaldatalake.domain.enums.PipelineStage;
import com.personaldatalake.domain.enums.StageStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "file_processing_record", indexes = {
    @Index(name = "idx_file_hash", columnList = "file_hash_sha256"),
    @Index(name = "idx_machine_id", columnList = "detected_by_machine_id"),
    @Index(name = "idx_current_stage", columnList = "current_stage")
})
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileProcessingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Column(name = "file_path", nullable = false)
    private String filePath;

    @NotBlank
    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_extension")
    private String fileExtension;

    @NotNull
    @Column(name = "file_size_bytes", nullable = false)
    private Long fileSizeBytes;

    @Column(name = "file_hash_sha256")
    private String fileHashSha256;

    @Column(name = "mime_type")
    private String mimeType;

    @Column(name = "file_category")
    private String fileCategory;

    @Column(name = "source_folder_config_id")
    private UUID sourceFolderConfigId;

    @Column(name = "detected_by_machine_id")
    private String detectedByMachineId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "current_stage", nullable = false, columnDefinition = "character varying DEFAULT 'IGNITION'")
    @Builder.Default
    private PipelineStage currentStage = PipelineStage.IGNITION;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "stage_status", nullable = false, columnDefinition = "character varying DEFAULT 'PENDING'")
    @Builder.Default
    private StageStatus stageStatus = StageStatus.PENDING;

    @Column(name = "ignition_started_at")
    private OffsetDateTime ignitionStartedAt;

    @Column(name = "ignition_completed_at")
    private OffsetDateTime ignitionCompletedAt;

    @Column(name = "queue_message_id")
    private Long queueMessageId;

    @Column(name = "queued_at")
    private OffsetDateTime queuedAt;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "max_retries")
    @Builder.Default
    private Integer maxRetries = 3;

    @Column(name = "last_error_message", columnDefinition = "text")
    private String lastErrorMessage;

    @Column(name = "detected_at")
    private OffsetDateTime detectedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "file_metadata", columnDefinition = "jsonb DEFAULT '{}'")
    @Builder.Default
    private Map<String, Object> fileMetadata = Map.of();

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (detectedAt == null) {
            detectedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        FileProcessingRecord that = (FileProcessingRecord) o;

        if (detectedByMachineId != null ? !detectedByMachineId.equals(that.detectedByMachineId) : that.detectedByMachineId != null)
            return false;
        if (filePath != null ? !filePath.equals(that.filePath) : that.filePath != null) return false;
        if (fileName != null ? !fileName.equals(that.fileName) : that.fileName != null) return false;
        if (fileExtension != null ? !fileExtension.equals(that.fileExtension) : that.fileExtension != null)
            return false;
        if (fileSizeBytes != null ? !fileSizeBytes.equals(that.fileSizeBytes) : that.fileSizeBytes != null)
            return false;
        if (fileHashSha256 != null ? !fileHashSha256.equals(that.fileHashSha256) : that.fileHashSha256 != null)
            return false;
        if (fileCategory != null ? !fileCategory.equals(that.fileCategory) : that.fileCategory != null)
            return false;
        return mimeType != null ? mimeType.equals(that.mimeType) : that.mimeType == null;
    }

    @Override
    public int hashCode() {
        int result = detectedByMachineId != null ? detectedByMachineId.hashCode() : 0;
        result = 31 * result + (filePath != null ? filePath.hashCode() : 0);
        result = 31 * result + (fileName != null ? fileName.hashCode() : 0);
        result = 31 * result + (fileExtension != null ? fileExtension.hashCode() : 0);
        result = 31 * result + (fileSizeBytes != null ? fileSizeBytes.hashCode() : 0);
        result = 31 * result + (fileHashSha256 != null ? fileHashSha256.hashCode() : 0);
        result = 31 * result + (fileCategory != null ? fileCategory.hashCode() : 0);
        result = 31 * result + (mimeType != null ? mimeType.hashCode() : 0);
        return result;
    }
}

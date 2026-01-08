package com.personaldatalake.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "pipeline_stage_log", indexes = {
    @Index(name = "idx_file_record_id", columnList = "file_processing_record_id"),
    @Index(name = "idx_stage", columnList = "stage"),
    @Index(name = "idx_status", columnList = "status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PipelineStageLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Column(name = "file_processing_record_id", nullable = false)
    private UUID fileProcessingRecordId;

    @NotBlank
    @Column(nullable = false)
    private String stage;

    @NotNull
    @Column(name = "stage_sequence", nullable = false)
    private Integer stageSequence;

    @NotBlank
    @Column(nullable = false)
    private String status;

    @NotBlank
    @Column(name = "executed_by_machine_id", nullable = false)
    private String executedByMachineId;

    @NotNull
    @Column(name = "started_at", nullable = false)
    private OffsetDateTime startedAt;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "computed_hash")
    private String computedHash;

    @Column(name = "detected_mime_type")
    private String detectedMimeType;

    @Column(name = "detected_category")
    private String detectedCategory;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb DEFAULT '{}'")
    @Builder.Default
    private Map<String, Object> metrics = Map.of();

    @PrePersist
    protected void onCreate() {
        if (startedAt == null) {
            startedAt = OffsetDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (completedAt != null && startedAt != null && durationMs == null) {
            durationMs = java.time.Duration.between(startedAt, completedAt).toMillis();
        }
    }
}

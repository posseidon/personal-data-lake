package com.personaldatalake.domain.event;

import com.personaldatalake.domain.enums.PipelineStage;
import com.personaldatalake.domain.enums.StageStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Event published when a file processing stage changes state.
 * Used for tracking progress through the pipeline (IGNITION -> BRONZE -> SILVER -> GOLD -> COMPLETED).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileProcessingEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private UUID fileProcessingRecordId;

    private String fileName;

    private String filePath;

    private PipelineStage currentStage;

    private PipelineStage previousStage;

    private StageStatus status;

    private String executedByMachineId;

    private OffsetDateTime timestamp;

    private Long durationMs;

    private String errorMessage;

    private Map<String, Object> metadata;
}

package com.personaldatalake.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Event published when a file is first detected and enters the processing pipeline (IGNITION stage).
 * This event is typically used as a queue message payload.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileIgnitedEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private UUID fileProcessingRecordId;

    private String filePath;

    private String fileName;

    private String fileExtension;

    private Long fileSizeBytes;

    private String fileHashSha256;

    private String mimeType;

    private String fileCategory;

    private UUID sourceFolderConfigId;

    private String detectedByMachineId;

    private OffsetDateTime detectedAt;

    private OffsetDateTime ignitedAt;

    private Integer priority;
}

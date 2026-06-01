package com.personaldatalake.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "watch_folder_config")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WatchFolderConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Column(name = "folder_path", nullable = false)
    private String folderPath;

    @Column(name = "folder_alias")
    private String folderAlias;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "machine_id")
    private String machineId;

    @Column(name = "is_enabled", nullable = false)
    @Builder.Default
    private Boolean isEnabled = true;

    @Column(name = "is_recursive", nullable = false)
    @Builder.Default
    private Boolean isRecursive = false;

    @Column(name = "watch_events", columnDefinition = "text[] DEFAULT ARRAY['ENTRY_CREATE', 'ENTRY_MODIFY']")
    @Builder.Default
    private List<String> watchEvents = List.of("ENTRY_CREATE", "ENTRY_MODIFY");

    @Column(name = "include_patterns", columnDefinition = "text[] DEFAULT ARRAY['*']")
    @Builder.Default
    private List<String> includePatterns = List.of("*");

    @Column(name = "exclude_patterns", columnDefinition = "character varying(255)[] DEFAULT ARRAY[]::character " +
            "varying(255)[]")
    @Builder.Default
    private List<String> excludePatterns = List.of();

    @Column(name = "min_file_size_bytes")
    @Builder.Default
    private Long minFileSizeBytes = 0L;

    @Column(name = "max_file_size_bytes")
    private Long maxFileSizeBytes;

    @Column(name = "processing_priority")
    @Builder.Default
    private Integer processingPriority = 5;

    @Column(name = "scan_interval_seconds")
    @Builder.Default
    private Integer scanIntervalSeconds = 60;

    @Column(name = "debounce_delay_ms")
    @Builder.Default
    private Integer debounceDelayMs = 500;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}

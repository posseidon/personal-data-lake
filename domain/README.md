# Domain Module

Shared domain module containing core entities, enums, events, and utilities for the Personal Data Lake system.

## Overview

The `domain` module serves as the central data model and shared contracts across all services in the Personal Data Lake ecosystem. It defines JPA entities, domain events, enumerations, and utility classes that ensure consistency across distributed components.

## Module Structure

```
domain/
├── entity/              # JPA entities
│   ├── FileProcessingRecord.java
│   ├── MachineRegistration.java
│   ├── PipelineStageLog.java
│   └── WatchFolderConfig.java
├── enums/               # Domain enumerations
│   ├── FileCategory.java
│   ├── MachineStatus.java
│   ├── PipelineStage.java
│   ├── StageStatus.java
│   └── WatchEventType.java
├── event/               # Domain events
│   ├── FileIgnitedEvent.java
│   └── FileProcessingEvent.java
└── utility/             # Shared utilities
    ├── FileHandler.java
    ├── FileUtil.java
    └── MachineIdentity.java
```

## Entities

### FileProcessingRecord

Tracks the complete lifecycle of a file through the processing pipeline.

**Key Fields:**
- `id`: Unique identifier (UUID)
- `filePath`, `fileName`, `fileExtension`: File location and metadata
- `fileSizeBytes`: File size in bytes
- `fileHashSha256`: SHA-256 hash for deduplication
- `mimeType`, `fileCategory`: Content type classification
- `currentStage`: Current pipeline stage (IGNITION → BRONZE → SILVER → GOLD → COMPLETED)
- `stageStatus`: Status of current stage (PENDING, IN_PROGRESS, COMPLETED, FAILED)
- `fileMetadata`: JSON metadata (JSONB in PostgreSQL)
- Retry tracking: `retryCount`, `maxRetries`, `lastErrorMessage`

**Indexes:**
- `idx_file_hash`: On `file_hash_sha256` for deduplication checks
- `idx_machine_id`: On `detected_by_machine_id` for machine-specific queries
- `idx_current_stage`: On `current_stage` for pipeline filtering

### MachineRegistration

Represents a machine/instance running the file orchestrator service.

**Key Fields:**
- `machineId`: Unique machine identifier (UUID string)
- `machineName`, `hostname`: Machine identifiers
- `osName`, `osVersion`, `javaVersion`: System information
- `status`: Machine status (ACTIVE, INACTIVE, DEREGISTERED)
- `lastHeartbeat`: Timestamp of last heartbeat

### WatchFolderConfig

Configuration for folders being monitored for new files.

**Key Fields:**
- Folder path and monitoring settings
- Machine assignment
- Processing rules and filters

### PipelineStageLog

Audit log of file processing pipeline stage transitions.

**Key Fields:**
- Stage progression tracking
- Execution timestamps and durations
- Error messages and metadata

## Enumerations

### FileCategory

Comprehensive file type classification with MIME type mappings.

**Categories:**
- `IMAGES`: 23 formats including PNG, JPEG, HEIC, RAW camera formats, PSD
- `VIDEOS`: 19 formats including MP4, MKV, WebM, MPEG variants
- `DOCUMENTS`: 45 formats including PDF, MS Office (Word, Excel, PowerPoint), LibreOffice, Apple iWork, E-books, Email formats
- `ARCHIVES`: 16 formats including ZIP, RAR, 7Z, TAR variants, disk images
- `AUDIO`: 15 formats including MP3, FLAC, AAC, lossless formats, MIDI
- `CODE`: Programming languages and configuration files
- `OTHER`: Uncategorized files

**Key Methods:**
```java
// Get category from file extension
FileCategory category = FileCategory.fromExtension("jpg");

// Get category from MIME type
FileCategory category = FileCategory.fromMimeType("image/jpeg");

// Get MIME type for extension
Optional<String> mimeType = FileCategory.getMimeTypeForExtension("pdf");

// Get all extensions for a category
String[] extensions = FileCategory.IMAGES.getExtensions();
```

### PipelineStage

Defines the stages of the file processing pipeline.

**Stages:**
- `IGNITION`: Initial detection and validation
- `BRONZE`: Raw file ingestion
- `SILVER`: Data cleaning and enrichment
- `GOLD`: Final transformed data
- `COMPLETED`: Processing finished

### StageStatus

Status of a pipeline stage execution.

**Values:**
- `PENDING`: Awaiting processing
- `IN_PROGRESS`: Currently being processed
- `COMPLETED`: Successfully finished
- `FAILED`: Processing failed

### MachineStatus

Status of registered machines.

**Values:**
- `ACTIVE`: Machine is running and healthy
- `INACTIVE`: Machine is offline or unresponsive
- `DEREGISTERED`: Machine has been removed

### WatchEventType

Types of file system events monitored.

**Values:**
- File creation, modification, deletion events
- Directory change events

## Events

### FileProcessingEvent

Published when a file processing stage changes state.

**Use Cases:**
- Tracking progress through pipeline stages
- Monitoring processing duration
- Error notification and alerting
- Audit trail generation

**Key Fields:**
```java
FileProcessingEvent event = FileProcessingEvent.builder()
    .fileProcessingRecordId(uuid)
    .fileName("document.pdf")
    .currentStage(PipelineStage.BRONZE)
    .previousStage(PipelineStage.IGNITION)
    .status(StageStatus.COMPLETED)
    .timestamp(OffsetDateTime.now())
    .durationMs(1500L)
    .build();
```

### FileIgnitedEvent

Published when a new file is detected and enters the pipeline.

## Utilities

### MachineIdentity

Manages unique machine identification.

**Usage:**
```java
// Load existing UUID or create new one
UUID machineId = MachineIdentity.loadOrCreate();
```

Stores UUID in `~/.personal-data-lake/uuid` for persistence across restarts.

### FileUtil

File operation utilities.

**Features:**
- File path normalization
- Extension extraction
- MIME type detection using Apache Tika
- File validation

### FileHandler

High-level file handling operations.

**Features:**
- File reading and writing
- Hash calculation (SHA-256)
- Metadata extraction
- Category detection

## Dependencies

### Core Dependencies
- **Spring Boot Starter**: Base Spring framework features
- **Spring Data JPA**: Entity persistence and repository support
- **Lombok**: Boilerplate code reduction
- **Spring Validation**: Bean validation API

### Specialized Libraries
- **Apache Tika** (2.9.2): MIME type detection and content analysis
- **Apache Commons Lang3** (3.20.0): String and object utilities
- **Apache Commons Codec** (1.17.1): Encoding and hashing utilities

## Usage Examples

### Creating a File Processing Record

```java
FileProcessingRecord record = FileProcessingRecord.builder()
    .filePath("/data/photos/vacation.jpg")
    .fileName("vacation.jpg")
    .fileExtension("jpg")
    .fileSizeBytes(2_500_000L)
    .fileHashSha256("abc123...")
    .mimeType("image/jpeg")
    .fileCategory("IMAGES")
    .detectedByMachineId(machineId.toString())
    .currentStage(PipelineStage.IGNITION)
    .stageStatus(StageStatus.PENDING)
    .fileMetadata(Map.of("width", 1920, "height", 1080))
    .build();
```

### Registering a Machine

```java
MachineRegistration registration = MachineRegistration.builder()
    .machineId(MachineIdentity.loadOrCreate().toString())
    .machineName("laptop-main")
    .hostname(InetAddress.getLocalHost().getHostName())
    .osName(System.getProperty("os.name"))
    .osVersion(System.getProperty("os.version"))
    .javaVersion(System.getProperty("java.version"))
    .status(MachineStatus.ACTIVE)
    .lastHeartbeat(OffsetDateTime.now())
    .build();
```

### Publishing Processing Events

```java
FileProcessingEvent event = FileProcessingEvent.builder()
    .fileProcessingRecordId(record.getId())
    .fileName(record.getFileName())
    .filePath(record.getFilePath())
    .currentStage(PipelineStage.BRONZE)
    .previousStage(PipelineStage.IGNITION)
    .status(StageStatus.IN_PROGRESS)
    .executedByMachineId(machineId.toString())
    .timestamp(OffsetDateTime.now())
    .metadata(Map.of("processor", "file-ingestion-service"))
    .build();

eventPublisher.publishEvent(event);
```

### Categorizing Files

```java
// Detect category from extension
String extension = FileUtil.getExtension("document.pdf");
FileCategory category = FileCategory.fromExtension(extension);

// Detect MIME type and category
String mimeType = FileUtil.detectMimeType(file);
FileCategory category = FileCategory.fromMimeType(mimeType);

// Get supported extensions for filtering
String[] imageExtensions = FileCategory.IMAGES.getExtensions();
// ["png", "jpg", "jpeg", "gif", "heic", ...]
```

## Design Principles

### Immutability
- Events are immutable value objects
- Enums provide thread-safe constants
- Entities use proper JPA lifecycle management

### Validation
- Jakarta Validation annotations on entities
- `@NotNull`, `@NotBlank` for required fields
- Database constraints match application validation

### Consistency
- Standardized timestamp handling (OffsetDateTime)
- Automatic `@PrePersist` and `@PreUpdate` lifecycle hooks
- Builder pattern for complex object creation

### Database Optimization
- Strategic indexing for common queries
- JSONB for flexible metadata storage
- UUID for distributed system compatibility

## Integration

This module is designed to be included as a Maven dependency in other services:

```xml
<dependency>
    <groupId>hu.elte.inf.pet</groupId>
    <artifactId>domain</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

Services that depend on this module:
- **file-orchestrator**: File detection and pipeline orchestration
- **file-ingestion-service**: Bronze layer processing
- **data-processing-service**: Silver and Gold layer transformations
- **api-gateway**: REST API exposure

## Version

Current version: `1.0.0-SNAPSHOT`

## License

Part of the Personal Data Lake system.

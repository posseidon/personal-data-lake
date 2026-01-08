-- Schema for H2 test database
CREATE TABLE IF NOT EXISTS machine_registration (
    id UUID NOT NULL PRIMARY KEY,
    machine_id VARCHAR(255) NOT NULL UNIQUE,
    machine_name VARCHAR(255) NOT NULL,
    hostname VARCHAR(255) NOT NULL,
    ip_address VARCHAR(255),
    os_name VARCHAR(255),
    os_version VARCHAR(255),
    java_version VARCHAR(255),
    service_version VARCHAR(255),
    status VARCHAR(50) DEFAULT 'ACTIVE',
    metadata VARCHAR(10000) DEFAULT '{}',
    last_heartbeat TIMESTAMP WITH TIME ZONE,
    registered_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS watch_folder_config (
    id UUID NOT NULL PRIMARY KEY,
    folder_path VARCHAR(255) NOT NULL,
    folder_alias VARCHAR(255),
    description TEXT,
    machine_id VARCHAR(255),
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    is_recursive BOOLEAN NOT NULL DEFAULT FALSE,
    watch_events VARCHAR(1000) DEFAULT 'CREATE,MODIFY',
    include_patterns VARCHAR(1000) DEFAULT '*',
    exclude_patterns VARCHAR(1000),
    min_file_size_bytes BIGINT DEFAULT 0,
    max_file_size_bytes BIGINT,
    processing_priority INTEGER DEFAULT 5,
    scan_interval_seconds INTEGER DEFAULT 60,
    debounce_delay_ms INTEGER DEFAULT 500,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS file_processing_record (
    id UUID NOT NULL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(255) NOT NULL,
    file_hash_sha256 VARCHAR(255),
    file_size_bytes BIGINT NOT NULL,
    file_extension VARCHAR(255),
    mime_type VARCHAR(255),
    file_category VARCHAR(255),
    detected_by_machine_id VARCHAR(255),
    detected_at TIMESTAMP WITH TIME ZONE,
    source_folder_config_id UUID,
    current_stage VARCHAR(50) DEFAULT 'IGNITION' NOT NULL,
    stage_status VARCHAR(50) DEFAULT 'PENDING' NOT NULL,
    retry_count INTEGER,
    max_retries INTEGER,
    last_error_message TEXT,
    ignition_started_at TIMESTAMP WITH TIME ZONE,
    ignition_completed_at TIMESTAMP WITH TIME ZONE,
    queued_at TIMESTAMP WITH TIME ZONE,
    queue_message_id BIGINT,
    file_metadata VARCHAR(10000) DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS pipeline_stage_log (
    id UUID NOT NULL PRIMARY KEY,
    file_processing_record_id UUID NOT NULL,
    stage VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    stage_sequence INTEGER NOT NULL,
    executed_by_machine_id VARCHAR(255) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE,
    duration_ms BIGINT,
    detected_mime_type VARCHAR(255),
    detected_category VARCHAR(255),
    computed_hash VARCHAR(255),
    error_message TEXT,
    metrics VARCHAR(10000) DEFAULT '{}'
);

CREATE INDEX IF NOT EXISTS idx_file_hash ON file_processing_record(file_hash_sha256);
CREATE INDEX IF NOT EXISTS idx_machine_id ON file_processing_record(detected_by_machine_id);
CREATE INDEX IF NOT EXISTS idx_current_stage ON file_processing_record(current_stage);
CREATE INDEX IF NOT EXISTS idx_file_record_id ON pipeline_stage_log(file_processing_record_id);
CREATE INDEX IF NOT EXISTS idx_stage ON pipeline_stage_log(stage);
CREATE INDEX IF NOT EXISTS idx_status ON pipeline_stage_log(status);

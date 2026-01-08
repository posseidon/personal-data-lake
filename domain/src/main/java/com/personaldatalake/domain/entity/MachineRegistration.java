package com.personaldatalake.domain.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.personaldatalake.domain.enums.MachineStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "machine_registration")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MachineRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Column(name = "machine_id", nullable = false, unique = true)
    private String machineId;

    @NotBlank
    @Column(name = "machine_name", nullable = false)
    private String machineName;

    @NotBlank
    @Column(nullable = false)
    private String hostname;

    @Column(name = "os_name")
    private String osName;

    @Column(name = "os_version")
    private String osVersion;

    @Column(name = "java_version")
    private String javaVersion;

    @Column(name = "service_version")
    private String serviceVersion;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "character varying DEFAULT 'ACTIVE'")
    @Builder.Default
    private MachineStatus status = MachineStatus.ACTIVE;

    @Column(name = "last_heartbeat")
    private OffsetDateTime lastHeartbeat;

    @Column(name = "registered_at", nullable = false, updatable = false)
    private OffsetDateTime registeredAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        registeredAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}

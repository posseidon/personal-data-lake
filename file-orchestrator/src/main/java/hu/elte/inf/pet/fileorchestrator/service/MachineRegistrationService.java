package hu.elte.inf.pet.fileorchestrator.service;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.personaldatalake.domain.entity.MachineRegistration;
import com.personaldatalake.domain.enums.MachineStatus;
import com.personaldatalake.domain.utility.MachineIdentity;

import hu.elte.inf.pet.fileorchestrator.config.MachineRegistrationProperties;
import hu.elte.inf.pet.fileorchestrator.constants.ErrorMessage;
import hu.elte.inf.pet.fileorchestrator.constants.LogMessage;
import hu.elte.inf.pet.fileorchestrator.repository.MachineRegistrationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MachineRegistrationService {

    private final MachineRegistrationRepository machineRegistrationRepository;
    private final SystemInfoCollector systemInfoCollector;
    private final MachineRegistrationProperties properties;

    private String currentMachineId;

    @Transactional
    @CacheEvict(value = "machineRegistrations", key = "#result.machineId")
    public MachineRegistration registerOrUpdate() {
        try {
            // Get or create machine ID
            UUID machineUuid = loadMachineIdentity();
            currentMachineId = machineUuid.toString();

            // Collect system information
            String hostname = systemInfoCollector.getHostname();
            String machineName = determineMachineName(hostname);
            String osName = systemInfoCollector.getOsName();
            String osVersion = systemInfoCollector.getOsVersion();
            String javaVersion = systemInfoCollector.getJavaVersion();
            String serviceVersion = systemInfoCollector.getServiceVersion();

            // Check if machine already exists
            Optional<MachineRegistration> existingOpt = machineRegistrationRepository.findByMachineId(currentMachineId);

            MachineRegistration registration;
            if (existingOpt.isPresent()) {
                // Update existing registration
                registration = existingOpt.get();
                registration.setMachineName(machineName);
                registration.setHostname(hostname);
                registration.setOsName(osName);
                registration.setOsVersion(osVersion);
                registration.setJavaVersion(javaVersion);
                registration.setServiceVersion(serviceVersion);
                registration.setStatus(MachineStatus.ACTIVE);
                registration.setLastHeartbeat(OffsetDateTime.now());

                log.info(LogMessage.UPDATING_EXISTING_MACHINE_REGISTRATION.getMessage(), currentMachineId, hostname);
            } else {
                // Create new registration
                registration = MachineRegistration.builder()
                        .machineId(currentMachineId)
                        .machineName(machineName)
                        .hostname(hostname)
                        .osName(osName)
                        .osVersion(osVersion)
                        .javaVersion(javaVersion)
                        .serviceVersion(serviceVersion)
                        .status(MachineStatus.ACTIVE)
                        .lastHeartbeat(OffsetDateTime.now())
                        .build();

                log.info(LogMessage.CREATING_NEW_MACHINE_REGISTRATION.getMessage(), currentMachineId, hostname);
            }

            MachineRegistration saved = machineRegistrationRepository.save(registration);
            log.info(LogMessage.MACHINE_REGISTRATION_SUCCESSFUL.getMessage(),
                    saved.getMachineId(), saved.getMachineName(), saved.getStatus());

            return saved;

        } catch (Exception e) {
            log.error(ErrorMessage.FAILED_TO_REGISTER_UPDATE_MACHINE.getMessage(), e);
            throw new RuntimeException(ErrorMessage.MACHINE_REGISTRATION_FAILED.getMessage(), e);
        }
    }

    @Transactional
    @CachePut(value = "machineRegistrations", key = "#result.machineId")
    public MachineRegistration updateHeartbeat() {
        if (currentMachineId == null) {
            log.warn(LogMessage.CANNOT_UPDATE_HEARTBEAT_MACHINE_NOT_YET_REGISTERED.getMessage());
            return null;
        }

        try {
            Optional<MachineRegistration> registrationOpt = machineRegistrationRepository
                    .findByMachineId(currentMachineId);

            if (registrationOpt.isEmpty()) {
                log.error(ErrorMessage.MACHINE_NOT_FOUND_FOR_HEARTBEAT_UPDATE.getMessage(), currentMachineId);
                log.info(LogMessage.TRIGGERING_RE_REGISTRATION.getMessage());
                return registerOrUpdate();
            }

            MachineRegistration registration = registrationOpt.get();
            registration.setLastHeartbeat(OffsetDateTime.now());
            registration.setStatus(MachineStatus.ACTIVE);

            MachineRegistration saved = machineRegistrationRepository.save(registration);
            log.debug(LogMessage.HEARTBEAT_UPDATED.getMessage(), saved.getMachineId(),
                    saved.getLastHeartbeat());

            return saved;

        } catch (Exception e) {
            log.warn(LogMessage.FAILED_TO_UPDATE_HEARTBEAT.getMessage(), currentMachineId, e.getMessage());
            return null;
        }
    }

    @Transactional
    public void markInactive() {
        if (currentMachineId == null) {
            log.warn(LogMessage.CANNOT_MARK_INACTIVE_MACHINE_NOT_YET_REGISTERED.getMessage());
            return;
        }

        try {
            Optional<MachineRegistration> registrationOpt = machineRegistrationRepository
                    .findByMachineId(currentMachineId);

            if (registrationOpt.isEmpty()) {
                log.warn(ErrorMessage.MACHINE_NOT_FOUND_FOR_MARKING_INACTIVE.getMessage(), currentMachineId);
                return;
            }

            MachineRegistration registration = registrationOpt.get();
            registration.setStatus(MachineStatus.INACTIVE);
            registration.setLastHeartbeat(OffsetDateTime.now());

            machineRegistrationRepository.save(registration);
            log.info(LogMessage.MACHINE_MARKED_AS_INACTIVE.getMessage(), currentMachineId);

        } catch (Exception e) {
            log.error(ErrorMessage.FAILED_TO_MARK_MACHINE_INACTIVE.getMessage(), currentMachineId, e);
        }
    }

    public String getCurrentMachineId() {
        return currentMachineId;
    }

    private UUID loadMachineIdentity() throws IOException {
        try {
            return MachineIdentity.loadOrCreate();
        } catch (IOException e) {
            log.error(ErrorMessage.FAILED_TO_LOAD_MACHINE_IDENTITY.getMessage(), e);
            String hostname = systemInfoCollector.getHostname();
            return UUID.nameUUIDFromBytes(hostname.getBytes());
        }
    }

    private String determineMachineName(String hostname) {
        String configuredName = properties.getMachineName();
        if (configuredName != null && !configuredName.isBlank()) {
            return sanitizeMachineName(configuredName);
        }
        return sanitizeMachineName(hostname);
    }

    private String sanitizeMachineName(String name) {
        if (name == null || name.isBlank()) {
            return "unknown-machine";
        }
        String sanitized = name.trim();
        if (sanitized.length() > 255) {
            sanitized = sanitized.substring(0, 255);
        }
        return sanitized;
    }
}

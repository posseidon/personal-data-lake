package hu.elte.inf.pet.fileorchestrator.service;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.personaldatalake.domain.entity.MachineRegistration;
import com.personaldatalake.domain.enums.MachineStatus;
import com.personaldatalake.domain.utility.MachineIdentity;

import hu.elte.inf.pet.fileorchestrator.config.MachineRegistrationProperties;
import hu.elte.inf.pet.fileorchestrator.constants.ErrorMessage;
import hu.elte.inf.pet.fileorchestrator.constants.LogMessage;
import hu.elte.inf.pet.fileorchestrator.repository.MachineRegistrationRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional(readOnly = true)
public class MachineRegistrationService {

    private final MachineRegistrationRepository machineRegistrationRepository;
    private final SystemInfoCollector systemInfoCollector;
    private final MachineRegistrationProperties machineRegistrationProperties;

    private final String currentMachineId;

    public MachineRegistrationService(
            MachineRegistrationRepository machineRegistrationRepository,
            MachineRegistrationProperties machineRegistrationProperties,
            SystemInfoCollector systemInfoCollector){
        this.machineRegistrationRepository = machineRegistrationRepository;
        this.systemInfoCollector = systemInfoCollector;
        this.machineRegistrationProperties = machineRegistrationProperties;

        // Get or create machine ID
        UUID machineUuid = MachineIdentity.loadOrCreate();
        currentMachineId = machineUuid.toString();
    }

    @Transactional
    public void registerOrUpdateMachine() {
        try {
            // Check if machine already exists
            Optional<MachineRegistration> existingOpt = machineRegistrationRepository.findByMachineId(currentMachineId);
            MachineRegistration registration = existingOpt.orElse(createMachineRegistration());
            registration.setStatus(MachineStatus.ACTIVE);
            registration.setLastHeartbeat(OffsetDateTime.now());

            log.info("Machine registration: machineId={}, id={}", currentMachineId, registration.getId());

            machineRegistrationRepository.save(registration);
            log.info(LogMessage.MACHINE_REGISTRATION_SUCCESSFUL.getMessage(),
                    registration.getMachineId(), registration.getMachineName(), registration.getStatus());
        } catch (Exception e) {
            log.error(ErrorMessage.FAILED_TO_REGISTER_UPDATE_MACHINE.getMessage(), e);
        }
    }

    private MachineRegistration createMachineRegistration() {
        return MachineRegistration.builder()
                .machineName(machineRegistrationProperties.machineName(systemInfoCollector.getHostname()))
                .hostname(systemInfoCollector.getHostname())
                .osName(systemInfoCollector.getOsName())
                .osVersion(systemInfoCollector.getOsVersion())
                .javaVersion(systemInfoCollector.getJavaVersion())
                .serviceVersion(systemInfoCollector.getServiceVersion())
                .build();
    }

    @Transactional
    public void markMachineInactive() {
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
}

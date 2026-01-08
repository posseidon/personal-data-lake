package hu.elte.inf.pet.fileorchestrator.scheduler;

import hu.elte.inf.pet.fileorchestrator.config.MachineRegistrationProperties;
import hu.elte.inf.pet.fileorchestrator.constants.ErrorMessage;
import hu.elte.inf.pet.fileorchestrator.service.MachineRegistrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MachineHeartbeatScheduler {

    private final MachineRegistrationService machineRegistrationService;
    private final MachineRegistrationProperties properties;

    @Scheduled(fixedDelayString = "${machine.registration.heartbeat-interval-ms:30000}", initialDelayString = "${machine.registration.heartbeat-interval-ms:30000}")
    public void updateHeartbeat() {
        if (!properties.isEnabled()) {
            return;
        }

        try {
            machineRegistrationService.updateHeartbeat();
        } catch (Exception e) {
            log.error(ErrorMessage.HEARTBEAT_UPDATE_FAILED.getMessage(), e);
        }
    }
}

package hu.elte.inf.pet.fileorchestrator.lifecycle;

import hu.elte.inf.pet.fileorchestrator.config.MachineRegistrationProperties;
import hu.elte.inf.pet.fileorchestrator.constants.ErrorMessage;
import hu.elte.inf.pet.fileorchestrator.constants.LogMessage;
import hu.elte.inf.pet.fileorchestrator.service.MachineRegistrationService;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class MachineRegistrationShutdownHook {

    private final MachineRegistrationService machineRegistrationService;
    private final MachineRegistrationProperties properties;

    @PreDestroy
    public void onShutdown() {
        if (!properties.isEnabled()) {
            return;
        }

        try {
            log.info(LogMessage.MARKING_MACHINE_INACTIVE_ON_SHUTDOWN.getMessage());

            // Run with timeout protection
            Thread shutdownThread = new Thread(() -> {
                try {
                    machineRegistrationService.markInactive();
                    log.info(LogMessage.MACHINE_MARKED_AS_INACTIVE_SUCCESSFULLY.getMessage());
                } catch (Exception e) {
                    log.error(ErrorMessage.FAILED_TO_MARK_MACHINE_INACTIVE_ON_SHUTDOWN.getMessage(), e);
                }
            });

            shutdownThread.start();
            shutdownThread.join(TimeUnit.SECONDS.toMillis(5));

            if (shutdownThread.isAlive()) {
                log.warn(LogMessage.SHUTDOWN_HOOK_TIMED_OUT.getMessage());
                shutdownThread.interrupt();
            }

        } catch (Exception e) {
            log.error(ErrorMessage.SHUTDOWN_HOOK_EXECUTION_ERROR.getMessage(), e);
        }
    }
}

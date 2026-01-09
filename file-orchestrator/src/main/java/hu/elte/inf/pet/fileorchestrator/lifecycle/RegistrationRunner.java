package hu.elte.inf.pet.fileorchestrator.lifecycle;

import hu.elte.inf.pet.fileorchestrator.config.MachineRegistrationProperties;
import hu.elte.inf.pet.fileorchestrator.constants.ErrorMessage;
import hu.elte.inf.pet.fileorchestrator.constants.LogMessage;
import hu.elte.inf.pet.fileorchestrator.service.MachineRegistrationService;
import hu.elte.inf.pet.fileorchestrator.service.WatchFolderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Order(1) // Run first, before StartupScannerRunner
@RequiredArgsConstructor
public class RegistrationRunner implements ApplicationRunner {

    private final MachineRegistrationService machineRegistrationService;
    private final WatchFolderService watchFolderService;
    private final MachineRegistrationProperties properties;

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isEnabled()) {
            log.info(LogMessage.MACHINE_REGISTRATION_IS_DISABLED.getMessage());
            return;
        }

        try {
            log.info(LogMessage.STARTING_MACHINE_REGISTRATION.getMessage());
            machineRegistrationService.registerOrUpdateMachine();
            watchFolderService.registerOrUpdateWatchFolder();
            log.info(LogMessage.REGISTRATION_COMPLETED_SUCCESSFULLY.getMessage());
        } catch (Exception e) {
            log.error(ErrorMessage.REGISTRATION_FAILED_APPLICATION_WILL_CONTINUE.getMessage(), e);
        }
    }
}

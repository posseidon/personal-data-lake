package hu.elte.inf.pet.fileorchestrator.lifecycle;

import hu.elte.inf.pet.fileorchestrator.config.MachineRegistrationProperties;
import hu.elte.inf.pet.fileorchestrator.service.StartupScannerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Order(2) // Run after RegistrationRunner (which has default order of 0)
@RequiredArgsConstructor
public class StartupScannerRunner implements ApplicationRunner {

    private final StartupScannerService startupScannerService;
    private final MachineRegistrationProperties properties;

    @Override
    public void run(ApplicationArguments args) {
        // Only run startup scan if machine registration is enabled
        if (!properties.isEnabled()) {
            return;
        }

        startupScannerService.performStartupScan();
    }
}

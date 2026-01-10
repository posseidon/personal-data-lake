package hu.elte.inf.pet.fileorchestrator.service;

import hu.elte.inf.pet.fileorchestrator.repository.WatchFolderConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileWatcherOrchestratorTest {

    @Mock
    private WatchFolderConfigRepository configRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private ExecutorService watcherExecutor;

    @InjectMocks
    private FileWatcherOrchestrator orchestrator;

    @BeforeEach
    void setUp() {
        // Inject the mocked executor since it's initialized in @PostConstruct
        ReflectionTestUtils.setField(orchestrator, "watcherExecutor", watcherExecutor);
    }
    
    @Test
    void startWatching_shouldNotStartWatchersWhenNoConfigFound() {
        // Arrange
        when(configRepository.findByMachineIdAndIsEnabledTrue(anyString()))
                .thenReturn(Collections.emptyList());

        // Act
        orchestrator.startWatching();

        // Assert
        verify(watcherExecutor, never()).submit(any(Runnable.class));
    }
}

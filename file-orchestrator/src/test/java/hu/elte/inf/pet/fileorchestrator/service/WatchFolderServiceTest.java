package hu.elte.inf.pet.fileorchestrator.service;

import com.personaldatalake.domain.entity.WatchFolderConfig;
import com.personaldatalake.domain.utility.MachineIdentity;
import hu.elte.inf.pet.fileorchestrator.config.FileWatcherProperties;
import hu.elte.inf.pet.fileorchestrator.repository.WatchFolderConfigRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WatchFolderServiceTest {

    @Mock
    private FileWatcherProperties fileWatcherProperties;

    @Mock
    private FileWatcherProperties.Configs configs;

    @Mock
    private WatchFolderConfigRepository repository;

    @InjectMocks
    private WatchFolderService watchFolderService;

    @TempDir
    Path tempDir;

    private MockedStatic<MachineIdentity> machineIdentityMock;
    private String testMachineId;

    @BeforeEach
    void setUp() {
        UUID testMachineUuid = UUID.randomUUID();
        testMachineId = testMachineUuid.toString();
        machineIdentityMock = mockStatic(MachineIdentity.class);
        machineIdentityMock.when(MachineIdentity::loadOrCreate).thenReturn(testMachineUuid);

        // Setup nested mocking for FileWatcherProperties.Configs
        when(fileWatcherProperties.getConfigs()).thenReturn(configs);
    }

    @AfterEach
    void tearDown() {
        if (machineIdentityMock != null) {
            machineIdentityMock.close();
        }
    }

    // ==================== Public Method Tests ====================

    @Test
    void testRegisterOrUpdateWatchFolder_WhenFolderExistsAndNoExistingConfig_ShouldCreateNewConfig() {
        // Given
        String folderPath = tempDir.toString();
        when(configs.getBasePath()).thenReturn(folderPath);
        when(repository.findByMachineId(testMachineId)).thenReturn(List.of());
        when(repository.save(any(WatchFolderConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        watchFolderService.registerOrUpdateWatchFolder();

        // Then
        ArgumentCaptor<WatchFolderConfig> configCaptor = ArgumentCaptor.forClass(WatchFolderConfig.class);
        verify(repository).save(configCaptor.capture());

        WatchFolderConfig savedConfig = configCaptor.getValue();
        assertThat(savedConfig).isNotNull();
        assertThat(savedConfig.getMachineId()).isEqualTo(testMachineId);
        assertThat(savedConfig.getFolderPath()).isEqualTo(folderPath);
        assertThat(savedConfig.getDescription()).isEqualTo("01_Ingestion directory");
        assertThat(savedConfig.getUpdatedAt()).isNotNull();
    }

    @Test
    void testRegisterOrUpdateWatchFolder_WhenFolderExistsAndConfigExists_ShouldUpdateExistingConfig() {
        // Given
        String folderPath = tempDir.toString();
        UUID existingId = UUID.randomUUID();
        OffsetDateTime createdAt = OffsetDateTime.now().minusDays(1);

        WatchFolderConfig existingConfig = new WatchFolderConfig();
        existingConfig.setId(existingId);
        existingConfig.setMachineId(testMachineId);
        existingConfig.setFolderPath("/old/path");
        existingConfig.setDescription("Old description");
        existingConfig.setCreatedAt(createdAt);
        existingConfig.setUpdatedAt(createdAt);

        when(configs.getBasePath()).thenReturn(folderPath);
        when(repository.findByMachineId(testMachineId)).thenReturn(List.of(existingConfig));
        when(repository.save(any(WatchFolderConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        watchFolderService.registerOrUpdateWatchFolder();

        // Then
        ArgumentCaptor<WatchFolderConfig> configCaptor = ArgumentCaptor.forClass(WatchFolderConfig.class);
        verify(repository).save(configCaptor.capture());

        WatchFolderConfig savedConfig = configCaptor.getValue();
        assertThat(savedConfig).isNotNull();
        assertThat(savedConfig.getId()).isEqualTo(existingId);
        assertThat(savedConfig.getMachineId()).isEqualTo(testMachineId);
        assertThat(savedConfig.getFolderPath()).isEqualTo(folderPath);
        assertThat(savedConfig.getDescription()).isEqualTo("01_Ingestion directory");
        assertThat(savedConfig.getUpdatedAt()).isAfter(createdAt);
        assertThat(savedConfig.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void testRegisterOrUpdateWatchFolder_WhenFolderDoesNotExist_ShouldNotSaveConfig() {
        // Given
        String nonExistentPath = tempDir.resolve("non-existent-folder").toString();
        when(configs.getBasePath()).thenReturn(nonExistentPath);

        // When
        watchFolderService.registerOrUpdateWatchFolder();

        // Then
        verify(repository, never()).save(any(WatchFolderConfig.class));
        verify(repository, never()).findByMachineId(anyString());
    }

    @Test
    void testRegisterOrUpdateWatchFolder_WhenMultipleConfigsExist_ShouldUpdateFirstOne() {
        // Given
        String folderPath = tempDir.toString();

        WatchFolderConfig config1 = new WatchFolderConfig();
        config1.setId(UUID.randomUUID());
        config1.setMachineId(testMachineId);

        WatchFolderConfig config2 = new WatchFolderConfig();
        config2.setId(UUID.randomUUID());
        config2.setMachineId(testMachineId);

        when(configs.getBasePath()).thenReturn(folderPath);
        when(repository.findByMachineId(testMachineId)).thenReturn(List.of(config1, config2));
        when(repository.save(any(WatchFolderConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        watchFolderService.registerOrUpdateWatchFolder();

        // Then
        ArgumentCaptor<WatchFolderConfig> configCaptor = ArgumentCaptor.forClass(WatchFolderConfig.class);
        verify(repository).save(configCaptor.capture());

        WatchFolderConfig savedConfig = configCaptor.getValue();
        assertThat(savedConfig.getId()).isEqualTo(config1.getId());
    }

    @Test
    void testRegisterOrUpdateWatchFolder_ShouldLoadMachineIdentity() {
        // Given
        String folderPath = tempDir.toString();
        when(configs.getBasePath()).thenReturn(folderPath);
        when(repository.findByMachineId(testMachineId)).thenReturn(List.of());
        when(repository.save(any(WatchFolderConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        watchFolderService.registerOrUpdateWatchFolder();

        // Then
        machineIdentityMock.verify(MachineIdentity::loadOrCreate);
    }

    // ==================== Private Method Tests ====================

    @Test
    void testCheckWatchFolderExists_WhenFolderExists_ShouldReturnTrue() throws Exception {
        // Given
        String existingFolderPath = tempDir.toString();
        when(configs.getBasePath()).thenReturn(existingFolderPath);

        // When
        boolean result = invokePrivateMethod("checkWatchFolderExists", Boolean.class);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void testCheckWatchFolderExists_WhenFolderDoesNotExist_ShouldReturnFalse() throws Exception {
        // Given
        String nonExistentPath = tempDir.resolve("non-existent").toString();
        when(configs.getBasePath()).thenReturn(nonExistentPath);

        // When
        boolean result = invokePrivateMethod("checkWatchFolderExists", Boolean.class);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void testCheckWatchFolderExists_WhenPathIsFile_ShouldReturnTrue() throws Exception {
        // Given
        Path filePath = tempDir.resolve("test-file.txt");
        Files.createFile(filePath);
        when(configs.getBasePath()).thenReturn(filePath.toString());

        // When
        boolean result = invokePrivateMethod("checkWatchFolderExists", Boolean.class);

        // Then
        assertThat(result).isTrue(); // Files.exists() returns true for both files and directories
    }

    @Test
    void testCheckWatchFolderExists_WithSymbolicLink_ShouldReturnTrue() throws Exception {
        // Given
        Path targetDir = tempDir.resolve("target-dir");
        Files.createDirectory(targetDir);

        Path symlinkPath = tempDir.resolve("symlink-dir");
        try {
            Files.createSymbolicLink(symlinkPath, targetDir);
            when(configs.getBasePath()).thenReturn(symlinkPath.toString());

            // When
            boolean result = invokePrivateMethod("checkWatchFolderExists", Boolean.class);

            // Then
            assertThat(result).isTrue();
        } catch (UnsupportedOperationException | IOException e) {
            // Symbolic links might not be supported on all systems
            // Skip this test if that's the case
            assertThat(true).isTrue();
        }
    }

    @Test
    void testCreateOrUpdate_WhenNoExistingConfig_ShouldCreateNewConfig() throws Exception {
        // Given
        String folderPath = "/test/folder/path";
        when(configs.getBasePath()).thenReturn(folderPath);
        when(repository.findByMachineId(testMachineId)).thenReturn(List.of());
        when(repository.save(any(WatchFolderConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        invokePrivateMethod("createOrUpdate", void.class, String.class, testMachineId);

        // Then
        ArgumentCaptor<WatchFolderConfig> configCaptor = ArgumentCaptor.forClass(WatchFolderConfig.class);
        verify(repository).save(configCaptor.capture());

        WatchFolderConfig savedConfig = configCaptor.getValue();
        assertThat(savedConfig).isNotNull();
        assertThat(savedConfig.getId()).isNull(); // New entity, no ID yet
        assertThat(savedConfig.getMachineId()).isEqualTo(testMachineId);
        assertThat(savedConfig.getFolderPath()).isEqualTo(folderPath);
        assertThat(savedConfig.getDescription()).isEqualTo("01_Ingestion directory");
        assertThat(savedConfig.getUpdatedAt()).isNotNull();
    }

    @Test
    void testCreateOrUpdate_WhenExistingConfigPresent_ShouldUpdateConfig() throws Exception {
        // Given
        String newFolderPath = "/new/folder/path";
        UUID existingId = UUID.randomUUID();
        OffsetDateTime createdAt = OffsetDateTime.now().minusDays(1);

        WatchFolderConfig existingConfig = new WatchFolderConfig();
        existingConfig.setId(existingId);
        existingConfig.setMachineId(testMachineId);
        existingConfig.setFolderPath("/old/path");
        existingConfig.setDescription("Old description");
        existingConfig.setCreatedAt(createdAt);

        when(configs.getBasePath()).thenReturn(newFolderPath);
        when(repository.findByMachineId(testMachineId)).thenReturn(List.of(existingConfig));
        when(repository.save(any(WatchFolderConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        invokePrivateMethod("createOrUpdate", void.class, String.class, testMachineId);

        // Then
        ArgumentCaptor<WatchFolderConfig> configCaptor = ArgumentCaptor.forClass(WatchFolderConfig.class);
        verify(repository).save(configCaptor.capture());

        WatchFolderConfig savedConfig = configCaptor.getValue();
        assertThat(savedConfig).isNotNull();
        assertThat(savedConfig.getId()).isEqualTo(existingId);
        assertThat(savedConfig.getMachineId()).isEqualTo(testMachineId);
        assertThat(savedConfig.getFolderPath()).isEqualTo(newFolderPath);
        assertThat(savedConfig.getDescription()).isEqualTo("01_Ingestion directory");
        assertThat(savedConfig.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void testCreateOrUpdate_ShouldSetUpdatedAtToCurrentTime() throws Exception {
        // Given
        String folderPath = "/test/folder/path";
        when(configs.getBasePath()).thenReturn(folderPath);
        when(repository.findByMachineId(testMachineId)).thenReturn(List.of());
        when(repository.save(any(WatchFolderConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OffsetDateTime beforeCall = OffsetDateTime.now();

        // When
        invokePrivateMethod("createOrUpdate", void.class, String.class, testMachineId);

        OffsetDateTime afterCall = OffsetDateTime.now();

        // Then
        ArgumentCaptor<WatchFolderConfig> configCaptor = ArgumentCaptor.forClass(WatchFolderConfig.class);
        verify(repository).save(configCaptor.capture());

        WatchFolderConfig savedConfig = configCaptor.getValue();
        assertThat(savedConfig.getUpdatedAt()).isNotNull();
        assertThat(savedConfig.getUpdatedAt()).isBetween(beforeCall, afterCall);
    }

    @Test
    void testCreateOrUpdate_WhenMultipleConfigsInList_ShouldUseFirstOne() throws Exception {
        // Given
        String folderPath = "/test/folder/path";
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();

        WatchFolderConfig config1 = new WatchFolderConfig();
        config1.setId(firstId);
        config1.setMachineId(testMachineId);

        WatchFolderConfig config2 = new WatchFolderConfig();
        config2.setId(secondId);
        config2.setMachineId(testMachineId);

        when(configs.getBasePath()).thenReturn(folderPath);
        when(repository.findByMachineId(testMachineId)).thenReturn(List.of(config1, config2));
        when(repository.save(any(WatchFolderConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        invokePrivateMethod("createOrUpdate", void.class, String.class, testMachineId);

        // Then
        ArgumentCaptor<WatchFolderConfig> configCaptor = ArgumentCaptor.forClass(WatchFolderConfig.class);
        verify(repository).save(configCaptor.capture());

        WatchFolderConfig savedConfig = configCaptor.getValue();
        assertThat(savedConfig.getId()).isEqualTo(firstId);
    }

    @Test
    void testCreateOrUpdate_ShouldQueryRepositoryByMachineId() throws Exception {
        // Given
        String folderPath = "/test/folder/path";
        when(configs.getBasePath()).thenReturn(folderPath);
        when(repository.findByMachineId(testMachineId)).thenReturn(List.of());
        when(repository.save(any(WatchFolderConfig.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        invokePrivateMethod("createOrUpdate", void.class, String.class, testMachineId);

        // Then
        verify(repository).findByMachineId(testMachineId);
    }

    // ==================== Helper Methods ====================

    /**
     * Helper method to invoke private methods using reflection
     * For methods without parameters
     */
    @SuppressWarnings("unchecked")
    private <T> T invokePrivateMethod(String methodName, Class<T> returnType) throws Exception {
        Method method = WatchFolderService.class.getDeclaredMethod(methodName);
        method.setAccessible(true);
        return (T) method.invoke(watchFolderService);
    }

    /**
     * Helper method to invoke private methods using reflection
     * For methods with parameters
     */
    @SuppressWarnings("unchecked")
    private <T> T invokePrivateMethod(String methodName, Class<T> returnType, Class<?> paramType, Object paramValue) throws Exception {
        Method method = WatchFolderService.class.getDeclaredMethod(methodName, paramType);
        method.setAccessible(true);
        Object result = method.invoke(watchFolderService, paramValue);
        return returnType == void.class ? null : (T) result;
    }
}

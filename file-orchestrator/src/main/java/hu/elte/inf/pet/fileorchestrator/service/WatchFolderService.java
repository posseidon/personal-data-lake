package hu.elte.inf.pet.fileorchestrator.service;

import com.personaldatalake.domain.entity.WatchFolderConfig;
import com.personaldatalake.domain.utility.FileUtil;
import com.personaldatalake.domain.utility.MachineIdentity;
import hu.elte.inf.pet.fileorchestrator.config.FileWatcherProperties;
import hu.elte.inf.pet.fileorchestrator.repository.WatchFolderConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static hu.elte.inf.pet.fileorchestrator.constants.ErrorMessage.WATCH_FOLDER_DOES_NOT_EXISTS;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WatchFolderService {

    private final FileWatcherProperties fileWatcherProperties;
    private final WatchFolderConfigRepository repository;

    @Transactional
    public void registerOrUpdateWatchFolder(){
        if(checkWatchFolderExists()){
            // Get or create machine ID
            UUID machineUuid = MachineIdentity.loadOrCreate();
            String currentMachineId = machineUuid.toString();

            createOrUpdate(currentMachineId);
        }else{
            log.error(WATCH_FOLDER_DOES_NOT_EXISTS.getMessage(), fileWatcherProperties.getConfigs().getBasePath());
        }
    }

    private boolean checkWatchFolderExists(){
        return FileUtil.exists(Path.of(fileWatcherProperties.getConfigs().getBasePath()));
    }

    private void createOrUpdate(String currentMachineId){
        Optional<WatchFolderConfig> watchFolderConfig = repository.findByMachineId(currentMachineId).stream().findFirst();
        WatchFolderConfig entity = watchFolderConfig.orElse(new WatchFolderConfig());
        entity.setMachineId(currentMachineId);
        entity.setFolderPath(fileWatcherProperties.getConfigs().getBasePath());
        entity.setDescription("01_Ingestion directory");
        entity.setUpdatedAt(OffsetDateTime.now());
        entity.setFolderAlias("Ingestion");
        entity.setIsRecursive(Boolean.TRUE);

        repository.save(entity);
    }
}

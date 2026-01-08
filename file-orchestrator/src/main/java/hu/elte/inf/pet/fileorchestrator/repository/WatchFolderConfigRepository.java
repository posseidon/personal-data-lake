package hu.elte.inf.pet.fileorchestrator.repository;

import com.personaldatalake.domain.entity.WatchFolderConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WatchFolderConfigRepository extends JpaRepository<WatchFolderConfig, UUID> {

    @Cacheable(value = "watchFolderConfigs", key = "#machineId")
    List<WatchFolderConfig> findByMachineId(String machineId);

    @Cacheable(value = "watchFolderConfigs")
    List<WatchFolderConfig> findByIsEnabledTrue();

    Optional<WatchFolderConfig> findByMachineIdAndFolderPath(String machineId, String folderPath);

    boolean existsByMachineIdAndFolderPath(String machineId, String folderPath);
}

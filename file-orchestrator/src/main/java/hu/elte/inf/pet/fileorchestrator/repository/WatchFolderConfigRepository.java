package hu.elte.inf.pet.fileorchestrator.repository;

import com.personaldatalake.domain.entity.WatchFolderConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WatchFolderConfigRepository extends JpaRepository<WatchFolderConfig, UUID> {

    List<WatchFolderConfig> findByMachineId(String machineId);

    List<WatchFolderConfig> findByMachineIdAndIsEnabledTrue(String machineId);

    Optional<WatchFolderConfig> findByMachineIdAndFolderPath(String machineId, String folderPath);

    boolean existsByMachineIdAndFolderPath(String machineId, String folderPath);
}

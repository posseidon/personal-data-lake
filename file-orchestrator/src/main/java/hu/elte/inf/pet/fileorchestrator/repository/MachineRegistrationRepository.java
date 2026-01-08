package hu.elte.inf.pet.fileorchestrator.repository;

import com.personaldatalake.domain.entity.MachineRegistration;
import com.personaldatalake.domain.enums.MachineStatus;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MachineRegistrationRepository extends JpaRepository<MachineRegistration, UUID> {

    @Cacheable(value = "machineRegistrations", key = "#machineId")
    Optional<MachineRegistration> findByMachineId(String machineId);

    List<MachineRegistration> findByStatus(MachineStatus status);

    boolean existsByMachineId(String machineId);
}

package hu.elte.inf.pet.fileorchestrator.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.personaldatalake.domain.entity.MachineRegistration;
import com.personaldatalake.domain.enums.MachineStatus;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class MachineRegistrationSimpleTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private MachineRegistrationRepository machineRegistrationRepository;

    @Test
    void testSimpleInsertToMachineRegistrationTable() {
        // Given
        MachineRegistration registration = MachineRegistration.builder()
                .machineId("test-machine-001")
                .machineName("Test Machine")
                .hostname("test-host.local")
                .status(MachineStatus.ACTIVE)
                .build();

        // When
        MachineRegistration saved = machineRegistrationRepository.save(registration);
        entityManager.flush();
        entityManager.clear();

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getMachineId()).isEqualTo("test-machine-001");
        assertThat(saved.getMachineName()).isEqualTo("Test Machine");
        assertThat(saved.getHostname()).isEqualTo("test-host.local");
        assertThat(saved.getStatus()).isEqualTo(MachineStatus.ACTIVE);
        assertThat(saved.getRegisteredAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();

        // Verify it was persisted
        MachineRegistration found = entityManager.find(MachineRegistration.class, saved.getId());
        assertThat(found).isNotNull();
        assertThat(found.getMachineId()).isEqualTo("test-machine-001");
    }
}

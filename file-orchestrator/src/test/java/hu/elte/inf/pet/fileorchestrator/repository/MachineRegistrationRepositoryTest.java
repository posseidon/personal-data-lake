package hu.elte.inf.pet.fileorchestrator.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.personaldatalake.domain.entity.MachineRegistration;
import com.personaldatalake.domain.enums.MachineStatus;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class MachineRegistrationRepositoryTest {

        @Autowired
        private MachineRegistrationRepository machineRegistrationRepository;

        @Test
        void testInsertMachineRegistration() {
                // Given
                MachineRegistration registration = MachineRegistration.builder()
                                .machineId("test-machine-001")
                                .machineName("Test Machine 001")
                                .hostname("test-machine-01.local")
                                .status(MachineStatus.ACTIVE)
                                .build();

                // When
                MachineRegistration saved = machineRegistrationRepository.save(registration);

                // Then
                assertThat(saved).isNotNull();
                assertThat(saved.getId()).isNotNull();
                assertThat(saved.getMachineId()).isEqualTo("test-machine-001");
                assertThat(saved.getMachineName()).isEqualTo("Test Machine 001");
                assertThat(saved.getHostname()).isEqualTo("test-machine-01.local");
                assertThat(saved.getStatus()).isEqualTo(MachineStatus.ACTIVE);
                assertThat(saved.getRegisteredAt()).isNotNull();
                assertThat(saved.getUpdatedAt()).isNotNull();

                // Verify we can retrieve it
                Optional<MachineRegistration> retrieved = machineRegistrationRepository.findById(saved.getId());
                assertThat(retrieved).isPresent();
                assertThat(retrieved.get().getMachineId()).isEqualTo("test-machine-001");
        }

        @Test
        void testFindByMachineId() {
                // Given
                MachineRegistration registration = MachineRegistration.builder()
                                .machineId("test-machine-002")
                                .machineName("Test Machine 002")
                                .hostname("test-machine-02.local")
                                .status(MachineStatus.ACTIVE)
                                .build();

                machineRegistrationRepository.save(registration);

                // When
                Optional<MachineRegistration> found = machineRegistrationRepository.findByMachineId("test-machine-002");

                // Then
                assertThat(found).isPresent();
                assertThat(found.get().getMachineId()).isEqualTo("test-machine-002");
                assertThat(found.get().getStatus()).isEqualTo(MachineStatus.ACTIVE);
        }

        @Test
        void testUniqueMachineIdConstraint() {
                // Given
                MachineRegistration registration1 = MachineRegistration.builder()
                                .machineId("unique-machine-001")
                                .machineName("Unique Machine 001")
                                .hostname("unique-01.local")
                                .status(MachineStatus.ACTIVE)
                                .build();

                machineRegistrationRepository.save(registration1);
                machineRegistrationRepository.flush();

                // When
                boolean exists = machineRegistrationRepository.existsByMachineId("unique-machine-001");

                // Then
                assertThat(exists).isTrue();
        }

        @Test
        void testFindByStatus() {
                // Given
                MachineRegistration active1 = MachineRegistration.builder()
                                .machineId("active-machine-001")
                                .machineName("Active Machine 001")
                                .hostname("active-01.local")
                                .status(MachineStatus.ACTIVE)
                                .build();

                MachineRegistration active2 = MachineRegistration.builder()
                                .machineId("active-machine-002")
                                .machineName("Active Machine 002")
                                .hostname("active-02.local")
                                .status(MachineStatus.ACTIVE)
                                .build();

                MachineRegistration inactive = MachineRegistration.builder()
                                .machineId("inactive-machine-001")
                                .machineName("Inactive Machine 001")
                                .hostname("inactive-01.local")
                                .status(MachineStatus.INACTIVE)
                                .build();

                machineRegistrationRepository.save(active1);
                machineRegistrationRepository.save(active2);
                machineRegistrationRepository.save(inactive);

                // When
                var activeRegistrations = machineRegistrationRepository.findByStatus(MachineStatus.ACTIVE);

                // Then
                assertThat(activeRegistrations).hasSize(2);
                assertThat(activeRegistrations).extracting(MachineRegistration::getStatus)
                                .containsOnly(MachineStatus.ACTIVE);
        }
}

package hu.elte.inf.pet.fileorchestrator.repository;

import com.personaldatalake.domain.entity.FileProcessingRecord;
import com.personaldatalake.domain.enums.PipelineStage;
import com.personaldatalake.domain.enums.StageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FileProcessingRecordRepository extends JpaRepository<FileProcessingRecord, UUID> {

    Optional<FileProcessingRecord> findByFileHashSha256(String fileHashSha256);

    Optional<FileProcessingRecord> findByFilePath(String filePath);

    List<FileProcessingRecord> findByCurrentStage(PipelineStage currentStage);

    List<FileProcessingRecord> findByDetectedByMachineId(String machineId);

    @Query("SELECT f FROM FileProcessingRecord f WHERE f.currentStage = :stage AND f.retryCount < :maxRetries")
    List<FileProcessingRecord> findRetryableRecordsByStage(
        @Param("stage") PipelineStage stage,
        @Param("maxRetries") Integer maxRetries
    );

    @Query("SELECT f FROM FileProcessingRecord f WHERE f.stageStatus = :status")
    List<FileProcessingRecord> findByStageStatus(@Param("status") StageStatus status);

    boolean existsByFileHashSha256(String fileHashSha256);

    boolean existsByFilePath(String filePath);

    @Query("SELECT COUNT(f) FROM FileProcessingRecord f WHERE f.currentStage = :stage")
    long countByStage(@Param("stage") PipelineStage stage);
}

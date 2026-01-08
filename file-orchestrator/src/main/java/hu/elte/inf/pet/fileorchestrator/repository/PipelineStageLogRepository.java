package hu.elte.inf.pet.fileorchestrator.repository;

import com.personaldatalake.domain.entity.PipelineStageLog;
import com.personaldatalake.domain.enums.PipelineStage;
import com.personaldatalake.domain.enums.StageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface PipelineStageLogRepository extends JpaRepository<PipelineStageLog, UUID> {

    List<PipelineStageLog> findByFileProcessingRecordIdOrderByStartedAtDesc(UUID fileProcessingRecordId);

    List<PipelineStageLog> findByStageAndStatus(PipelineStage stage, StageStatus status);

    @Query("SELECT p FROM PipelineStageLog p WHERE p.fileProcessingRecordId = :recordId AND p.stage = :stage ORDER BY p.startedAt DESC")
    List<PipelineStageLog> findLogsByRecordAndStage(
        @Param("recordId") UUID recordId,
        @Param("stage") PipelineStage stage
    );

    @Query("SELECT AVG(p.durationMs) FROM PipelineStageLog p WHERE p.stage = :stage AND p.status = 'COMPLETED' AND p.completedAt >= :since")
    Double getAverageDurationForStage(
        @Param("stage") PipelineStage stage,
        @Param("since") OffsetDateTime since
    );

    @Query("SELECT COUNT(p) FROM PipelineStageLog p WHERE p.stage = :stage AND p.status = :status")
    long countByStageAndStatus(
        @Param("stage") PipelineStage stage,
        @Param("status") StageStatus status
    );
}

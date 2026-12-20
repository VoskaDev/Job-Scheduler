package dev.voska.JobScheduler.repository;

import dev.voska.JobScheduler.entity.JobExecution;
import dev.voska.JobScheduler.entity.enums.JobExecutionState;
import jakarta.persistence.LockModeType;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface JobExecutionRepository extends JpaRepository<JobExecution, UUID> {

    List<JobExecution> findByJobIdAndJobClientApplicationIdOrderByScheduledAtDesc(UUID jobId, UUID clientApplicationId);

    @Query("""
        SELECT e.id FROM JobExecution e
        WHERE e.jobExecutionState =
            dev.voska.JobScheduler.entity.enums.JobExecutionState.QUEUED
        ORDER BY e.scheduledAt ASC, e.id ASC
        """)
    List<UUID> findQueuedExecutionIds(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM JobExecution e WHERE e.id = :id")
    Optional<JobExecution> findByIdForUpdate(@Param("id") UUID id);

    @Query("""
        SELECT e.job.id FROM JobExecution e
        WHERE e.id = :executionId
        """)
    Optional<UUID> findJobIdByExecutionId(
            @Param("executionId") UUID executionId);

    boolean existsByJobIdAndJobExecutionState(
            UUID jobId,
            JobExecutionState state
    );

    boolean existsByJobIdAndJobExecutionStateAndScheduledAtBefore(
            UUID jobId,
            JobExecutionState state,
            Instant scheduledAt
    );
}

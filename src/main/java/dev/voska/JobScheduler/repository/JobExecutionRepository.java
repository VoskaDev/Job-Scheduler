package dev.voska.JobScheduler.repository;

import dev.voska.JobScheduler.entity.JobExecution;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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
}

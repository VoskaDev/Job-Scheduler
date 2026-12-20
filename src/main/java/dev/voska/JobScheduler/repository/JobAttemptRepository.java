package dev.voska.JobScheduler.repository;

import dev.voska.JobScheduler.entity.JobAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;

public interface JobAttemptRepository extends JpaRepository<JobAttempt, UUID> {
    List<JobAttempt> findByJobExecutionIdAndJobExecutionJobClientApplicationIdOrderByAttemptNumberAsc(UUID jobExecutionId, UUID clientApplicationId);
}

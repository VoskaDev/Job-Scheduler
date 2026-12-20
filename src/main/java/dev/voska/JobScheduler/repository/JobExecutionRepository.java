package dev.voska.JobScheduler.repository;

import dev.voska.JobScheduler.entity.JobExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JobExecutionRepository extends JpaRepository<JobExecution, UUID> {

    List<JobExecution> findByJobIdAndJobClientApplicationIdOrderByScheduledAtDesc(UUID jobId, UUID clientApplicationId);
}

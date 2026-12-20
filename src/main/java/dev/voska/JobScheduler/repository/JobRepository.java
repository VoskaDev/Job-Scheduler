package dev.voska.JobScheduler.repository;

import dev.voska.JobScheduler.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {

    List<Job> findByClientApplicationId(UUID clientApplicationId);

    Optional<Job> findByIdAndClientApplicationId(UUID id, UUID clientApplicationId);
}

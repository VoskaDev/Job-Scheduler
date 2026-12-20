package dev.voska.JobScheduler.service;

import dev.voska.JobScheduler.entity.Job;
import dev.voska.JobScheduler.entity.JobExecution;
import dev.voska.JobScheduler.entity.enums.JobExecutionState;
import dev.voska.JobScheduler.repository.JobExecutionRepository;
import dev.voska.JobScheduler.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExecutionClaimService {

    private final JobExecutionRepository jobExecutionRepository;
    private final JobRepository jobRepository;

    @Transactional
    public boolean claim(UUID executionId) {

        UUID jobId = jobExecutionRepository
                .findJobIdByExecutionId(executionId)
                .orElse(null);

        if (jobId == null)
            return false;

        Job job = jobRepository.findByIdForUpdate(jobId)
                .orElse(null);

        if (job == null)
            return false;

        JobExecution execution = jobExecutionRepository
                .findByIdForUpdate(executionId)
                .orElse(null);

        if (execution == null)
            return false;

        if(execution.getJobExecutionState() != JobExecutionState.QUEUED)
            return false;

        if (jobExecutionRepository.existsByJobIdAndJobExecutionState(jobId,JobExecutionState.RUNNING))
            return false;
        if (jobExecutionRepository.existsByJobIdAndJobExecutionStateAndScheduledAtBefore(jobId,JobExecutionState.QUEUED,execution.getScheduledAt()))
            return false;

        execution.setJobExecutionState(JobExecutionState.RUNNING);
        execution.setStartedAt(Instant.now());

        return true;
    }
}

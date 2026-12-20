package dev.voska.JobScheduler.mapper;

import dev.voska.JobScheduler.dto.response.JobExecutionResponse;
import dev.voska.JobScheduler.entity.JobExecution;
import org.springframework.stereotype.Component;

@Component
public class JobExecutionMapper {

    public JobExecutionResponse toResponse(JobExecution execution) {
        return new JobExecutionResponse(
                execution.getId(),
                execution.getJob().getId(),
                execution.getScheduledAt(),
                execution.getStartedAt(),
                execution.getFinishedAt(),
                execution.getJobExecutionState(),
                execution.getAttemptCount()
        );
    }
}

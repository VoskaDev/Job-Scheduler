package dev.voska.JobScheduler.mapper;

import dev.voska.JobScheduler.dto.response.JobAttemptResponse;
import dev.voska.JobScheduler.entity.JobAttempt;
import org.springframework.stereotype.Component;

@Component
public class JobAttemptMapper {

    public JobAttemptResponse toResponse(JobAttempt attempt) {
        return new JobAttemptResponse(
                attempt.getId(),
                attempt.getJobExecution().getId(),
                attempt.getAttemptNumber(),
                attempt.getStartedAt(),
                attempt.getFinishedAt(),
                attempt.getJobAttemptState(),
                attempt.getHttpStatusCode(),
                attempt.getErrorMessage()
        );
    }
}

package dev.voska.JobScheduler.dto.response;

import dev.voska.JobScheduler.entity.enums.JobAttemptState;

import java.time.Instant;
import java.util.UUID;

public record JobAttemptResponse(
        UUID id,
        UUID jobExecutionId,
        int attemptNumber,
        Instant startedAt,
        Instant finishedAt,
        JobAttemptState jobAttemptState,
        Integer httpStatusCode,
        String errorMessage
) {}

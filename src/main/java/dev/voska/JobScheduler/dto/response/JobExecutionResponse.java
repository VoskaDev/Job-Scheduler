package dev.voska.JobScheduler.dto.response;

import dev.voska.JobScheduler.entity.enums.JobExecutionState;

import java.time.Instant;
import java.util.UUID;

public record JobExecutionResponse(
        UUID id,
        UUID jobId,
        Instant scheduledAt,
        Instant startedAt,
        Instant finishedAt,
        JobExecutionState jobExecutionState,
        int attemptCount
) {}

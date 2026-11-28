package dev.voska.JobScheduler.dto.response;

import dev.voska.JobScheduler.entity.enums.ScheduleType;

import java.time.Instant;
import java.util.UUID;

public record JobScheduleResponse(
        UUID id,
        ScheduleType scheduleType,
        Instant executeAt,
        Long intervalSeconds,
        String cronExpression,
        String timezone,
        Instant nextExecutionAt,
        Integer maxRepeat,
        int executionCount
) {}

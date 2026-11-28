package dev.voska.JobScheduler.dto.response;

import dev.voska.JobScheduler.entity.enums.HttpMethod;
import dev.voska.JobScheduler.entity.enums.JobState;

import java.time.Instant;
import java.util.UUID;

public record JobResponse(
        UUID id,
        String name,
        String targetUrl,
        HttpMethod httpMethod,
        String requestBody,
        JobState jobState,
        int maxRetry,
        Instant createdAt,
        JobScheduleResponse schedule
) {}

package dev.voska.JobScheduler.dto.response;

import dev.voska.JobScheduler.entity.enums.ApplicationState;

import java.time.Instant;
import java.util.UUID;

public record ClientApplicationResponse(
        UUID id,
        String name,
        String description,
        ApplicationState applicationState,
        Instant createdAt,
        Instant lastUsedAt,
        String apiKey
) {}

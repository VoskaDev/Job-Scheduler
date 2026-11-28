
package dev.voska.JobScheduler.dto.request;

import dev.voska.JobScheduler.entity.enums.HttpMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record JobCreateRequest(

        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Size(max = 2048)
        String targetUrl,

        @NotNull
        HttpMethod httpMethod,

        @Size(max = 100000)
        String requestBody,

        @NotNull
        @Min(0)
        Integer maxRetry,

        @Valid
        @NotNull
        JobScheduleRequest schedule

) {}

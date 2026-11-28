package dev.voska.JobScheduler.dto.request;

import dev.voska.JobScheduler.entity.enums.HttpMethod;
import jakarta.validation.constraints.*;

public record JobUpdateRequest(

        @Size(max = 150)
        @Pattern(regexp = "(?s).*\\S.*", message = "name must not be blank")
        String name,

        @Size(max = 2048)
        @Pattern(regexp = "(?s).*\\S.*", message = "targetUrl must not be blank")
        String targetUrl,

        HttpMethod httpMethod,

        @Size(max = 100000)
        String requestBody,

        @Min(0)
        Integer maxRetry

) {}

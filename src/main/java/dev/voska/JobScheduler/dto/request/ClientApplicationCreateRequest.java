package dev.voska.JobScheduler.dto.request;

import jakarta.validation.constraints.*;

public record ClientApplicationCreateRequest(

        @NotBlank
        @Size(max = 150)
        String name,

        String description

) {}

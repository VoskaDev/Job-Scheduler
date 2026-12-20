
package dev.voska.JobScheduler.security;

import java.util.UUID;

public record ClientApplicationPrincipal(
        UUID id,
        String name
) {}

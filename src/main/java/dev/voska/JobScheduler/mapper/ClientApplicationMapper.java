package dev.voska.JobScheduler.mapper;

import dev.voska.JobScheduler.dto.request.ClientApplicationCreateRequest;
import dev.voska.JobScheduler.dto.response.ClientApplicationResponse;
import dev.voska.JobScheduler.entity.ClientApplication;
import dev.voska.JobScheduler.entity.enums.ApplicationState;
import org.springframework.stereotype.Component;

@Component
public class ClientApplicationMapper {

    public ClientApplication toEntity(ClientApplicationCreateRequest request, String apiKeyHash) {
        ClientApplication application = new ClientApplication();
        application.setName(request.name());
        application.setDescription(request.description());
        application.setApiKeyHash(apiKeyHash);
        application.setApplicationState(ApplicationState.ACTIVE);
        return application;
    }

    public ClientApplicationResponse toResponse(ClientApplication application) {
        return toResponse(application, null);
    }

    public ClientApplicationResponse toResponse(ClientApplication application, String apiKey) {
        return new ClientApplicationResponse(
                application.getId(),
                application.getName(),
                application.getDescription(),
                application.getApplicationState(),
                application.getCreatedAt(),
                application.getLastUsedAt(),
                apiKey
        );
    }
}

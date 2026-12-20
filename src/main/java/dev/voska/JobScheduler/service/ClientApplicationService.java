package dev.voska.JobScheduler.service;

import dev.voska.JobScheduler.dto.request.ClientApplicationCreateRequest;
import dev.voska.JobScheduler.dto.response.ClientApplicationResponse;
import dev.voska.JobScheduler.entity.ClientApplication;
import dev.voska.JobScheduler.entity.enums.ApplicationState;
import dev.voska.JobScheduler.mapper.ClientApplicationMapper;
import dev.voska.JobScheduler.repository.ClientApplicationRepository;
import dev.voska.JobScheduler.util.ApiKeyGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClientApplicationService {

    private final ClientApplicationRepository clientApplicationRepository;
    private final ClientApplicationMapper clientApplicationMapper;

    public ClientApplicationResponse registerApplication(ClientApplicationCreateRequest request){
        String apiKey = ApiKeyGenerator.generateApiKey();
        String apiKeyHash = ApiKeyGenerator.hashApiKey(apiKey);
        ClientApplication clientApplication = clientApplicationMapper.toEntity(request,apiKeyHash);
        clientApplication.setApplicationState(ApplicationState.ACTIVE);
        ClientApplication saved = clientApplicationRepository.save(clientApplication);
        return clientApplicationMapper.toResponse(saved, apiKey);
    }

    public ClientApplicationResponse findByApikey(String apiKey){
        ClientApplication clientApplication = findEntityByApiKey(apiKey);
        return clientApplicationMapper.toResponse(clientApplication);
    }

    @Transactional
    public void disableApplication(String apiKey){
        ClientApplication clientApplication = findEntityByApiKey(apiKey);
        clientApplication.setApplicationState(ApplicationState.DISABLED);

    }

    @Transactional
    public String rotateApiKey(String apiKey) {
        ClientApplication client = findEntityByApiKey(apiKey);

        String newApiKey = ApiKeyGenerator.generateApiKey();

        client.setApiKeyHash(
                ApiKeyGenerator.hashApiKey(newApiKey)
        );

        return newApiKey;
    }

    private ClientApplication findEntityByApiKey(String apiKey){
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("Api key must not be blank.");
        }
        String apiKeyHash=ApiKeyGenerator.hashApiKey(apiKey);
        ClientApplication clientApplication = clientApplicationRepository.
                findByApiKeyHash(apiKeyHash).orElseThrow(() -> new IllegalArgumentException("Api key not found."));
        return clientApplication;
    }
}

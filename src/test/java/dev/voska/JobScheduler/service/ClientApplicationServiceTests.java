package dev.voska.JobScheduler.service;

import dev.voska.JobScheduler.dto.request.ClientApplicationCreateRequest;
import dev.voska.JobScheduler.dto.response.ClientApplicationResponse;
import dev.voska.JobScheduler.entity.ClientApplication;
import dev.voska.JobScheduler.entity.enums.ApplicationState;
import dev.voska.JobScheduler.mapper.ClientApplicationMapper;
import dev.voska.JobScheduler.repository.ClientApplicationRepository;
import dev.voska.JobScheduler.util.ApiKeyGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientApplicationServiceTests {

    @Mock
    private ClientApplicationRepository repository;

    private ClientApplicationService service;

    @BeforeEach
    void setUp() {
        service = new ClientApplicationService(repository, new ClientApplicationMapper());
    }

    @Test
    void registerReturnsRawKeyAndStoresOnlyItsHash() {
        when(repository.save(any(ClientApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ClientApplicationResponse response = service.registerApplication(
                new ClientApplicationCreateRequest("Test app", "Description"));

        ArgumentCaptor<ClientApplication> captor = ArgumentCaptor.forClass(ClientApplication.class);
        verify(repository).save(captor.capture());
        assertNotNull(response.apiKey());
        assertEquals(43, response.apiKey().length());
        assertEquals(ApiKeyGenerator.hashApiKey(response.apiKey()), captor.getValue().getApiKeyHash());
        assertNotEquals(response.apiKey(), captor.getValue().getApiKeyHash());
        assertEquals(ApplicationState.ACTIVE, response.applicationState());
    }

    @Test
    void lookupHashesIncomingKeyAndDoesNotReturnIt() {
        ClientApplication application = application(ApplicationState.ACTIVE);
        when(repository.findByApiKeyHash(ApiKeyGenerator.hashApiKey("test-key")))
                .thenReturn(Optional.of(application));

        ClientApplicationResponse response = service.findByApikey("test-key");

        assertEquals("Test app", response.name());
        assertNull(response.apiKey());
    }

    @Test
    void disabledApplicationCannotAuthenticateOrRotateKey() {
        ClientApplication application = application(ApplicationState.DISABLED);
        String originalHash = application.getApiKeyHash();
        when(repository.findByApiKeyHash(ApiKeyGenerator.hashApiKey("test-key")))
                .thenReturn(Optional.of(application));

        assertThrows(IllegalStateException.class, () -> service.findByApikey("test-key"));
        assertThrows(IllegalStateException.class, () -> service.rotateApiKey("test-key"));
        assertThrows(IllegalStateException.class, () -> service.disableApplication("test-key"));
        assertEquals(originalHash, application.getApiKeyHash());
    }

    @Test
    void rotateReturnsNewRawKeyAndUpdatesHash() {
        ClientApplication application = application(ApplicationState.ACTIVE);
        when(repository.findByApiKeyHash(ApiKeyGenerator.hashApiKey("test-key")))
                .thenReturn(Optional.of(application));

        String newKey = service.rotateApiKey("test-key");

        assertNotEquals("test-key", newKey);
        assertEquals(ApiKeyGenerator.hashApiKey(newKey), application.getApiKeyHash());
    }

    @Test
    void disableChangesActiveApplicationState() {
        ClientApplication application = application(ApplicationState.ACTIVE);
        when(repository.findByApiKeyHash(ApiKeyGenerator.hashApiKey("test-key")))
                .thenReturn(Optional.of(application));

        service.disableApplication("test-key");

        assertEquals(ApplicationState.DISABLED, application.getApplicationState());
    }

    @Test
    void unknownKeyIsRejected() {
        when(repository.findByApiKeyHash(ApiKeyGenerator.hashApiKey("unknown")))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.findByApikey("unknown"));
    }

    @Test
    void nullAndBlankKeysAreRejectedBeforeLookup() {
        assertThrows(IllegalArgumentException.class, () -> service.findByApikey(null));
        assertThrows(IllegalArgumentException.class, () -> service.findByApikey("  "));
        verifyNoInteractions(repository);
    }

    private ClientApplication application(ApplicationState state) {
        ClientApplication application = new ClientApplication();
        application.setName("Test app");
        application.setApplicationState(state);
        application.setApiKeyHash(ApiKeyGenerator.hashApiKey("test-key"));
        return application;
    }
}

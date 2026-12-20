package dev.voska.JobScheduler.service;

import dev.voska.JobScheduler.dto.request.JobCreateRequest;
import dev.voska.JobScheduler.dto.request.JobScheduleRequest;
import dev.voska.JobScheduler.dto.request.JobUpdateRequest;
import dev.voska.JobScheduler.dto.response.JobResponse;
import dev.voska.JobScheduler.entity.Job;
import dev.voska.JobScheduler.exception.ResourceNotFoundException;
import dev.voska.JobScheduler.entity.ClientApplication;
import dev.voska.JobScheduler.repository.ClientApplicationRepository;
import dev.voska.JobScheduler.entity.enums.HttpMethod;
import dev.voska.JobScheduler.entity.enums.JobState;
import dev.voska.JobScheduler.entity.enums.ScheduleType;
import dev.voska.JobScheduler.mapper.JobMapper;
import dev.voska.JobScheduler.repository.JobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTests {

    private final UUID clientApplicationId = UUID.randomUUID();

    @Mock
    private ClientApplicationRepository clientApplicationRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private JobMapper jobMapper;

    @InjectMocks
    private JobService jobService;

    @Test
    void createJobSavesMappedEntity() {
        JobScheduleRequest schedule = new JobScheduleRequest(
                ScheduleType.ONCE, Instant.now().plusSeconds(3600), null, null, null, 1);
        JobCreateRequest request = new JobCreateRequest(
                "Test job", "https://example.com", HttpMethod.GET, null, 3, schedule);
        Job job = new Job();
        when(jobMapper.toEntity(request)).thenReturn(job);

        ClientApplication application = new ClientApplication();
        when(clientApplicationRepository.findById(clientApplicationId)).thenReturn(Optional.of(application));

        Job saved = new Job();
        JobResponse response = response(UUID.randomUUID());
        when(jobRepository.save(job)).thenReturn(saved);
        when(jobMapper.toResponse(saved)).thenReturn(response);

        assertSame(response, jobService.createJob(clientApplicationId, request));

        assertSame(application, job.getClientApplication());

        verify(jobRepository).save(job);
    }

    @Test
    void getJobReturnsMappedResponse() {
        UUID id = UUID.randomUUID();
        Job job = new Job();
        JobResponse response = response(id);
        when(jobRepository.findByIdAndClientApplicationId(id, clientApplicationId)).thenReturn(Optional.of(job));
        when(jobMapper.toResponse(job)).thenReturn(response);

        assertSame(response, jobService.getJob(clientApplicationId, id));
    }

    @Test
    void getJobsReturnsMappedResponsesInRepositoryOrder() {
        Job first = new Job();
        Job second = new Job();
        JobResponse firstResponse = response(UUID.randomUUID());
        JobResponse secondResponse = response(UUID.randomUUID());
        when(jobRepository.findByClientApplicationId(clientApplicationId)).thenReturn(List.of(first, second));
        when(jobMapper.toResponse(first)).thenReturn(firstResponse);
        when(jobMapper.toResponse(second)).thenReturn(secondResponse);

        assertEquals(List.of(firstResponse, secondResponse), jobService.getJobs(clientApplicationId));
    }

    @Test
    void getJobsReturnsEmptyListWhenNoJobsExist() {
        when(jobRepository.findByClientApplicationId(clientApplicationId)).thenReturn(List.of());

        assertTrue(jobService.getJobs(clientApplicationId).isEmpty());
        verifyNoInteractions(jobMapper);
    }

    @Test
    void pauseJobChangesStateToPaused() {
        UUID id = UUID.randomUUID();
        Job job = new Job();
        job.setJobState(JobState.ACTIVE);
        when(jobRepository.findByIdAndClientApplicationId(id, clientApplicationId)).thenReturn(Optional.of(job));

        jobService.pauseJob(clientApplicationId, id);

        assertEquals(JobState.PAUSED, job.getJobState());
    }

    @Test
    void resumeJobChangesStateToActive() {
        UUID id = UUID.randomUUID();
        Job job = new Job();
        job.setJobState(JobState.PAUSED);
        when(jobRepository.findByIdAndClientApplicationId(id, clientApplicationId)).thenReturn(Optional.of(job));

        jobService.resumeJob(clientApplicationId, id);

        assertEquals(JobState.ACTIVE, job.getJobState());
    }

    @Test
    void updateJobPassesRequestAndExistingEntityToMapper() {
        UUID id = UUID.randomUUID();
        Job job = new Job();
        JobUpdateRequest request = new JobUpdateRequest("Updated job", null, null, null, 5);
        when(jobRepository.findByIdAndClientApplicationId(id, clientApplicationId)).thenReturn(Optional.of(job));

        jobService.updateJob(clientApplicationId, id, request);

        verify(jobMapper).updateEntity(request, job);
    }

    @Test
    void getJobThrowsWhenJobDoesNotExist() {
        UUID id = missingJobId();

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> jobService.getJob(clientApplicationId, id));

        assertEquals("Job not found " + id, exception.getMessage());
        verifyNoInteractions(jobMapper);
    }

    @Test
    void pauseJobThrowsWhenJobDoesNotExist() {
        UUID id = missingJobId();

        assertThrows(ResourceNotFoundException.class, () -> jobService.pauseJob(clientApplicationId, id));
    }

    @Test
    void resumeJobThrowsWhenJobDoesNotExist() {
        UUID id = missingJobId();

        assertThrows(ResourceNotFoundException.class, () -> jobService.resumeJob(clientApplicationId, id));
    }

    @Test
    void updateJobThrowsWithoutMappingWhenJobDoesNotExist() {
        UUID id = missingJobId();
        JobUpdateRequest request = new JobUpdateRequest("Updated job", null, null, null, null);

        assertThrows(ResourceNotFoundException.class, () -> jobService.updateJob(clientApplicationId, id, request));
        verifyNoInteractions(jobMapper);
    }

    @Test
    void anotherApplicationCannotReadOrModifyOwnedJob() {
        UUID id = UUID.randomUUID();
        UUID otherApplicationId = UUID.randomUUID();
        Job job = new Job();
        job.setJobState(JobState.ACTIVE);
        JobResponse response = response(id);
        when(jobRepository.findByIdAndClientApplicationId(id, clientApplicationId))
                .thenReturn(Optional.of(job));
        when(jobRepository.findByIdAndClientApplicationId(id, otherApplicationId))
                .thenReturn(Optional.empty());
        when(jobMapper.toResponse(job)).thenReturn(response);
        JobUpdateRequest request = new JobUpdateRequest("Other name", null, null, null, null);

        assertSame(response, jobService.getJob(clientApplicationId, id));
        assertThrows(ResourceNotFoundException.class, () -> jobService.getJob(otherApplicationId, id));
        assertThrows(ResourceNotFoundException.class, () -> jobService.pauseJob(otherApplicationId, id));
        assertThrows(ResourceNotFoundException.class, () -> jobService.resumeJob(otherApplicationId, id));
        assertThrows(ResourceNotFoundException.class, () -> jobService.updateJob(otherApplicationId, id, request));
        verify(jobMapper, never()).updateEntity(any(), any());
        assertEquals(JobState.ACTIVE, job.getJobState());
    }

    @Test
    void createJobRejectsMissingApplicationBeforeSaving() {
        when(clientApplicationRepository.findById(clientApplicationId)).thenReturn(Optional.empty());
        JobCreateRequest request = new JobCreateRequest("Test job", "https://example.com",
                HttpMethod.GET, null, 3, new JobScheduleRequest(
                ScheduleType.ONCE, Instant.now().plusSeconds(3600), null, null, null, 1));

        assertThrows(ResourceNotFoundException.class, () -> jobService.createJob(clientApplicationId, request));
        verifyNoInteractions(jobMapper, jobRepository);
    }

    private UUID missingJobId() {
        UUID id = UUID.randomUUID();
        when(jobRepository.findByIdAndClientApplicationId(id, clientApplicationId)).thenReturn(Optional.empty());
        return id;
    }

    private JobResponse response(UUID id) {
        return new JobResponse(id, "Test job", "https://example.com", HttpMethod.GET,
                null, JobState.ACTIVE, 3, Instant.parse("2026-01-01T00:00:00Z"), null);
    }
}

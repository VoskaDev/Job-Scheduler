package dev.voska.JobScheduler.service;

import dev.voska.JobScheduler.dto.response.JobAttemptResponse;
import dev.voska.JobScheduler.dto.response.JobExecutionResponse;
import dev.voska.JobScheduler.entity.JobAttempt;
import dev.voska.JobScheduler.entity.JobExecution;
import dev.voska.JobScheduler.mapper.JobAttemptMapper;
import dev.voska.JobScheduler.mapper.JobExecutionMapper;
import dev.voska.JobScheduler.repository.JobAttemptRepository;
import dev.voska.JobScheduler.repository.JobExecutionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobHistoryOwnershipTests {

    @Mock
    private JobExecutionRepository executionRepository;
    @Mock
    private JobExecutionMapper executionMapper;
    @Mock
    private JobAttemptRepository attemptRepository;
    @Mock
    private JobAttemptMapper attemptMapper;

    @Test
    void executionHistoryUsesApplicationScope() {
        UUID owner = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();
        JobExecution execution = mock(JobExecution.class);
        JobExecutionResponse response = mock(JobExecutionResponse.class);
        when(executionRepository.findByJobIdAndJobClientApplicationIdOrderByScheduledAtDesc(jobId, owner))
                .thenReturn(List.of(execution));
        when(executionRepository.findByJobIdAndJobClientApplicationIdOrderByScheduledAtDesc(jobId, other))
                .thenReturn(List.of());
        when(executionMapper.toResponse(execution)).thenReturn(response);
        JobExecutionService service = new JobExecutionService(executionRepository, executionMapper);

        assertEquals(List.of(response), service.getJobExecutions(owner, jobId));
        assertTrue(service.getJobExecutions(other, jobId).isEmpty());
        verify(executionMapper, times(1)).toResponse(execution);
        verifyNoMoreInteractions(executionMapper);
    }

    @Test
    void attemptHistoryUsesApplicationScope() {
        UUID owner = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        UUID executionId = UUID.randomUUID();
        JobAttempt attempt = mock(JobAttempt.class);
        JobAttemptResponse response = mock(JobAttemptResponse.class);
        when(attemptRepository.findByJobExecutionIdAndJobExecutionJobClientApplicationIdOrderByAttemptNumberAsc(executionId, owner))
                .thenReturn(List.of(attempt));
        when(attemptRepository.findByJobExecutionIdAndJobExecutionJobClientApplicationIdOrderByAttemptNumberAsc(executionId, other))
                .thenReturn(List.of());
        when(attemptMapper.toResponse(attempt)).thenReturn(response);
        JobAttemptService service = new JobAttemptService(attemptRepository, attemptMapper);

        assertEquals(List.of(response), service.getJobAttempts(owner, executionId));
        assertTrue(service.getJobAttempts(other, executionId).isEmpty());
        verify(attemptMapper, times(1)).toResponse(attempt);
        verifyNoMoreInteractions(attemptMapper);
    }
}

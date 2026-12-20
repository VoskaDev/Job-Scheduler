package dev.voska.JobScheduler.service;

import dev.voska.JobScheduler.entity.Job;
import dev.voska.JobScheduler.entity.JobExecution;
import dev.voska.JobScheduler.repository.JobExecutionRepository;
import dev.voska.JobScheduler.repository.JobRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static dev.voska.JobScheduler.entity.enums.JobExecutionState.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExecutionClaimServiceTests {
    private final JobExecutionRepository executions = mock(JobExecutionRepository.class);
    private final JobRepository jobs = mock(JobRepository.class);
    private final ExecutionClaimService service = new ExecutionClaimService(executions, jobs);
    private final UUID jobId = UUID.randomUUID();
    private final UUID id = UUID.randomUUID();
    private final JobExecution execution = new JobExecution();

    private void queueExecution() {
        execution.setJobExecutionState(QUEUED);
        execution.setScheduledAt(Instant.now().minusSeconds(60));
        when(executions.findJobIdByExecutionId(id)).thenReturn(Optional.of(jobId));
        when(jobs.findByIdForUpdate(jobId)).thenReturn(Optional.of(new Job()));
        when(executions.findByIdForUpdate(id)).thenReturn(Optional.of(execution));
    }

    @Test
    void missingExecutionSkipsJobLock() {
        assertFalse(service.claim(id));
        verifyNoInteractions(jobs);
    }

    @Test
    void claimsOnlyOnceAndLocksJobBeforeExecution() {
        queueExecution();
        assertTrue(service.claim(id));
        var order = inOrder(jobs, executions);
        order.verify(jobs).findByIdForUpdate(jobId);
        order.verify(executions).findByIdForUpdate(id);
        assertEquals(RUNNING, execution.getJobExecutionState());
        Instant start = execution.getStartedAt();
        assertNotNull(start);
        assertFalse(service.claim(id));
        assertEquals(start, execution.getStartedAt());
    }

    @Test
    void runningSiblingBlocksClaim() {
        queueExecution();
        when(executions.existsByJobIdAndJobExecutionState(jobId, RUNNING)).thenReturn(true);
        assertStillQueued();
    }

    @Test
    void olderQueuedSiblingHasPriority() {
        queueExecution();
        when(executions.existsByJobIdAndJobExecutionStateAndScheduledAtBefore(
                jobId, QUEUED, execution.getScheduledAt())).thenReturn(true);
        assertStillQueued();
    }

    private void assertStillQueued() {
        assertFalse(service.claim(id));
        assertEquals(QUEUED, execution.getJobExecutionState());
        assertNull(execution.getStartedAt());
    }
}

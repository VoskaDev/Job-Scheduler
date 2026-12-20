package dev.voska.JobScheduler.scheduler;

import dev.voska.JobScheduler.repository.JobExecutionRepository;
import dev.voska.JobScheduler.service.ExecutionClaimService;
import org.junit.jupiter.api.Test;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExecutionWorkerTests {
    private final JobExecutionRepository executions = mock(JobExecutionRepository.class);
    private final ExecutionClaimService claims = mock(ExecutionClaimService.class);
    private final UUID first = UUID.randomUUID();
    private final UUID second = UUID.randomUUID();

    private ExecutionWorker worker(ThreadPoolTaskExecutor pool) {
        var worker = new ExecutionWorker(executions, pool, claims);
        ReflectionTestUtils.setField(worker, "batchSize", 2);
        when(executions.findQueuedExecutionIds(PageRequest.of(0, 2))).thenReturn(List.of(first, second));
        return worker;
    }

    @Test
    void failedClaimDoesNotPreventNextTaskOnWorkerThread() throws InterruptedException {
        var pool = new ThreadPoolTaskExecutor();
        pool.setThreadNamePrefix("test-worker-");
        pool.initialize();
        try {
            var finished = new CountDownLatch(1);
            when(claims.claim(second)).thenAnswer(call -> {
                if (Thread.currentThread().getName().startsWith("test-worker-")) finished.countDown();
                return true;
            });
            worker(pool).processQueuedExecutions();
            assertTrue(finished.await(5, TimeUnit.SECONDS));
            verify(claims).claim(first);
            verify(claims).claim(second);
        } finally {
            pool.shutdown();
        }
    }

    @Test
    void rejectionStopsBatchBeforeClaiming() {
        var pool = mock(ThreadPoolTaskExecutor.class);
        doThrow(new TaskRejectedException("Full")).when(pool).execute(any(Runnable.class));
        worker(pool).processQueuedExecutions();
        verify(pool, times(1)).execute(any(Runnable.class));
        verifyNoInteractions(claims);
    }
}

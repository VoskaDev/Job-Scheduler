package dev.voska.JobScheduler.scheduler;

import dev.voska.JobScheduler.repository.JobExecutionRepository;
import dev.voska.JobScheduler.service.ExecutionClaimService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExecutionWorker {


    private final JobExecutionRepository jobExecutionRepository;
    private final ThreadPoolTaskExecutor jobTaskExecutor;
    private final ExecutionClaimService executionClaimService;
    @Value("${scheduler.worker.batch-size}")
    private int batchSize;


    @Scheduled(fixedDelayString = "${scheduler.worker.poll-interval-ms}")
    public void processQueuedExecutions() {
        List<UUID> jobExecutionIds = jobExecutionRepository.findQueuedExecutionIds(PageRequest.of(0,batchSize));

        for (UUID jobExecutionId : jobExecutionIds){
            try {
                jobTaskExecutor.execute(() -> {
                    if (!executionClaimService.claim(jobExecutionId))
                        return;

                    String threadName = Thread.currentThread().getName();
                    log.info("Execution ID: {}, running thread: {} ", jobExecutionId, threadName);
                });
            } catch (TaskRejectedException e){
                log.warn("Task rejected. Execution ID: {}", jobExecutionId, e);
                break;
            }
        }
    }
}

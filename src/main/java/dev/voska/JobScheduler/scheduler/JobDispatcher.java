package dev.voska.JobScheduler.scheduler;


import dev.voska.JobScheduler.entity.Job;
import dev.voska.JobScheduler.entity.JobExecution;
import dev.voska.JobScheduler.entity.JobSchedule;
import dev.voska.JobScheduler.entity.enums.ApplicationState;
import dev.voska.JobScheduler.entity.enums.JobExecutionState;
import dev.voska.JobScheduler.entity.enums.JobState;
import dev.voska.JobScheduler.repository.JobExecutionRepository;
import dev.voska.JobScheduler.repository.JobScheduleRepository;
import dev.voska.JobScheduler.util.ScheduleCalculator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class JobDispatcher {

    private final JobScheduleRepository jobScheduleRepository;
    private final JobExecutionRepository jobExecutionRepository;


    @Transactional
    public void dispatch(UUID scheduleId) {
        JobSchedule schedule = jobScheduleRepository.findByIdForUpdate(scheduleId)
                .orElse(null);

        if (schedule == null) {
            log.warn("Schedule not found: {}", scheduleId);
            return;
        }

        Job job = schedule.getJob();
        Instant currentTime = Instant.now();

        if (job.getJobState() != JobState.ACTIVE)
            return;

        if (job.getClientApplication().getApplicationState() != ApplicationState.ACTIVE)
            return;

        if (schedule.getNextExecutionAt() == null)
            return;

        if (schedule.getNextExecutionAt().isAfter(currentTime))
            return;

        Integer maxRepeat = schedule.getMaxRepeat();
        if (maxRepeat != null && schedule.getExecutionCount() >= maxRepeat) {
            schedule.setNextExecutionAt(null);
            return;
        }

        JobExecution execution = new JobExecution();
        execution.setJob(job);
        execution.setScheduledAt(schedule.getNextExecutionAt());
        execution.setJobExecutionState(JobExecutionState.QUEUED);
        execution.setAttemptCount(0);
        jobExecutionRepository.save(execution);

        schedule.setExecutionCount(schedule.getExecutionCount() + 1);

        if (maxRepeat != null && schedule.getExecutionCount() >= maxRepeat) {
            schedule.setNextExecutionAt(null);
        } else {
            switch (schedule.getScheduleType()) {
                case ONCE, FIXED_INTERVAL -> schedule.setNextExecutionAt(null);
                case CRON -> schedule.setNextExecutionAt(ScheduleCalculator.calculateNextCronExecutionAt(
                        schedule.getCronExpression(), schedule.getTimezone(), currentTime));
            }
        }
        log.info("Execution created, ID: {}", execution.getId());
    }
}

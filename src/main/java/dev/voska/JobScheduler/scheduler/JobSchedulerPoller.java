package dev.voska.JobScheduler.scheduler;

import dev.voska.JobScheduler.entity.JobSchedule;
import dev.voska.JobScheduler.repository.JobScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobSchedulerPoller {

    private final JobScheduleRepository jobScheduleRepository;
    private final JobDispatcher jobDispatcher;

    @Scheduled(fixedDelayString = "${scheduler.poll-interval-ms}")
    public void pollDueJobs(){
        Instant current = Instant.now();
        List<JobSchedule> schedules = jobScheduleRepository.findDueSchedules(current);

        for (JobSchedule schedule: schedules){
        try {
            jobDispatcher.dispatch(schedule.getId());
        }catch (Exception e){
            log.error("Job dispatch failed. Schedule ID: {}",schedule.getId(),e);
        }
        }
    }

}

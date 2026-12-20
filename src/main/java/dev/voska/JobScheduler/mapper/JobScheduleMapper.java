package dev.voska.JobScheduler.mapper;

import dev.voska.JobScheduler.dto.request.JobScheduleRequest;
import dev.voska.JobScheduler.dto.response.JobScheduleResponse;
import dev.voska.JobScheduler.entity.JobSchedule;
import dev.voska.JobScheduler.util.ScheduleCalculator;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class JobScheduleMapper {

    public JobScheduleResponse toResponse(JobSchedule schedule) {
        return new JobScheduleResponse(
                schedule.getId(),
                schedule.getScheduleType(),
                schedule.getExecuteAt(),
                schedule.getIntervalSeconds(),
                schedule.getCronExpression(),
                schedule.getTimezone(),
                schedule.getNextExecutionAt(),
                schedule.getMaxRepeat(),
                schedule.getExecutionCount()
        );
    }

    public void updateEntity(JobScheduleRequest request, JobSchedule schedule) {
        Instant nextExecutionAt = ScheduleCalculator.calculateNextExecutionAt(request);
        schedule.setScheduleType(request.scheduleType());
        schedule.setExecuteAt(request.executeAt());
        schedule.setIntervalSeconds(request.intervalSeconds());
        schedule.setCronExpression(request.cronExpression());
        schedule.setTimezone(request.timezone());
        schedule.setMaxRepeat(request.maxRepeat());
        schedule.setNextExecutionAt(nextExecutionAt);
    }
}

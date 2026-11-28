package dev.voska.JobScheduler.mapper;

import dev.voska.JobScheduler.dto.request.JobCreateRequest;
import dev.voska.JobScheduler.dto.request.JobScheduleRequest;
import dev.voska.JobScheduler.dto.request.JobUpdateRequest;
import dev.voska.JobScheduler.dto.response.JobResponse;
import dev.voska.JobScheduler.dto.response.JobScheduleResponse;
import dev.voska.JobScheduler.entity.Job;
import dev.voska.JobScheduler.entity.JobSchedule;
import dev.voska.JobScheduler.entity.enums.JobState;
import dev.voska.JobScheduler.util.ScheduleCalculator;
import org.springframework.stereotype.Component;


@Component
public class JobMapper {

    public Job toEntity(JobCreateRequest request){
        JobScheduleRequest scheduleRequest = request.schedule();
        Job job = new Job();
        job.setName(request.name());
        job.setTargetUrl(request.targetUrl());
        job.setHttpMethod(request.httpMethod());
        job.setRequestBody(request.requestBody());
        job.setMaxRetry(request.maxRetry());
        job.setJobState(JobState.ACTIVE);
        
        JobSchedule jobSchedule = new JobSchedule();
        jobSchedule.setJob(job);
        jobSchedule.setScheduleType(scheduleRequest.scheduleType());
        jobSchedule.setCronExpression(scheduleRequest.cronExpression());
        jobSchedule.setTimezone(scheduleRequest.timezone());
        jobSchedule.setIntervalSeconds(scheduleRequest.intervalSeconds());
        jobSchedule.setExecuteAt(scheduleRequest.executeAt());
        jobSchedule.setMaxRepeat(scheduleRequest.maxRepeat());
        jobSchedule.setExecutionCount(0);
        jobSchedule.setNextExecutionAt(ScheduleCalculator.calculateNextExecutionAt(scheduleRequest));
        job.setJobSchedule(jobSchedule);

        return job;
    }

    public JobResponse toResponse(Job job) {
        return new JobResponse(
                job.getId(),
                job.getName(),
                job.getTargetUrl(),
                job.getHttpMethod(),
                job.getRequestBody(),
                job.getJobState(),
                job.getMaxRetry(),
                job.getCreatedAt(),
                toResponse(job.getJobSchedule())
        );
    }

    public JobScheduleResponse toResponse(JobSchedule schedule) {
        if (schedule == null) {
            return null;
        }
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

    public void updateEntity(JobUpdateRequest request, Job job) {
        if (request.name() != null) {
            job.setName(request.name());
        }
        if (request.targetUrl() != null) {
            job.setTargetUrl(request.targetUrl());
        }
        if (request.httpMethod() != null) {
            job.setHttpMethod(request.httpMethod());
        }
        if (request.requestBody() != null) {
            job.setRequestBody(request.requestBody());
        }
        if (request.maxRetry() != null) {
            job.setMaxRetry(request.maxRetry());
        }
    }
}

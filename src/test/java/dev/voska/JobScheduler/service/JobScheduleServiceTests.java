package dev.voska.JobScheduler.service;

import dev.voska.JobScheduler.dto.request.JobScheduleRequest;
import dev.voska.JobScheduler.entity.Job;
import dev.voska.JobScheduler.exception.ResourceNotFoundException;
import dev.voska.JobScheduler.entity.JobSchedule;
import dev.voska.JobScheduler.entity.enums.JobState;
import dev.voska.JobScheduler.entity.enums.ScheduleType;
import dev.voska.JobScheduler.mapper.JobScheduleMapper;
import dev.voska.JobScheduler.repository.JobScheduleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobScheduleServiceTests {

    private final UUID clientApplicationId = UUID.randomUUID();

    @Mock
    private JobScheduleRepository repository;

    private JobScheduleService service;

    @BeforeEach
    void setUp() {
        service = new JobScheduleService(repository, new JobScheduleMapper());
    }

    @Test
    void updateReplacesScheduleAndPreservesExecutionCountAndJobState() {
        UUID id = UUID.randomUUID();
        Job job = new Job();
        job.setJobState(JobState.PAUSED);
        JobSchedule schedule = new JobSchedule();
        schedule.setJob(job);
        schedule.setScheduleType(ScheduleType.CRON);
        schedule.setCronExpression("0 0 9 * * *");
        schedule.setTimezone("Europe/Istanbul");
        schedule.setExecutionCount(4);
        when(repository.findByIdAndJobClientApplicationId(id, clientApplicationId)).thenReturn(Optional.of(schedule));
        Instant executeAt = Instant.now().plusSeconds(3600);

        service.updateJobSchedule(clientApplicationId, id, new JobScheduleRequest(
                ScheduleType.FIXED_INTERVAL, executeAt, 60L, null, null, 10));

        assertEquals(ScheduleType.FIXED_INTERVAL, schedule.getScheduleType());
        assertEquals(executeAt, schedule.getNextExecutionAt());
        assertEquals(60L, schedule.getIntervalSeconds());
        assertNull(schedule.getCronExpression());
        assertNull(schedule.getTimezone());
        assertEquals(10, schedule.getMaxRepeat());
        assertEquals(4, schedule.getExecutionCount());
        assertSame(job, schedule.getJob());
        assertEquals(JobState.PAUSED, job.getJobState());
    }

    @Test
    void getReturnsScheduleResponse() {
        UUID id = UUID.randomUUID();
        JobSchedule schedule = new JobSchedule();
        schedule.setScheduleType(ScheduleType.ONCE);
        schedule.setNextExecutionAt(Instant.parse("2030-01-01T00:00:00Z"));
        when(repository.findByIdAndJobClientApplicationId(id, clientApplicationId)).thenReturn(Optional.of(schedule));

        var response = service.getJobSchedule(clientApplicationId, id);

        assertEquals(ScheduleType.ONCE, response.scheduleType());
        assertEquals(schedule.getNextExecutionAt(), response.nextExecutionAt());
    }

    @Test
    void anotherApplicationCannotReadOrUpdateSchedule() {
        UUID id = UUID.randomUUID();
        UUID otherApplicationId = UUID.randomUUID();
        JobSchedule schedule = new JobSchedule();
        schedule.setScheduleType(ScheduleType.ONCE);
        Instant originalTime = Instant.now().plusSeconds(3600);
        schedule.setExecuteAt(originalTime);
        when(repository.findByIdAndJobClientApplicationId(id, clientApplicationId))
                .thenReturn(Optional.of(schedule));
        when(repository.findByIdAndJobClientApplicationId(id, otherApplicationId))
                .thenReturn(Optional.empty());
        JobScheduleRequest request = new JobScheduleRequest(
                ScheduleType.ONCE, originalTime.plusSeconds(3600), null, null, null, 1);

        assertEquals(originalTime, service.getJobSchedule(clientApplicationId, id).executeAt());
        assertThrows(ResourceNotFoundException.class, () -> service.getJobSchedule(otherApplicationId, id));
        assertThrows(ResourceNotFoundException.class, () -> service.updateJobSchedule(otherApplicationId, id, request));
        assertEquals(originalTime, schedule.getExecuteAt());
    }

    @Test
    void missingScheduleIsRejectedForReadAndUpdate() {
        UUID id = UUID.randomUUID();
        when(repository.findByIdAndJobClientApplicationId(id, clientApplicationId)).thenReturn(Optional.empty());
        JobScheduleRequest request = new JobScheduleRequest(
                ScheduleType.ONCE, Instant.now().plusSeconds(3600), null, null, null, 1);

        assertThrows(ResourceNotFoundException.class, () -> service.getJobSchedule(clientApplicationId, id));
        assertThrows(ResourceNotFoundException.class, () -> service.updateJobSchedule(clientApplicationId, id, request));
    }
}

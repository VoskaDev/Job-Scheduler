package dev.voska.JobScheduler.mapper;

import dev.voska.JobScheduler.dto.request.JobCreateRequest;
import dev.voska.JobScheduler.dto.request.JobScheduleRequest;
import dev.voska.JobScheduler.dto.request.JobUpdateRequest;
import dev.voska.JobScheduler.entity.Job;
import dev.voska.JobScheduler.entity.enums.HttpMethod;
import dev.voska.JobScheduler.entity.enums.JobState;
import dev.voska.JobScheduler.entity.enums.ScheduleType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class JobMapperTests {

    private final JobMapper mapper = new JobMapper();

    @Test
    void onceUsesRequestedTimeAndInitializesJob() {
        Instant executeAt = Instant.now().plusSeconds(3600);
        Job job = mapper.toEntity(request(new JobScheduleRequest(
                ScheduleType.ONCE, executeAt, null, null, null, 1)));

        assertEquals(executeAt, job.getJobSchedule().getNextExecutionAt());
        assertEquals(JobState.ACTIVE, job.getJobState());
        assertEquals(0, job.getJobSchedule().getExecutionCount());
        assertSame(job, job.getJobSchedule().getJob());
    }

    @Test
    void fixedIntervalUsesExplicitStartTime() {
        Instant executeAt = Instant.now().plusSeconds(3600);
        Job job = mapper.toEntity(request(new JobScheduleRequest(
                ScheduleType.FIXED_INTERVAL, executeAt, 60L, null, null, 10)));

        assertEquals(executeAt, job.getJobSchedule().getNextExecutionAt());
    }

    @Test
    void fixedIntervalWithoutStartWaitsOneInterval() {
        Instant earliest = Instant.now().plusSeconds(60);
        Job job = mapper.toEntity(request(new JobScheduleRequest(
                ScheduleType.FIXED_INTERVAL, null, 60L, null, null, null)));
        Instant latest = Instant.now().plusSeconds(60);
        Instant actual = job.getJobSchedule().getNextExecutionAt();

        assertFalse(actual.isBefore(earliest));
        assertFalse(actual.isAfter(latest));
    }

    @Test
    void cronUsesRequestedTimezone() {
        Instant before = Instant.now();
        Job job = mapper.toEntity(request(new JobScheduleRequest(
                ScheduleType.CRON, null, null, "0 0 9 * * *", "Asia/Kathmandu", null)));
        Instant after = Instant.now();
        Instant actual = job.getJobSchedule().getNextExecutionAt();

        assertTrue(actual.isAfter(before));
        assertFalse(actual.isAfter(after.plusSeconds(86400)));
        assertEquals(LocalTime.of(9, 0), actual.atZone(ZoneId.of("Asia/Kathmandu")).toLocalTime());
    }

    @Test
    void cronWithoutPossibleDateIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> mapper.toEntity(request(
                new JobScheduleRequest(ScheduleType.CRON, null, null,
                        "0 0 0 30 2 *", "UTC", null))));
    }

    private JobCreateRequest request(JobScheduleRequest schedule) {
        return new JobCreateRequest("test", "https://example.com", HttpMethod.GET, null, 3, schedule);
    }

    @Test
    void updateEntityPreservesExistingValuesWhenRequestFieldsAreNull() {

        Job job = new Job();
        job.setName("Old Job");
        job.setTargetUrl("https://example.com/old");
        job.setHttpMethod(HttpMethod.GET);
        job.setMaxRetry(3);

        JobUpdateRequest request = new JobUpdateRequest(
                "Updated Job",
                null,
                null,
                null,
                null
        );

        mapper.updateEntity(request, job);

        assertAll(
                () -> assertEquals("Updated Job", job.getName()),
                () -> assertEquals(
                        "https://example.com/old",
                        job.getTargetUrl()
                ),
                () -> assertEquals(HttpMethod.GET, job.getHttpMethod()),
                () -> assertEquals(3, job.getMaxRetry())
        );
    }
}

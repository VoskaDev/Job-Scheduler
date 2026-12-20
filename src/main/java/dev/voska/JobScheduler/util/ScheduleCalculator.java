package dev.voska.JobScheduler.util;

import dev.voska.JobScheduler.dto.request.JobScheduleRequest;
import org.springframework.scheduling.support.CronExpression;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class ScheduleCalculator {

    // Use the execution's first start and final finish, including all retries.
    public static Instant calculateNextFixedIntervalExecutionAt(Instant startedAt, Instant finishedAt,
                                                                long intervalSeconds) {
        if (startedAt == null || finishedAt == null) {
            throw new IllegalArgumentException("Execution start and final finish times are required");
        }
        if (intervalSeconds <= 0 || finishedAt.isBefore(startedAt)) {
            throw new IllegalArgumentException("Invalid execution times or interval");
        }
        Instant plannedExecutionAt = startedAt.plusSeconds(intervalSeconds);
        return finishedAt.isAfter(plannedExecutionAt) ? finishedAt : plannedExecutionAt;
    }

    public static Instant calculateNextExecutionAt(JobScheduleRequest request) {
        return switch (request.scheduleType()) {
            case ONCE -> request.executeAt();
            case FIXED_INTERVAL -> request.executeAt() != null
                    ? request.executeAt()
                    : Instant.now().plusSeconds(request.intervalSeconds());
            case CRON -> calculateNextCronExecutionAt(
                    request.cronExpression(), request.timezone(), Instant.now());
        };
    }

    public static Instant calculateNextCronExecutionAt(String expression, String timezone, Instant after) {
        ZoneId zone = ZoneId.of(timezone);
        ZonedDateTime next = CronExpression.parse(expression).next(after.atZone(zone));
        if (next == null) {
            throw new IllegalArgumentException("Cron expression has no next execution time");
        }
        return next.toInstant();
    }
}

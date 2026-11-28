
package dev.voska.JobScheduler.dto.request;

import dev.voska.JobScheduler.entity.enums.ScheduleType;
import jakarta.validation.constraints.*;

import java.time.Instant;

public record JobScheduleRequest(

        @NotNull
        ScheduleType scheduleType,

        @Future
        Instant executeAt,

        @Positive
        Long intervalSeconds,

        @Size(max = 255)
        String cronExpression,

        @Size(max = 255)
        String timezone,

        @Positive
        Integer maxRepeat

) {

    @AssertTrue(message = "Invalid schedule configuration")
    public boolean isValidScheduleConfiguration() {

        if (scheduleType == null) {
            return true;
        }

        return switch (scheduleType) {

            case ONCE ->
                    executeAt != null
                            && intervalSeconds == null
                            && isBlank(cronExpression)
                            && isBlank(timezone)
                            && (maxRepeat == null || maxRepeat == 1);

            case FIXED_INTERVAL ->
                    intervalSeconds != null
                            && isBlank(cronExpression)
                            && isBlank(timezone);

            case CRON ->
                    !isBlank(cronExpression)
                            && !isBlank(timezone)
                            && executeAt == null
                            && intervalSeconds == null;
        };
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

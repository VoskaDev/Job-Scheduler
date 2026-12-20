package dev.voska.JobScheduler.util;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleCalculatorTests {

    private final Instant startedAt = Instant.parse("2026-01-01T12:00:00Z");

    @Test
    void shortExecutionWaitsUntilIntervalEnds() {
        assertEquals(Instant.parse("2026-01-01T12:01:00Z"),
                ScheduleCalculator.calculateNextFixedIntervalExecutionAt(
                        startedAt, Instant.parse("2026-01-01T12:00:20Z"), 60));
    }

    @Test
    void longExecutionContinuesAtFinalFinishIncludingRetries() {
        assertEquals(Instant.parse("2026-01-01T12:01:30Z"),
                ScheduleCalculator.calculateNextFixedIntervalExecutionAt(
                        startedAt, Instant.parse("2026-01-01T12:01:30Z"), 60));
    }

    @Test
    void executionFinishingAtBoundaryContinuesAtThatTime() {
        assertEquals(Instant.parse("2026-01-01T12:01:00Z"),
                ScheduleCalculator.calculateNextFixedIntervalExecutionAt(
                        startedAt, Instant.parse("2026-01-01T12:01:00Z"), 60));
    }

    @Test
    void unfinishedExecutionCannotCalculateNextRun() {
        assertThrows(IllegalArgumentException.class,
                () -> ScheduleCalculator.calculateNextFixedIntervalExecutionAt(startedAt, null, 60));
        assertThrows(IllegalArgumentException.class,
                () -> ScheduleCalculator.calculateNextFixedIntervalExecutionAt(null, startedAt, 60));
    }

    @Test
    void invalidIntervalAndReversedTimesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ScheduleCalculator.calculateNextFixedIntervalExecutionAt(startedAt, startedAt, 0));
        assertThrows(IllegalArgumentException.class,
                () -> ScheduleCalculator.calculateNextFixedIntervalExecutionAt(startedAt, startedAt, -1));
        assertThrows(IllegalArgumentException.class,
                () -> ScheduleCalculator.calculateNextFixedIntervalExecutionAt(startedAt, startedAt.minusSeconds(1), 60));
    }
}

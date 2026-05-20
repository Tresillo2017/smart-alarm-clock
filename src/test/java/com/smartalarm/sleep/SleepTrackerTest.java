package com.smartalarm.sleep;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class SleepTrackerTest {

    private SleepTracker tracker;

    @BeforeEach
    void setUp() {
        tracker = new SleepTracker();
    }

    @Test
    void emptyTrackerReturnsZeroStats() {
        SleepStatistics stats = tracker.getStatistics();
        assertEquals(0.0, stats.getAvgHours());
        assertEquals(0, stats.getTotalSnoozes());
        assertEquals(0.0, stats.getPunctualityRate());
    }

    @Test
    void sessionRecordedCorrectly() {
        LocalDateTime sleepTime = LocalDateTime.of(2026, 5, 20, 23, 0);
        LocalDateTime wakeTime = LocalDateTime.of(2026, 5, 21, 7, 0);
        SleepSession session = new SleepSession(sleepTime, wakeTime, 0);
        tracker.recordSession(session);
        assertEquals(1, tracker.getSessionCount());
    }

    @Test
    void avgHoursCalculatedCorrectly() {
        tracker.recordSession(new SleepSession(
            LocalDateTime.of(2026, 5, 20, 23, 0),
            LocalDateTime.of(2026, 5, 21, 7, 0), 0));
        tracker.recordSession(new SleepSession(
            LocalDateTime.of(2026, 5, 21, 22, 0),
            LocalDateTime.of(2026, 5, 22, 6, 0), 0));
        assertEquals(8.0, tracker.getStatistics().getAvgHours(), 0.01);
    }

    @Test
    void totalSnoozesAccumulated() {
        tracker.recordSession(new SleepSession(
            LocalDateTime.of(2026, 5, 20, 23, 0),
            LocalDateTime.of(2026, 5, 21, 7, 0), 2));
        tracker.recordSession(new SleepSession(
            LocalDateTime.of(2026, 5, 21, 23, 0),
            LocalDateTime.of(2026, 5, 22, 7, 0), 3));
        assertEquals(5, tracker.getStatistics().getTotalSnoozes());
    }

    @Test
    void punctualityRateCalculatedCorrectly() {
        tracker.recordSession(new SleepSession(
            LocalDateTime.of(2026, 5, 20, 23, 0),
            LocalDateTime.of(2026, 5, 21, 7, 0), 1));
        tracker.recordSession(new SleepSession(
            LocalDateTime.of(2026, 5, 21, 23, 0),
            LocalDateTime.of(2026, 5, 22, 7, 0), 3));
        assertEquals(50.0, tracker.getStatistics().getPunctualityRate(), 0.01);
    }
}

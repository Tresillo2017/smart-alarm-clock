package com.smartalarm.snooze;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class SnoozeManagerTest {

    private SnoozeManager snoozeManager;

    @BeforeEach
    void setUp() {
        snoozeManager = new SnoozeManager(5, 5);
    }

    @Test
    void snoozeReturnsTimeInFuture() {
        LocalDateTime now = LocalDateTime.of(2026, 5, 20, 7, 30);
        LocalDateTime snoozed = snoozeManager.snooze("alarm-1", now);
        assertEquals(LocalDateTime.of(2026, 5, 20, 7, 35), snoozed);
    }

    @Test
    void snoozeCountIncrementsPerAlarm() {
        LocalDateTime now = LocalDateTime.of(2026, 5, 20, 7, 30);
        snoozeManager.snooze("alarm-1", now);
        snoozeManager.snooze("alarm-1", now.plusMinutes(5));
        assertEquals(2, snoozeManager.getSnoozeCount("alarm-1"));
    }

    @Test
    void maxSnoozesReachedReturnsFalse() {
        LocalDateTime now = LocalDateTime.of(2026, 5, 20, 7, 0);
        for (int i = 0; i < 5; i++) {
            snoozeManager.snooze("alarm-1", now.plusMinutes(i * 5L));
        }
        assertFalse(snoozeManager.canSnooze("alarm-1"));
    }

    @Test
    void resetClearsSnoozeCount() {
        LocalDateTime now = LocalDateTime.of(2026, 5, 20, 7, 0);
        snoozeManager.snooze("alarm-1", now);
        snoozeManager.reset("alarm-1");
        assertEquals(0, snoozeManager.getSnoozeCount("alarm-1"));
        assertTrue(snoozeManager.canSnooze("alarm-1"));
    }

    @Test
    void differentAlarmsHaveIndependentCounts() {
        LocalDateTime now = LocalDateTime.of(2026, 5, 20, 7, 0);
        snoozeManager.snooze("alarm-1", now);
        snoozeManager.snooze("alarm-1", now.plusMinutes(5));
        snoozeManager.snooze("alarm-2", now);
        assertEquals(2, snoozeManager.getSnoozeCount("alarm-1"));
        assertEquals(1, snoozeManager.getSnoozeCount("alarm-2"));
    }
}

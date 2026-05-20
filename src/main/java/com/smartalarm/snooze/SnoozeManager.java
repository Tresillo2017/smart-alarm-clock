package com.smartalarm.snooze;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class SnoozeManager {

    private final int maxSnoozes;
    private final int snoozeIntervalMinutes;
    private final Map<String, Integer> snoozeCounts = new HashMap<>();

    public SnoozeManager(int maxSnoozes, int snoozeIntervalMinutes) {
        this.maxSnoozes = maxSnoozes;
        this.snoozeIntervalMinutes = snoozeIntervalMinutes;
    }

    public LocalDateTime snooze(String alarmId, LocalDateTime currentTime) {
        int count = snoozeCounts.getOrDefault(alarmId, 0);
        snoozeCounts.put(alarmId, count + 1);
        return currentTime.plusMinutes(snoozeIntervalMinutes);
    }

    public boolean canSnooze(String alarmId) {
        return snoozeCounts.getOrDefault(alarmId, 0) < maxSnoozes;
    }

    public int getSnoozeCount(String alarmId) {
        return snoozeCounts.getOrDefault(alarmId, 0);
    }

    public void reset(String alarmId) {
        snoozeCounts.remove(alarmId);
    }
}

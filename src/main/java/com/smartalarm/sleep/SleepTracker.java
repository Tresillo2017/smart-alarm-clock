package com.smartalarm.sleep;

import java.util.ArrayList;
import java.util.List;

public class SleepTracker {

    private final List<SleepSession> sessions = new ArrayList<>();

    public void recordSession(SleepSession session) {
        sessions.add(session);
    }

    public int getSessionCount() {
        return sessions.size();
    }

    public SleepStatistics getStatistics() {
        if (sessions.isEmpty()) {
            return new SleepStatistics(0.0, 0, 0.0);
        }
        double avgHours = sessions.stream()
            .mapToDouble(SleepSession::getHoursSlept)
            .average()
            .orElse(0.0);
        int totalSnoozes = sessions.stream()
            .mapToInt(SleepSession::getSnoozeCount)
            .sum();
        double punctualityRate = sessions.stream()
            .filter(SleepSession::isOnTime)
            .count() * 100.0 / sessions.size();
        return new SleepStatistics(avgHours, totalSnoozes, punctualityRate);
    }
}

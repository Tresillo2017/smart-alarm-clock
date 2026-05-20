package com.smartalarm.alarm;

import java.util.List;
import java.util.stream.Collectors;

public class ConflictDetector {

    private final int thresholdMinutes;

    public ConflictDetector(int thresholdMinutes) {
        this.thresholdMinutes = thresholdMinutes;
    }

    public List<Alarm> findConflicts(Alarm candidate, List<Alarm> existing) {
        int candidateMinutes = toMinutes(candidate.getHour(), candidate.getMinute());
        return existing.stream()
            .filter(Alarm::isActive)
            .filter(a -> a.getRepeatSchedule().sharesAnyDayWith(candidate.getRepeatSchedule()))
            .filter(a -> Math.abs(toMinutes(a.getHour(), a.getMinute()) - candidateMinutes) < thresholdMinutes)
            .collect(Collectors.toList());
    }

    private int toMinutes(int hour, int minute) {
        return hour * 60 + minute;
    }
}

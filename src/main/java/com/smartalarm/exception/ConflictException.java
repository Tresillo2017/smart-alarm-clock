package com.smartalarm.exception;

import java.util.List;

public class ConflictException extends RuntimeException {
    private final List<String> conflictingAlarmIds;

    public ConflictException(List<String> conflictingAlarmIds) {
        super("Alarm conflicts with existing alarms: " + conflictingAlarmIds);
        this.conflictingAlarmIds = List.copyOf(conflictingAlarmIds);
    }

    public List<String> getConflictingAlarmIds() {
        return conflictingAlarmIds;
    }
}

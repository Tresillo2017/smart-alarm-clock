package com.smartalarm.exception;

public class AlarmNotFoundException extends RuntimeException {
    public AlarmNotFoundException(String id) {
        super("Alarm not found: " + id);
    }
}

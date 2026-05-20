package com.smartalarm.exception;

public class InvalidAlarmException extends RuntimeException {
    public InvalidAlarmException(String message) {
        super(message);
    }
}

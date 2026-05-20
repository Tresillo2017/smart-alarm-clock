package com.smartalarm.exception;

public class ChallengeNotSolvedException extends RuntimeException {
    public ChallengeNotSolvedException() {
        super("Cannot stop alarm: math challenge not solved");
    }
}

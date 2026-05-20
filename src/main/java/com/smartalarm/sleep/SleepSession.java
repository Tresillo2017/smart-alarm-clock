package com.smartalarm.sleep;

import java.time.Duration;
import java.time.LocalDateTime;

public class SleepSession {

    private final LocalDateTime sleepTime;
    private final LocalDateTime wakeTime;
    private final int snoozeCount;
    private final boolean onTime;

    public SleepSession(LocalDateTime sleepTime, LocalDateTime wakeTime, int snoozeCount) {
        this.sleepTime = sleepTime;
        this.wakeTime = wakeTime;
        this.snoozeCount = snoozeCount;
        this.onTime = snoozeCount <= 1;
    }

    public double getHoursSlept() {
        return Duration.between(sleepTime, wakeTime).toMinutes() / 60.0;
    }

    public LocalDateTime getSleepTime() { return sleepTime; }
    public LocalDateTime getWakeTime() { return wakeTime; }
    public int getSnoozeCount() { return snoozeCount; }
    public boolean isOnTime() { return onTime; }
}

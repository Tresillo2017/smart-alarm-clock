package com.smartalarm.alarm;

import com.smartalarm.exception.InvalidAlarmException;
import com.smartalarm.schedule.RepeatSchedule;
import com.smartalarm.sound.SoundProfile;
import java.time.DayOfWeek;
import java.util.UUID;

public class Alarm {

    private final String id;
    private String name;
    private int hour;
    private int minute;
    private boolean active;
    private boolean challengeRequired;
    private RepeatSchedule repeatSchedule;
    private SoundProfile soundProfile;

    public Alarm(String name, int hour, int minute, RepeatSchedule repeatSchedule, SoundProfile soundProfile) {
        validate(name, hour, minute);
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.hour = hour;
        this.minute = minute;
        this.repeatSchedule = repeatSchedule;
        this.soundProfile = soundProfile;
        this.active = true;
        this.challengeRequired = false;
    }

    private void validate(String name, int hour, int minute) {
        if (name == null || name.isBlank()) {
            throw new InvalidAlarmException("Alarm name cannot be empty");
        }
        if (name.length() > 50) {
            throw new InvalidAlarmException("Alarm name cannot exceed 50 characters");
        }
        if (hour < 0 || hour > 23) {
            throw new InvalidAlarmException("Hour must be between 0 and 23");
        }
        if (minute < 0 || minute > 59) {
            throw new InvalidAlarmException("Minute must be between 0 and 59");
        }
    }

    public boolean shouldFireAt(DayOfWeek day, int hour, int minute) {
        return active && this.hour == hour && this.minute == minute && repeatSchedule.firesOn(day);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getHour() { return hour; }
    public int getMinute() { return minute; }
    public boolean isActive() { return active; }
    public boolean isChallengeRequired() { return challengeRequired; }
    public RepeatSchedule getRepeatSchedule() { return repeatSchedule; }
    public SoundProfile getSoundProfile() { return soundProfile; }

    public void setActive(boolean active) { this.active = active; }
    public void setName(String name) { this.name = name; }
    public void setSoundProfile(SoundProfile soundProfile) { this.soundProfile = soundProfile; }
    public void setChallengeRequired(boolean challengeRequired) { this.challengeRequired = challengeRequired; }

    @Override
    public String toString() {
        return String.format("[%s] %s %02d:%02d %s %s%s",
            id.substring(0, 8), name, hour, minute, repeatSchedule,
            soundProfile, challengeRequired ? " [CHALLENGE]" : "");
    }
}

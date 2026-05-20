package com.smartalarm.scheduler;

import com.smartalarm.alarm.Alarm;
import com.smartalarm.alarm.AlarmManager;
import com.smartalarm.alarm.ConflictDetector;
import com.smartalarm.challenge.ChallengeGenerator;
import com.smartalarm.exception.ChallengeNotSolvedException;
import com.smartalarm.schedule.RepeatSchedule;
import com.smartalarm.sleep.SleepTracker;
import com.smartalarm.snooze.SnoozeManager;
import com.smartalarm.sound.SoundProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class SchedulerTest {

    private Scheduler scheduler;
    private AlarmManager alarmManager;
    private SleepTracker sleepTracker;

    @BeforeEach
    void setUp() {
        alarmManager = new AlarmManager(new ConflictDetector(10));
        sleepTracker = new SleepTracker();
        scheduler = new Scheduler(
            alarmManager,
            new SnoozeManager(5, 5),
            sleepTracker,
            new ChallengeGenerator()
        );
    }

    @Test
    void alarmFiresAtCorrectTime() {
        Alarm alarm = new Alarm("Wake", 7, 30, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        alarmManager.addAlarm(alarm);
        scheduler.tick(LocalDateTime.of(2026, 5, 20, 7, 30));
        assertTrue(scheduler.isFiring(alarm.getId()));
    }

    @Test
    void alarmDoesNotFireAtWrongTime() {
        Alarm alarm = new Alarm("Wake", 7, 30, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        alarmManager.addAlarm(alarm);
        scheduler.tick(LocalDateTime.of(2026, 5, 20, 7, 31));
        assertFalse(scheduler.isFiring(alarm.getId()));
    }

    @Test
    void stopFiringAlarmRecordsSession() {
        Alarm alarm = new Alarm("Wake", 7, 30, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        alarmManager.addAlarm(alarm);
        LocalDateTime fireTime = LocalDateTime.of(2026, 5, 20, 7, 30);
        scheduler.tick(fireTime);
        scheduler.stopAlarm(alarm.getId(), fireTime.plusMinutes(2));
        assertEquals(1, sleepTracker.getSessionCount());
    }

    @Test
    void snoozeDelaysAlarm() {
        Alarm alarm = new Alarm("Wake", 7, 30, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        alarmManager.addAlarm(alarm);
        LocalDateTime fireTime = LocalDateTime.of(2026, 5, 20, 7, 30);
        scheduler.tick(fireTime);
        LocalDateTime snoozeUntil = scheduler.snoozeAlarm(alarm.getId(), fireTime);
        assertEquals(LocalDateTime.of(2026, 5, 20, 7, 35), snoozeUntil);
        assertFalse(scheduler.isFiring(alarm.getId()));
    }

    @Test
    void challengeAlarmRequiresSolveBeforeStop() {
        Alarm alarm = new Alarm("Challenge", 7, 30, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        alarm.setChallengeRequired(true);
        alarmManager.addAlarm(alarm);
        LocalDateTime fireTime = LocalDateTime.of(2026, 5, 20, 7, 30);
        scheduler.tick(fireTime);
        assertThrows(ChallengeNotSolvedException.class,
            () -> scheduler.stopAlarm(alarm.getId(), fireTime));
    }
}

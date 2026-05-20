package com.smartalarm.alarm;

import com.smartalarm.exception.AlarmNotFoundException;
import com.smartalarm.exception.ConflictException;
import com.smartalarm.schedule.RepeatSchedule;
import com.smartalarm.sound.SoundProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AlarmManagerTest {

    private AlarmManager manager;

    @BeforeEach
    void setUp() {
        manager = new AlarmManager(new ConflictDetector(10));
    }

    @Test
    void addAndRetrieveAlarm() {
        Alarm alarm = new Alarm("Test", 7, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        manager.addAlarm(alarm);
        assertEquals(1, manager.getAllAlarms().size());
    }

    @Test
    void addConflictingAlarmThrows() {
        Alarm a1 = new Alarm("First", 7, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        Alarm a2 = new Alarm("Second", 7, 5, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        manager.addAlarm(a1);
        ConflictException ex = assertThrows(ConflictException.class, () -> manager.addAlarm(a2));
        assertFalse(ex.getConflictingAlarmIds().isEmpty());
    }

    @Test
    void removeAlarm() {
        Alarm alarm = new Alarm("Test", 7, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        manager.addAlarm(alarm);
        manager.removeAlarm(alarm.getId());
        assertTrue(manager.getAllAlarms().isEmpty());
    }

    @Test
    void removeNonExistentAlarmThrows() {
        assertThrows(AlarmNotFoundException.class, () -> manager.removeAlarm("non-existent-id"));
    }

    @Test
    void toggleAlarmActive() {
        Alarm alarm = new Alarm("Test", 7, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        manager.addAlarm(alarm);
        manager.setAlarmActive(alarm.getId(), false);
        assertFalse(manager.getAllAlarms().get(0).isActive());
    }

    @Test
    void getAlarmsFireingAt() {
        Alarm alarm = new Alarm("Morning", 7, 30, RepeatSchedule.weekdays(), SoundProfile.defaultProfile());
        manager.addAlarm(alarm);
        LocalDateTime monday730 = LocalDateTime.of(2026, 5, 18, 7, 30);
        List<Alarm> firing = manager.getAlarmsFiringAt(monday730);
        assertEquals(1, firing.size());
    }

    @Test
    void getNextActiveAlarms() {
        Alarm a1 = new Alarm("Early", 6, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        Alarm a2 = new Alarm("Late", 8, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        manager.addAlarm(a1);
        manager.addAlarm(a2);
        List<Alarm> next = manager.getNextActiveAlarms(3);
        assertEquals(2, next.size());
    }
}

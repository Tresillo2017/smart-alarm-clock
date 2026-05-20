package com.smartalarm.alarm;

import com.smartalarm.exception.InvalidAlarmException;
import com.smartalarm.schedule.RepeatSchedule;
import com.smartalarm.sound.SoundProfile;
import com.smartalarm.sound.SoundType;
import org.junit.jupiter.api.Test;
import java.time.DayOfWeek;
import static org.junit.jupiter.api.Assertions.*;

class AlarmTest {

    @Test
    void validAlarmCreated() {
        Alarm alarm = new Alarm("Trabajo", 7, 30, RepeatSchedule.weekdays(), SoundProfile.defaultProfile());
        assertEquals("Trabajo", alarm.getName());
        assertEquals(7, alarm.getHour());
        assertEquals(30, alarm.getMinute());
        assertTrue(alarm.isActive());
        assertFalse(alarm.isChallengeRequired());
        assertNotNull(alarm.getId());
    }

    @Test
    void invalidHourThrows() {
        assertThrows(InvalidAlarmException.class, () ->
            new Alarm("Test", 24, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile()));
    }

    @Test
    void invalidMinuteThrows() {
        assertThrows(InvalidAlarmException.class, () ->
            new Alarm("Test", 7, 60, RepeatSchedule.daily(), SoundProfile.defaultProfile()));
    }

    @Test
    void emptyNameThrows() {
        assertThrows(InvalidAlarmException.class, () ->
            new Alarm("", 7, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile()));
    }

    @Test
    void nameTooLongThrows() {
        String longName = "A".repeat(51);
        assertThrows(InvalidAlarmException.class, () ->
            new Alarm(longName, 7, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile()));
    }

    @Test
    void canDeactivateAndReactivate() {
        Alarm alarm = new Alarm("Test", 7, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        alarm.setActive(false);
        assertFalse(alarm.isActive());
        alarm.setActive(true);
        assertTrue(alarm.isActive());
    }

    @Test
    void firesAtMatchingDayAndTime() {
        Alarm alarm = new Alarm("Test", 7, 30, RepeatSchedule.weekdays(), SoundProfile.defaultProfile());
        assertTrue(alarm.shouldFireAt(DayOfWeek.MONDAY, 7, 30));
        assertFalse(alarm.shouldFireAt(DayOfWeek.MONDAY, 7, 31));
        assertFalse(alarm.shouldFireAt(DayOfWeek.SATURDAY, 7, 30));
    }

    @Test
    void inactiveAlarmNeverFires() {
        Alarm alarm = new Alarm("Test", 7, 30, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        alarm.setActive(false);
        assertFalse(alarm.shouldFireAt(DayOfWeek.MONDAY, 7, 30));
    }
}

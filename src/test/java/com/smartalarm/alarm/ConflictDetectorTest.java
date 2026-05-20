package com.smartalarm.alarm;

import com.smartalarm.schedule.RepeatSchedule;
import com.smartalarm.sound.SoundProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ConflictDetectorTest {

    private ConflictDetector detector;

    @BeforeEach
    void setUp() {
        detector = new ConflictDetector(10);
    }

    @Test
    void noConflictWhenListEmpty() {
        Alarm alarm = new Alarm("A", 7, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        List<Alarm> conflicts = detector.findConflicts(alarm, List.of());
        assertTrue(conflicts.isEmpty());
    }

    @Test
    void conflictDetectedWithinThreshold() {
        Alarm existing = new Alarm("Existing", 7, 5, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        Alarm newAlarm = new Alarm("New", 7, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        List<Alarm> conflicts = detector.findConflicts(newAlarm, List.of(existing));
        assertEquals(1, conflicts.size());
        assertEquals("Existing", conflicts.get(0).getName());
    }

    @Test
    void noConflictBeyondThreshold() {
        Alarm existing = new Alarm("Existing", 7, 15, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        Alarm newAlarm = new Alarm("New", 7, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        List<Alarm> conflicts = detector.findConflicts(newAlarm, List.of(existing));
        assertTrue(conflicts.isEmpty());
    }

    @Test
    void noConflictWhenDaysDontOverlap() {
        Alarm existing = new Alarm("Existing", 7, 5, RepeatSchedule.weekdays(), SoundProfile.defaultProfile());
        Alarm newAlarm = new Alarm("New", 7, 0, RepeatSchedule.weekends(), SoundProfile.defaultProfile());
        List<Alarm> conflicts = detector.findConflicts(newAlarm, List.of(existing));
        assertTrue(conflicts.isEmpty());
    }

    @Test
    void noConflictWithInactiveAlarm() {
        Alarm existing = new Alarm("Existing", 7, 5, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        existing.setActive(false);
        Alarm newAlarm = new Alarm("New", 7, 0, RepeatSchedule.daily(), SoundProfile.defaultProfile());
        List<Alarm> conflicts = detector.findConflicts(newAlarm, List.of(existing));
        assertTrue(conflicts.isEmpty());
    }
}

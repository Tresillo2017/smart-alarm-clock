package com.smartalarm.schedule;

import org.junit.jupiter.api.Test;
import java.time.DayOfWeek;
import static org.junit.jupiter.api.Assertions.*;

class RepeatScheduleTest {

    @Test
    void dailyScheduleFiresEveryDay() {
        RepeatSchedule schedule = RepeatSchedule.daily();
        for (DayOfWeek day : DayOfWeek.values()) {
            assertTrue(schedule.firesOn(day));
        }
    }

    @Test
    void weekdaysScheduleDoesNotFireOnWeekend() {
        RepeatSchedule schedule = RepeatSchedule.weekdays();
        assertFalse(schedule.firesOn(DayOfWeek.SATURDAY));
        assertFalse(schedule.firesOn(DayOfWeek.SUNDAY));
        assertTrue(schedule.firesOn(DayOfWeek.MONDAY));
        assertTrue(schedule.firesOn(DayOfWeek.FRIDAY));
    }

    @Test
    void weekendsScheduleOnlyFiresOnWeekend() {
        RepeatSchedule schedule = RepeatSchedule.weekends();
        assertTrue(schedule.firesOn(DayOfWeek.SATURDAY));
        assertTrue(schedule.firesOn(DayOfWeek.SUNDAY));
        assertFalse(schedule.firesOn(DayOfWeek.MONDAY));
    }

    @Test
    void customScheduleFiresOnlyOnSelectedDays() {
        RepeatSchedule schedule = RepeatSchedule.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);
        assertTrue(schedule.firesOn(DayOfWeek.MONDAY));
        assertTrue(schedule.firesOn(DayOfWeek.WEDNESDAY));
        assertFalse(schedule.firesOn(DayOfWeek.TUESDAY));
    }

    @Test
    void emptyScheduleThrows() {
        assertThrows(IllegalArgumentException.class, RepeatSchedule::of);
    }

    @Test
    void sharesAnyDayWithOverlappingSchedule() {
        RepeatSchedule a = RepeatSchedule.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY);
        RepeatSchedule b = RepeatSchedule.of(DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY);
        assertTrue(a.sharesAnyDayWith(b));
    }

    @Test
    void sharesAnyDayWithNonOverlappingSchedule() {
        RepeatSchedule a = RepeatSchedule.weekdays();
        RepeatSchedule b = RepeatSchedule.weekends();
        assertFalse(a.sharesAnyDayWith(b));
    }
}

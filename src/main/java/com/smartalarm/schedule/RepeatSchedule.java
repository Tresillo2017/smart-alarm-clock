package com.smartalarm.schedule;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class RepeatSchedule {

    private final EnumSet<DayOfWeek> days;

    private RepeatSchedule(EnumSet<DayOfWeek> days) {
        this.days = days;
    }

    public static RepeatSchedule of(DayOfWeek... days) {
        if (days == null || days.length == 0) {
            throw new IllegalArgumentException("RepeatSchedule requires at least one day");
        }
        return new RepeatSchedule(EnumSet.copyOf(Arrays.asList(days)));
    }

    public static RepeatSchedule daily() {
        return new RepeatSchedule(EnumSet.allOf(DayOfWeek.class));
    }

    public static RepeatSchedule weekdays() {
        return new RepeatSchedule(EnumSet.of(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
        ));
    }

    public static RepeatSchedule weekends() {
        return new RepeatSchedule(EnumSet.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY));
    }

    public boolean firesOn(DayOfWeek day) {
        return days.contains(day);
    }

    public boolean sharesAnyDayWith(RepeatSchedule other) {
        EnumSet<DayOfWeek> intersection = EnumSet.copyOf(this.days);
        intersection.retainAll(other.days);
        return !intersection.isEmpty();
    }

    public Set<DayOfWeek> getDays() {
        return Collections.unmodifiableSet(days);
    }

    @Override
    public String toString() {
        return "RepeatSchedule" + days;
    }
}

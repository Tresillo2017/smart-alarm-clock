package com.smartalarm.alarm;

import com.smartalarm.exception.AlarmNotFoundException;
import com.smartalarm.exception.ConflictException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class AlarmManager {

    private final List<Alarm> alarms = new ArrayList<>();
    private final ConflictDetector conflictDetector;

    public AlarmManager(ConflictDetector conflictDetector) {
        this.conflictDetector = conflictDetector;
    }

    public void addAlarm(Alarm alarm) {
        List<Alarm> conflicts = conflictDetector.findConflicts(alarm, alarms);
        if (!conflicts.isEmpty()) {
            List<String> ids = conflicts.stream().map(Alarm::getId).collect(Collectors.toList());
            throw new ConflictException(ids);
        }
        alarms.add(alarm);
    }

    public void removeAlarm(String id) {
        boolean removed = alarms.removeIf(a -> a.getId().equals(id));
        if (!removed) throw new AlarmNotFoundException(id);
    }

    public void setAlarmActive(String id, boolean active) {
        findById(id).setActive(active);
    }

    public List<Alarm> getAlarmsFiringAt(LocalDateTime dateTime) {
        return alarms.stream()
            .filter(a -> a.shouldFireAt(dateTime.getDayOfWeek(), dateTime.getHour(), dateTime.getMinute()))
            .collect(Collectors.toList());
    }

    public List<Alarm> getNextActiveAlarms(int limit) {
        return alarms.stream()
            .filter(Alarm::isActive)
            .sorted(Comparator.comparingInt((Alarm a) -> a.getHour() * 60 + a.getMinute()))
            .limit(limit)
            .collect(Collectors.toList());
    }

    public List<Alarm> getAllAlarms() {
        return Collections.unmodifiableList(alarms);
    }

    private Alarm findById(String id) {
        return alarms.stream()
            .filter(a -> a.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new AlarmNotFoundException(id));
    }
}

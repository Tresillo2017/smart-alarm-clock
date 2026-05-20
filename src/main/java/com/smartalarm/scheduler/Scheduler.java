package com.smartalarm.scheduler;

import com.smartalarm.alarm.Alarm;
import com.smartalarm.alarm.AlarmManager;
import com.smartalarm.challenge.ChallengeGenerator;
import com.smartalarm.challenge.Difficulty;
import com.smartalarm.challenge.MathChallenge;
import com.smartalarm.exception.ChallengeNotSolvedException;
import com.smartalarm.sleep.SleepSession;
import com.smartalarm.sleep.SleepTracker;
import com.smartalarm.snooze.SnoozeManager;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class Scheduler {

    private final AlarmManager alarmManager;
    private final SnoozeManager snoozeManager;
    private final SleepTracker sleepTracker;
    private final ChallengeGenerator challengeGenerator;

    private final Map<String, LocalDateTime> firingAlarms = new HashMap<>();
    private final Map<String, MathChallenge> activeChallenges = new HashMap<>();
    private final Map<String, LocalDateTime> snoozeUntil = new HashMap<>();

    public Scheduler(AlarmManager alarmManager, SnoozeManager snoozeManager,
                     SleepTracker sleepTracker, ChallengeGenerator challengeGenerator) {
        this.alarmManager = alarmManager;
        this.snoozeManager = snoozeManager;
        this.sleepTracker = sleepTracker;
        this.challengeGenerator = challengeGenerator;
    }

    public void tick(LocalDateTime now) {
        for (Alarm alarm : alarmManager.getAlarmsFiringAt(now)) {
            String id = alarm.getId();
            LocalDateTime snoozedUntil = snoozeUntil.get(id);
            if (snoozedUntil != null && !now.isAfter(snoozedUntil)) continue;
            snoozeUntil.remove(id);
            firingAlarms.put(id, now);
            if (alarm.isChallengeRequired()) {
                activeChallenges.put(id, challengeGenerator.generate(Difficulty.MEDIUM));
            }
            System.out.println("ALARM FIRING: " + alarm.getName() + " at " + now);
        }
    }

    public boolean isFiring(String alarmId) {
        return firingAlarms.containsKey(alarmId);
    }

    public LocalDateTime snoozeAlarm(String alarmId, LocalDateTime now) {
        if (activeChallenges.containsKey(alarmId)) {
            MathChallenge challenge = activeChallenges.get(alarmId);
            if (!challenge.isSolved()) throw new ChallengeNotSolvedException();
        }
        LocalDateTime until = snoozeManager.snooze(alarmId, now);
        snoozeUntil.put(alarmId, until);
        firingAlarms.remove(alarmId);
        return until;
    }

    public void stopAlarm(String alarmId, LocalDateTime wakeTime) {
        if (!firingAlarms.containsKey(alarmId)) return;
        MathChallenge challenge = activeChallenges.get(alarmId);
        if (challenge != null && !challenge.isSolved() && !challenge.isFailed()) {
            throw new ChallengeNotSolvedException();
        }
        LocalDateTime fireTime = firingAlarms.remove(alarmId);
        activeChallenges.remove(alarmId);
        int snoozes = snoozeManager.getSnoozeCount(alarmId);
        snoozeManager.reset(alarmId);
        snoozeUntil.remove(alarmId);
        LocalDateTime sleepTime = fireTime.minusHours(8);
        sleepTracker.recordSession(new SleepSession(sleepTime, wakeTime, snoozes));
    }

    public MathChallenge getActiveChallenge(String alarmId) {
        return activeChallenges.get(alarmId);
    }
}

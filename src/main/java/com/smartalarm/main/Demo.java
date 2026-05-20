package com.smartalarm.main;

import com.smartalarm.alarm.Alarm;
import com.smartalarm.alarm.AlarmManager;
import com.smartalarm.alarm.ConflictDetector;
import com.smartalarm.challenge.ChallengeGenerator;
import com.smartalarm.challenge.MathChallenge;
import com.smartalarm.exception.ConflictException;
import com.smartalarm.schedule.RepeatSchedule;
import com.smartalarm.scheduler.Scheduler;
import com.smartalarm.sleep.SleepStatistics;
import com.smartalarm.sleep.SleepTracker;
import com.smartalarm.snooze.SnoozeManager;
import com.smartalarm.sound.SoundProfile;
import com.smartalarm.sound.SoundType;
import java.time.DayOfWeek;
import java.time.LocalDateTime;

public class Demo {

    public static void main(String[] args) {
        AlarmManager manager = new AlarmManager(new ConflictDetector(10));
        SleepTracker sleepTracker = new SleepTracker();
        Scheduler scheduler = new Scheduler(
            manager,
            new SnoozeManager(5, 5),
            sleepTracker,
            new ChallengeGenerator()
        );

        System.out.println("=== SMART ALARM DEMO ===\n");

        // 1. Crear alarmas
        Alarm workAlarm = new Alarm("Trabajo", 7, 30,
            RepeatSchedule.weekdays(), new SoundProfile(SoundType.BEEP, 80));
        Alarm gymAlarm = new Alarm("Gimnasio", 6, 0,
            RepeatSchedule.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
            new SoundProfile(SoundType.MUSIC, 70));
        Alarm weekendAlarm = new Alarm("Fin de semana", 9, 0,
            RepeatSchedule.weekends(), new SoundProfile(SoundType.NATURE, 60));
        Alarm challengeAlarm = new Alarm("Reto matematico", 8, 0,
            RepeatSchedule.daily(), SoundProfile.defaultProfile());
        challengeAlarm.setChallengeRequired(true);

        manager.addAlarm(workAlarm);
        manager.addAlarm(gymAlarm);
        manager.addAlarm(weekendAlarm);
        manager.addAlarm(challengeAlarm);

        System.out.println("--- Alarmas registradas ---");
        manager.getAllAlarms().forEach(System.out::println);

        // 2. Detectar conflicto
        System.out.println("\n--- Deteccion de conflictos ---");
        try {
            Alarm conflicting = new Alarm("Conflicto", 7, 35,
                RepeatSchedule.weekdays(), SoundProfile.defaultProfile());
            manager.addAlarm(conflicting);
        } catch (ConflictException e) {
            System.out.println("CONFLICTO detectado: " + e.getMessage());
        }

        // 3. Proximas alarmas activas
        System.out.println("\n--- Proximas alarmas activas ---");
        manager.getNextActiveAlarms(3).forEach(a ->
            System.out.printf("  %s a las %02d:%02d%n", a.getName(), a.getHour(), a.getMinute()));

        // 4. Simular disparo de alarma de trabajo (lunes 7:30)
        System.out.println("\n--- Simulacion: alarma de trabajo (lunes 7:30) ---");
        LocalDateTime monday730 = LocalDateTime.of(2026, 5, 25, 7, 30);
        scheduler.tick(monday730);

        // 5. Snooze
        System.out.println("Posponer 5 minutos...");
        LocalDateTime snoozedUntil = scheduler.snoozeAlarm(workAlarm.getId(), monday730);
        System.out.println("Proxima activacion: " + snoozedUntil);

        // 6. La alarma vuelve a sonar tras el snooze
        scheduler.tick(snoozedUntil);
        scheduler.stopAlarm(workAlarm.getId(), snoozedUntil.plusMinutes(1));
        System.out.println("Alarma detenida.");

        // 7. Simular alarma con reto matematico (8:00)
        System.out.println("\n--- Simulacion: alarma con reto matematico (8:00) ---");
        LocalDateTime time800 = LocalDateTime.of(2026, 5, 25, 8, 0);
        scheduler.tick(time800);
        MathChallenge challenge = scheduler.getActiveChallenge(challengeAlarm.getId());
        System.out.println("Reto: " + challenge.getDescription());
        System.out.println("Intentando respuesta incorrecta (99): " + challenge.verify(99));
        System.out.println("Intentando respuesta incorrecta (88): " + challenge.verify(88));
        System.out.println("Intentando respuesta incorrecta (77): " + challenge.verify(77));
        System.out.println("Reto fallido: " + challenge.isFailed());
        scheduler.stopAlarm(challengeAlarm.getId(), time800.plusMinutes(3));
        System.out.println("Alarma con reto detenida.");

        // 8. Reto fijo para demostrar solucion correcta
        System.out.println("\n--- Demo reto fijo: 5 + 3 = ? ---");
        MathChallenge fixedChallenge = new MathChallenge(5, 3, '+');
        System.out.println("Reto: " + fixedChallenge.getDescription());
        System.out.println("Respuesta incorrecta (0): " + fixedChallenge.verify(0));
        System.out.println("Respuesta correcta (8): " + fixedChallenge.verify(8));
        System.out.println("Resuelto: " + fixedChallenge.isSolved());

        // 9. Estadisticas de sueno
        System.out.println("\n--- Estadisticas de sueno ---");
        SleepStatistics stats = sleepTracker.getStatistics();
        System.out.println(stats);

        System.out.println("\n=== FIN DEL DEMO ===");
    }
}

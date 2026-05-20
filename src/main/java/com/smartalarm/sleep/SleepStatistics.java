package com.smartalarm.sleep;

public class SleepStatistics {

    private final double avgHours;
    private final int totalSnoozes;
    private final double punctualityRate;

    public SleepStatistics(double avgHours, int totalSnoozes, double punctualityRate) {
        this.avgHours = avgHours;
        this.totalSnoozes = totalSnoozes;
        this.punctualityRate = punctualityRate;
    }

    public double getAvgHours() { return avgHours; }
    public int getTotalSnoozes() { return totalSnoozes; }
    public double getPunctualityRate() { return punctualityRate; }

    @Override
    public String toString() {
        return String.format("SleepStatistics{avgHours=%.1f, totalSnoozes=%d, punctuality=%.0f%%}",
            avgHours, totalSnoozes, punctualityRate);
    }
}

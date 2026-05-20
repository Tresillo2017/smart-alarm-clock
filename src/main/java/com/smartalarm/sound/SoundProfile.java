package com.smartalarm.sound;

public class SoundProfile {

    private final SoundType soundType;
    private final int volume;

    public SoundProfile(SoundType soundType, int volume) {
        if (volume < 0 || volume > 100) {
            throw new IllegalArgumentException("Volume must be between 0 and 100");
        }
        this.soundType = soundType;
        this.volume = volume;
    }

    public static SoundProfile defaultProfile() {
        return new SoundProfile(SoundType.BEEP, 50);
    }

    public SoundType getSoundType() { return soundType; }
    public int getVolume() { return volume; }

    @Override
    public String toString() {
        return soundType + "@" + volume + "%";
    }
}

package com.smartalarm.sound;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SoundProfileTest {

    @Test
    void validProfileCreated() {
        SoundProfile profile = new SoundProfile(SoundType.NATURE, 75);
        assertEquals(SoundType.NATURE, profile.getSoundType());
        assertEquals(75, profile.getVolume());
    }

    @Test
    void volumeBelowZeroThrows() {
        assertThrows(IllegalArgumentException.class, () -> new SoundProfile(SoundType.BEEP, -1));
    }

    @Test
    void volumeAbove100Throws() {
        assertThrows(IllegalArgumentException.class, () -> new SoundProfile(SoundType.BEEP, 101));
    }

    @Test
    void defaultProfileHasBeepAt50() {
        SoundProfile profile = SoundProfile.defaultProfile();
        assertEquals(SoundType.BEEP, profile.getSoundType());
        assertEquals(50, profile.getVolume());
    }
}

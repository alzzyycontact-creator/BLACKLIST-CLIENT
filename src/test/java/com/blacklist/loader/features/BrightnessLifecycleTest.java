package com.blacklist.loader.features;

import com.blacklist.loader.BrightnessEffect;
import com.blacklist.loader.features.brightness.BrightnessEffectRuntime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BrightnessLifecycleTest {
    private static final class Host implements BrightnessEffect.Host {
        boolean world = true, vision;
        public boolean inWorld() { return world; }
        public void nightVision(boolean value) { vision = value; }
    }

    @Test void switchingModesReleasesNightVision() {
        Host h = new Host();
        BrightnessEffect effect = BrightnessEffectRuntime.c();
        effect.update(h, "NightVision");
        assertTrue(h.vision);
        effect.update(h, "Gamma");
        assertFalse(h.vision);
        effect.close();
    }

    @Test void disconnectAndReconnectAllowNightVisionAgain() {
        Host h = new Host();
        BrightnessEffect effect = BrightnessEffectRuntime.c();
        effect.update(h, "NightVision");
        assertTrue(h.vision);
        h.world = false;
        effect.close();
        // The old entity is gone; a new world has a fresh player effect state.
        h.vision = false;
        h.world = true;
        effect = BrightnessEffectRuntime.c();
        effect.update(h, "NightVision");
        assertTrue(h.vision);
        effect.close();
        assertFalse(h.vision);
    }
}

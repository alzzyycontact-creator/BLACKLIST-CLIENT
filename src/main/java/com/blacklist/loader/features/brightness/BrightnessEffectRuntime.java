package com.blacklist.loader.features.brightness;

import com.blacklist.loader.BrightnessEffect;

/** Owns the night-vision effect for one host, releasing the previous host on replacement. */
public final class BrightnessEffectRuntime implements BrightnessEffect {
    private BrightnessEffect.Host activeHost;
    private String activeMode;

    public static BrightnessEffect c() {
        return new BrightnessEffectRuntime();
    }

    @Override
    public void update(BrightnessEffect.Host host, String mode) {
        if (!host.inWorld()) return;
        if (activeHost != host) {
            close();
            activeHost = host;
        }
        if (!mode.equals(activeMode)) {
            releaseEffect();
            activeMode = mode;
        }
        if (mode.equals("NightVision")) activeHost.nightVision(true);
    }

    private void releaseEffect() {
        if (activeHost == null) return;
        if ("NightVision".equals(activeMode) && activeHost.inWorld()) activeHost.nightVision(false);
        activeMode = null;
    }

    @Override
    public void close() {
        releaseEffect();
        activeHost = null;
    }
}

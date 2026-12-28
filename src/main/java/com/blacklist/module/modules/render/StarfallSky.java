package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.Setting;

/**
 * Falling-stars sky preset. Drives the Sky Shader module's Starfall mode
 * and restores the previous sky state when turned off.
 */
public final class StarfallSky extends Module {
    private String savedMode;
    private boolean savedEnabled;
    private boolean saved;

    public StarfallSky() {
        super("Starfall Sky", "Falling stars meteor sky (Sky Shader preset)", Category.VISUALS, -1);
    }

    @Override public void onEnable() {
        SkyShader sky = SkyShader.getInstance();
        if (sky == null) return;
        ModeSetting mode = StarfallSky.modeOf(sky);
        if (mode != null && !this.saved) {
            this.savedMode = mode.getValue();
            this.savedEnabled = sky.isEnabled();
            this.saved = true;
            mode.setValue("Starfall");
        }
        if (!sky.isEnabled()) sky.setEnabled(true);
    }

    @Override public void onDisable() {
        SkyShader sky = SkyShader.getInstance();
        if (sky == null || !this.saved) return;
        ModeSetting mode = StarfallSky.modeOf(sky);
        if (mode != null && this.savedMode != null) mode.setValue(this.savedMode);
        if (!this.savedEnabled && sky.isEnabled()) sky.setEnabled(false);
        this.saved = false;
    }

    private static ModeSetting modeOf(SkyShader sky) {
        for (Setting<?> setting : sky.getSettings()) {
            if (setting instanceof ModeSetting mode && setting.getName().equals("Mode")) return mode;
        }
        return null;
    }
}

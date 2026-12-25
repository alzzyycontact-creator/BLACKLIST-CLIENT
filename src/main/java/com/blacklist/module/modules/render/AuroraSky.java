package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.Setting;

/**
 * Aurora borealis sky preset. Drives the Sky Shader module's Aurora mode
 * and restores the previous sky state when turned off.
 */
public final class AuroraSky extends Module {
    private String savedMode;
    private boolean savedEnabled;
    private boolean saved;

    public AuroraSky() {
        super("Aurora Sky", "Animated aurora borealis sky (Sky Shader preset)", Category.VISUALS, -1);
    }

    @Override public void onEnable() {
        SkyShader sky = SkyShader.getInstance();
        if (sky == null) return;
        ModeSetting mode = AuroraSky.modeOf(sky);
        if (mode != null && !this.saved) {
            this.savedMode = mode.getValue();
            this.savedEnabled = sky.isEnabled();
            this.saved = true;
            mode.setValue("Aurora");
        }
        if (!sky.isEnabled()) sky.setEnabled(true);
    }

    @Override public void onDisable() {
        SkyShader sky = SkyShader.getInstance();
        if (sky == null || !this.saved) return;
        ModeSetting mode = AuroraSky.modeOf(sky);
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

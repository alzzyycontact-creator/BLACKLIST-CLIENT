package com.blacklist.module.modules.render;

import com.blacklist.config.HudScenes;
import com.blacklist.control.InputBinding;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudServices;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.KeybindSetting;
import java.util.Set;

/** Optional one-key switches for the three HUD Editor layout snapshots. */
public final class HudSceneKeys extends Module {
    private final KeybindSetting[] keys = {
        addSetting(new KeybindSetting("Scene 1 Key", "Load saved HUD layout scene 1", -1).withoutPrimaryButtons()),
        addSetting(new KeybindSetting("Scene 2 Key", "Load saved HUD layout scene 2", -1).withoutPrimaryButtons()),
        addSetting(new KeybindSetting("Scene 3 Key", "Load saved HUD layout scene 3", -1).withoutPrimaryButtons())
    };
    private final boolean[] held = new boolean[3];
    public HudSceneKeys() { super("HUD Scenes", "Switch HUD Editor layout scenes with configurable keys", Category.RENDER, -1); }
    @Override public Set<NetworkImpact> getNetworkImpacts() { return Set.of(NetworkImpact.RENDER_ONLY); }
    @Override public void onDisable() { java.util.Arrays.fill(held, false); }
    @Override public void onTick() {
        var mc = getMc();
        boolean usable = mc.currentScreen == null && mc.isWindowFocused() && mc.getWindow() != null;
        for (int i = 0; i < keys.length; i++) {
            boolean down = usable && InputBinding.down(mc.getWindow().getHandle(), keys[i].getValue());
            if (down && !held[i] && HudScenes.apply(i + 1)) {
                HudOverlay.clearRendered();
                if (!HudServices.saveProfile()) HudServices.saveFailure();
            }
            held[i] = down;
        }
    }
}

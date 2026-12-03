/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;

public interface LungeCycle
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void disable();

    public void tick();

    public void press();

    public boolean ownsHotbar();

    public void settingChanged(boolean var1);

    public String status();

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public Module module();

        public ModeSetting mode();

        public KeybindSetting key();

        public BooleanSetting swapBack();

        public BooleanSetting toSlot();

        public NumberSetting slot();

        public BooleanSetting hold();

        public BooleanSetting charge();

        public ModeSetting rule();

        public NumberSetting jabDelay();

        public NumberSetting jabDelayMax();

        public NumberSetting backDelay();

        public NumberSetting backDelayMax();

        public NumberSetting holdInterval();

        public NumberSetting holdIntervalMax();

        public BooleanSetting fastSlot();
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.control.SilentAim;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;

public interface ChargeHop
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void disable();

    public void tick();

    public void press();

    public void cancel(String var1);

    public boolean wantsView();

    public String status();

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public Module module();

        public KeybindSetting bind();

        public ModeSetting direction();

        public ModeSetting jump();

        public BooleanSetting swapBack();

        public NumberSetting turnSpeed();

        public NumberSetting returnSpeed();

        public BooleanSetting humanize();

        public SilentAim aim();
    }
}


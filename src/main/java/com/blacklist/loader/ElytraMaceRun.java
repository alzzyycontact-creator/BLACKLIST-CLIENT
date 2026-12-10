/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.loader;

import com.blacklist.control.SilentAim;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.ElytraMace;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.MinecraftClient;

public interface ElytraMaceRun
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void disable();

    public void tick();

    public boolean running();

    public ElytraMace.State state();

    public int cycles();

    public int smashes();

    public int plainHits();

    public PlayerInput steeringKeys(MinecraftClient var1);

    @Override
    public void close();

    public static interface Host {
        public Module module();

        public NumberSetting dropHeight();

        public NumberSetting minRockets();

        public SilentAim returnTurn();

        public void status(String var1);

        public void finalStatus(String var1);

        public String takeInterruption();

        public void interrupted(String var1);
    }
}


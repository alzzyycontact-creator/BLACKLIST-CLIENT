/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import com.blacklist.module.Module;
import com.blacklist.render.block.PlacementHighlight;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.network.ClientPlayerEntity;

public interface BridgePlanner
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void disable();

    public void settingChanged(boolean var1);

    public void tick();

    public void aim(float var1, float var2);

    public boolean wantsView();

    public float heading();

    public boolean ledgeSneaking();

    public void outerCameraReleased();

    public PlayerInput assistInput(ClientPlayerEntity var1, PlayerInput var2, boolean var3, String var4);

    public String status();

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public Module module();

        public boolean autoSwitch();

        public boolean keepHeight();

        public double lookAhead();

        public double range();

        public int delay();

        public PlacementHighlight highlight();

        public boolean ready();

        public boolean wantsFreeView();

        public boolean walking();

        public boolean outerView();

        public Object player();
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.chunk.WorldChunk
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import com.blacklist.render.EspStyle;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.world.ClientWorld;

public interface ChunkSurvey
extends AutoCloseable {
    public void enable(Host var1);

    public void disable(Host var1);

    public void reset(Host var1, String var2);

    public void alertsChanged();

    public void unload(Host var1, ClientWorld var2, WorldChunk var3);

    public void tick(Host var1);

    public void draw(Host var1);

    public int size();

    @Override
    public void close();

    public static interface Host {
        public String name();

        public boolean runtimeActive();

        public boolean inGame();

        public double radius();

        public int sectionsPerTick();

        public long rescanSeconds();

        public double markerY();

        public int markerLimit();

        public String markerStyle();

        public boolean labels();

        public boolean tracers();

        public boolean notifications();

        public boolean chatAlerts();

        public boolean alertSound();

        public EspStyle style();

        public void alert(String var1);

        public void dismissAlerts();
    }
}


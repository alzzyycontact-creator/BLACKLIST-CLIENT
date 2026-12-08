/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.chunk.WorldChunk
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import java.util.BitSet;
import java.util.List;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.world.ClientWorld;

public interface MotionSurvey
extends AutoCloseable {
    public void reset(Host var1, ClientWorld var2);

    public void capture(Host var1, ClientWorld var2, int var3, int var4, BitSet var5, BitSet var6, List<byte[]> var7);

    public void sensitivityChanged();

    public void unload(ClientWorld var1, WorldChunk var2);

    public void tick(Host var1);

    public void draw(Host var1);

    public int discoveries();

    public int tracked();

    @Override
    public void close();

    public static interface Host {
        public int sensitivity();

        public boolean hudNotification();

        public boolean soundNotification();

        public boolean chatNotifications();

        public boolean showCoords();

        public boolean showTracers();

        public double tracerAlpha();

        public int highlightColor();

        public int opacity();

        public void alert(String var1);

        public void dismissAlerts();
    }
}


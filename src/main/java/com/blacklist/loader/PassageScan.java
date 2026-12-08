/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.world.chunk.WorldChunk
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.world.ClientWorld;

public interface PassageScan
extends AutoCloseable {
    public void start(ClientWorld var1);

    public void stop();

    public void chunkLoaded(ClientWorld var1, WorldChunk var2);

    public void chunkUnloaded(Host var1, ClientWorld var2, WorldChunk var3, boolean var4);

    public void blockUpdate(ClientWorld var1, BlockPos var2);

    public void markersChanged(Host var1);

    public void tick(Host var1);

    public void draw(Host var1);

    public int passages();

    @Override
    default public void close() {
        this.stop();
    }

    public static interface Host {
        public int opacity();

        public int singleColor();

        public int wideColor();

        public long markerLimit();
    }
}


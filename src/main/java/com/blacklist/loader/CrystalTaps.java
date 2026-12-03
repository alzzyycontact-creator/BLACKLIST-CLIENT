/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.decoration.EndCrystalEntity
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.network.ClientPlayerEntity;

public interface CrystalTaps
extends AutoCloseable {
    public void placed(BlockPos var1, long var2, int var4, int var5);

    public boolean isEmpty();

    public Tap next(Host var1, ClientPlayerEntity var2);

    public void mined(boolean var1);

    public String rejection(Host var1, ClientPlayerEntity var2, EndCrystalEntity var3);

    public long finish(BlockPos var1, long var2);

    public void clear();

    @Override
    default public void close() {
        this.clear();
    }

    public record Tap(BlockPos base, EndCrystalEntity crystal) {
    }

    public static interface Host {
        public int hitWindow();

        public double range();

        public boolean antiSuicide();

        public void show(String var1);
    }
}


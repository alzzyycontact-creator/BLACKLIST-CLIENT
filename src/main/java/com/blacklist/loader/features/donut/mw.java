/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ArrowRig
 *  com.blacklist.loader.CasinoRig
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.ArrowRig;
import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.features.donut.lc;
import com.blacklist.loader.features.donut.lt;
import com.blacklist.loader.features.donut.m8;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;

public final class mw
implements ArrowRig {
    private final lc C = new lc();

    public CasinoRig engine() {
        return this.C;
    }

    public boolean hasXMap() {
        return m8.X().hasXMap();
    }

    public void storeHeldXMap() {
        m8.X().g();
    }

    public void clearXMap() {
        m8.X().clearXMap();
    }

    public void setXMapId(int n2) {
        lt.J().setXMapId(n2);
    }

    public void bindNoteBlock(BlockPos blockPos) {
        m8.X().c(MinecraftClient.getInstance(), blockPos);
    }

    public int noteBlockCount() {
        return lt.J().q();
    }

    public void setTarget(String string) {
        m8.X().setTarget(string);
    }

    public void close() {
        this.C.close();
    }
}


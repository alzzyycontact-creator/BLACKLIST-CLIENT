/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 */
package com.blacklist.loader;

import com.blacklist.loader.CasinoGameRig;
import net.minecraft.util.math.BlockPos;

public interface ArrowRig
extends CasinoGameRig {
    public boolean hasXMap();

    public void storeHeldXMap();

    public void clearXMap();

    public void setXMapId(int var1);

    public void bindNoteBlock(BlockPos var1);

    public int noteBlockCount();

    public void setTarget(String var1);
}


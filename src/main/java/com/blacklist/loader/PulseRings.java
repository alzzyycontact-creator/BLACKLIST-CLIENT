/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.loader;

import net.minecraft.client.gui.DrawContext;

public interface PulseRings
extends AutoCloseable {
    public void queue(long var1, int var3);

    public void clear();

    public boolean idle();

    public void draw(DrawContext var1, double var2, double var4, long var6, double var8, int var10, double var11, int var13, double var14);

    @Override
    default public void close() {
    }
}


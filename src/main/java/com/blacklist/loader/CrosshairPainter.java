/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.loader;

import com.blacklist.render.CrosshairDrawing;
import net.minecraft.client.gui.DrawContext;

public interface CrosshairPainter
extends AutoCloseable {
    public void prepare(DrawContext var1, boolean var2, int var3, boolean var4);

    public int radius(boolean var1, String var2, int var3, int var4, boolean var5, boolean var6);

    public void draw(DrawContext var1, int var2, int var3, boolean var4, String var5, int var6, int var7, CrosshairDrawing var8, int var9, boolean var10, double var11, boolean var13);

    public double spin(boolean var1, double var2);

    public double turnAngle(boolean var1, double var2);

    public void queueTurn(long var1, double var3);

    public void resetTurn();

    public void reset();

    @Override
    public void close();
}


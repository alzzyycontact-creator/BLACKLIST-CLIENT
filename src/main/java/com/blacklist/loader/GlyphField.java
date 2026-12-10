/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.loader;

import com.blacklist.render.RenderBatch;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.math.MatrixStack;

public interface GlyphField
extends AutoCloseable {
    public void clear();

    public void tick(Entity var1, Object var2, int var3, boolean var4, double var5);

    public boolean glowing(Object var1, double var2, boolean var4, String var5);

    public void render(MatrixStack var1, RenderBatch var2, CameraRenderState var3, Object var4, double var5, boolean var7, boolean var8, String var9);

    @Override
    default public void close() {
        this.clear();
    }
}


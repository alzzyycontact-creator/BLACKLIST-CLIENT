/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import com.blacklist.render.RenderBatch;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;

public interface PearlField
extends AutoCloseable {
    public void clear();

    public void tick(Entity var1, ClientWorld var2, int var3, double var4, double var6, double var8);

    public boolean glowing(Object var1, double var2, double var4, double var6, boolean var8, int var9);

    public void render(MatrixStack var1, RenderBatch var2, CameraRenderState var3, Object var4, double var5, double var7, double var9, double var11, boolean var13, int var14);

    @Override
    default public void close() {
        this.clear();
    }
}


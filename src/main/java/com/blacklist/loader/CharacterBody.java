/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.LivingEntityRenderState
 *  net.minecraft.util.Arm
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import com.blacklist.render.RenderBatch;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.ClientPlayerEntity;

public interface CharacterBody
extends AutoCloseable {
    public static final String BANANA = "Banana";

    public boolean ready(boolean var1);

    public boolean loaded(boolean var1);

    public void load(boolean var1, double var2);

    public long pose(boolean var1, ClientPlayerEntity var2, LivingEntityRenderState var3, float var4, Vec3d var5, float var6);

    public void render(MatrixStack var1, RenderBatch var2, boolean var3);

    public void attach(boolean var1, LivingEntityRenderState var2, Arm var3, MatrixStack var4);

    @Override
    default public void close() {
    }
}


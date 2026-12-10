/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.LivingEntityRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.loader;

import com.blacklist.module.modules.render.Ui3D;
import com.blacklist.render.GuiWarp;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gui.screen.Screen;

public interface ShoulderView
extends AutoCloseable {
    public Ui3D.Pose cameraPose(Vec3d var1, float var2, float var3, Entity var4, float var5, float var6, double var7, double var9, double var11, float var13, boolean var14);

    public Facing lookAt(Vec3d var1, Vec3d var2, float var3);

    public void face(Facing var1, LivingEntityRenderState var2);

    public float bodyYaw(Facing var1, float var2);

    public GuiWarp.Frame layout(Screen var1, double[] var2, double var3, boolean var5, double var6, double var8);

    @Override
    default public void close() {
    }

    public record Facing(float yaw, float pitch, float weight) {
    }
}


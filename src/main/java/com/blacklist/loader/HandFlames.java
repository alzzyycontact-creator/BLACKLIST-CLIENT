/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.util.Arm
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.loader;

import com.blacklist.module.modules.render.FlameHands;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Arm;
import net.minecraft.client.util.math.MatrixStack;

public interface HandFlames
extends AutoCloseable {
    public void clear();

    public void checkContext();

    public void capture(FlameHands var1, Arm var2, MatrixStack var3, OrderedRenderCommandQueue var4, boolean var5);

    @Override
    default public void close() {
        this.clear();
    }

    public record Parameters(float size, float density, float lifetime, float buoyancy, float turbulence, float inertia, int primary, int secondary, String colorMode) {
    }
}


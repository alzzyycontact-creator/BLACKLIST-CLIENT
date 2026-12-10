/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.loader;

import com.blacklist.render.RenderBatch;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

public interface PlayerTrails
extends AutoCloseable {
    public void tick(MinecraftClient var1, Options var2);

    public void prepareGhosts(Vec3d var1);

    public void tickGhosts();

    public boolean ghostsGlowing();

    public void renderGhosts(MatrixStack var1, RenderBatch var2, boolean var3);

    public void clearGhosts();

    @Override
    default public void close() {
        this.clearGhosts();
    }

    public record Options(String style, String alpha, String taper, double interval, double ghostLife, int ghostCount, double ghostOpacity, String ghostStyle, String ghostFade, boolean player, boolean entities, boolean projectiles, boolean fullBody, double width, double life, boolean bloom, boolean smooth, int from, int to, boolean sparks, double density) {
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.Vec2f
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.loader;

import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;

public interface DetachedCamera
extends AutoCloseable {
    public static final double GUIDED_MIN = 1.0;
    public static final double GUIDED_MAX = 40.0;

    public void start(Host var1);

    public void stop(Host var1);

    public void tick(Host var1);

    public boolean sessionChanged(MinecraftClient var1);

    public Vec3d step(float var1, PlayerInput var2, double var3, double var5, boolean var7);

    public PlayerInput bodyInput(PlayerInput var1, boolean var2);

    public PlayerInput previewBodyInput(PlayerInput var1, boolean var2);

    public Vec2f moveVector(PlayerInput var1);

    public boolean scroll(double var1, double var3, boolean var5);

    public double speed(double var1, boolean var3);

    public double guidedScroll(double var1, double var3);

    public void resetScroll();

    public void clearWalking();

    public void serverAbilities();

    @Override
    public void close();

    public static interface Host {
        public MinecraftClient client();

        public double speed();

        public double vertical();

        public boolean smooth();

        public boolean keysMoveBody();

        public boolean keepWalking();

        public boolean resetScroll();

        public int chunks();

        public double guidedSpeed();

        public String activation();
    }
}


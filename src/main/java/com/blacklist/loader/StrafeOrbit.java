/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.util.PlayerInput;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.network.ClientPlayerEntity;

public interface StrafeOrbit
extends AutoCloseable {
    public void reset();

    public void tick(Host var1);

    public boolean current(Host var1, ClientPlayerEntity var2);

    public boolean prepared(Host var1, ClientPlayerEntity var2);

    public PlayerInput assistInput(Host var1, ClientPlayerEntity var2, PlayerInput var3);

    public boolean usingOrbitInput();

    public Vec3d movement(Host var1, ClientPlayerEntity var2, Vec3d var3);

    public void clear();

    public boolean corrected();

    public double ring(Vec3d var1, Box var2, double var3, double var5);

    @Override
    default public void close() {
        this.reset();
    }

    public static interface Host {
        public boolean active();

        public boolean fast();

        public double distance();

        public double speed();

        public double radius();

        public boolean clockwise();

        public String direction();

        public boolean autoJump();

        public boolean avoidEdges();

        public LivingEntity availableTarget();

        public double reach();

        public void status(String var1);

        public void diagnostic(String var1);
    }
}


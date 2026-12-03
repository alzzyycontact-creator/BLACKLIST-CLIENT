/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.loader;

import net.minecraft.util.math.Vec3d;

public interface VehicleBoost
extends AutoCloseable {
    public Vec3d velocity(float var1, double var2, double var4, double var6, Vec3d var8);

    @Override
    default public void close() {
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.loader;

import net.minecraft.util.math.Vec3d;

public interface KnockbackScale
extends AutoCloseable {
    public Vec3d apply(Vec3d var1, boolean var2, double var3, double var5);

    public void localDamage();

    public Vec3d localMotion(Vec3d var1, Vec3d var2, boolean var3, double var4, double var6);

    @Override
    default public void close() {
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.loader;

import net.minecraft.util.math.Vec3d;

public interface CameraSmoothing
extends AutoCloseable {
    public Vec3d advance(Vec3d var1, double var2, boolean var4, double var5, double var7, double var9, double var11);

    public void clear();

    @Override
    default public void close() {
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.loader;

import net.minecraft.util.math.Vec3d;

public interface FreelookOrbit
extends AutoCloseable {
    public void place(Camera var1, Vec3d var2, float var3, float var4, float var5);

    @Override
    default public void close() {
    }

    public static interface Camera {
        public void orbitRotate(float var1, float var2);

        public void orbitPlace(double var1, double var3, double var5);

        public void orbitMove(float var1, float var2, float var3);
    }
}


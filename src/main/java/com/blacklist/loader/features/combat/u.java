/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import net.minecraft.util.math.Vec3d;

public final class u {
    public static final double t = 0.15;

    public static Vec3d J(Vec3d vec3d, double d2, Vec3d vec3d2, double d3, double d4, double d5) {
        double d6 = vec3d.distanceTo(vec3d2) / (d3 * 2.0);
        if (d6 > 1.0 || d4 <= 0.0) {
            return Vec3d.ZERO;
        }
        Vec3d vec3d3 = vec3d.add(0.0, d2, 0.0).subtract(vec3d2).normalize();
        return vec3d3.multiply((1.0 - d6) * d4 * (1.0 - Math.clamp(d5, 0.0, 1.0)));
    }

    private u() {
    }
}


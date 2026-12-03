/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.VehicleBoost
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.loader.VehicleBoost;
import net.minecraft.util.math.Vec3d;

public final class mf
implements VehicleBoost {
    public static final VehicleBoost C = new mf();
    private static final double X = 0.3;

    public Vec3d velocity(float f2, double d2, double d3, double d4, Vec3d vec3d) {
        double d5;
        if (d2 == 0.0 && d3 == 0.0) {
            return null;
        }
        double d6 = Math.toRadians(f2);
        double d7 = d4 * 0.3;
        double d8 = -Math.sin(d6) * d2 + Math.cos(d6) * d3;
        double d9 = Math.sqrt(d8 * d8 + (d5 = Math.cos(d6) * d2 + Math.sin(d6) * d3) * d5);
        if (d9 > 0.0) {
            d8 = d8 / d9 * d7;
            d5 = d5 / d9 * d7;
        }
        return new Vec3d(d8, vec3d.y, d5);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CameraSmoothing
 */
package com.blacklist.loader.features.visuals;

import com.blacklist.loader.CameraSmoothing;
import net.minecraft.util.math.Vec3d;

public final class w
implements CameraSmoothing {
    public static final double u = 1.0;
    private Vec3d m;
    private double T;

    public void clear() {
        this.m = null;
        this.T = 0.0;
    }

    public Vec3d advance(Vec3d vec3d, double d2, boolean bl, double d3, double d4, double d5, double d6) {
        double d7;
        if (!(Double.isFinite(vec3d.x) && Double.isFinite(vec3d.y) && Double.isFinite(vec3d.z))) {
            this.clear();
            return vec3d;
        }
        if (this.m == null) {
            this.m = vec3d;
            return vec3d;
        }
        double d8 = Math.clamp(d2, 0.0, 0.05);
        if (d8 <= 0.0) {
            return this.m;
        }
        if (!bl) {
            double d9 = Math.pow(d3, d8 * 60.0);
            double d10 = Math.pow(d4, d8 * 60.0);
            this.m = new Vec3d(vec3d.x + (this.m.x - vec3d.x) * d9, vec3d.y + (this.m.y - vec3d.y) * d10, vec3d.z + (this.m.z - vec3d.z) * d9);
            return this.m;
        }
        double d11 = vec3d.x - this.m.x;
        double d12 = vec3d.z - this.m.z;
        double d13 = Math.hypot(d11, d12);
        double d14 = d13 <= (d7 = Math.max(d5 * d8, d13 - 1.0)) || d13 < 1.0E-5 ? 1.0 : d7 / d13;
        double d15 = this.m.y;
        if (Math.abs(vec3d.y - d15) > 6.0) {
            double d16 = d6 * d8 * 4.0;
            d15 += Math.clamp(vec3d.y - d15, -d16, d16);
            this.T = 0.0;
        } else {
            double d17;
            double d18 = 2.0 / Math.max(0.06, 0.42 / Math.max(0.1, d6));
            double d19 = d18 * d8;
            double d20 = 1.0 / (1.0 + d19 + 0.48 * d19 * d19 + 0.235 * d19 * d19 * d19);
            double d21 = d15 - vec3d.y;
            double d22 = (this.T + d18 * d21) * d8;
            this.T = (this.T - d18 * d22) * d20;
            if (vec3d.y - d15 > 0.0 == (d17 = vec3d.y + (d21 + d22) * d20) > vec3d.y) {
                d17 = vec3d.y;
                this.T = 0.0;
            }
            d15 = d17;
        }
        this.m = new Vec3d(this.m.x + d11 * d14, d15, this.m.z + d12 * d14);
        return this.m;
    }
}


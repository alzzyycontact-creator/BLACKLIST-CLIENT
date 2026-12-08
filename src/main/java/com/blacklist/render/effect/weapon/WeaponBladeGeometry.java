/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 */
package com.blacklist.render.effect.weapon;

import java.util.List;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class WeaponBladeGeometry {
    private static Vec3d g(Matrix4fc matrix4fc, Vec3d vec3d2, int n) {
        Vector3f vector3f = matrix4fc.transformPosition(new Vector3f((float)((double)n * vec3d2.x), (float)vec3d2.y, (float)vec3d2.z));
        return new Vec3d((double)vector3f.x, (double)vector3f.y, (double)vector3f.z);
    }

    public static Blade knife(float[] fArray) {
        double d = Double.POSITIVE_INFINITY;
        double d2 = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < fArray.length; i += 8) {
            d = Math.min(d, (double)fArray[i + 1]);
            d2 = Math.max(d2, (double)fArray[i + 1]);
        }
        if (!Double.isFinite(d + d2) || d2 - d < 0.02) {
            return null;
        }
        Vec3d vec3d2 = WeaponBladeGeometry.s(fArray, d, d + (d2 - d) * 0.055);
        Vec3d vec3d3 = WeaponBladeGeometry.s(fArray, d2 - (d2 - d) * 0.025, d2);
        return new Blade(vec3d2, vec3d3);
    }

    private static Vec3d s(float[] fArray, double d, double d2) {
        double d3 = 0.0;
        double d4 = 0.0;
        double d5 = 0.0;
        int n = 0;
        for (int i = 0; i < fArray.length; i += 8) {
            if (!((double)fArray[i + 1] >= d) || !((double)fArray[i + 1] <= d2)) continue;
            d3 += (double)fArray[i];
            d4 += (double)fArray[i + 1];
            d5 += (double)fArray[i + 2];
            ++n;
        }
        return new Vec3d(d3 / (double)n, d4 / (double)n, d5 / (double)n);
    }

    public static Blade sword(List<Vec3d> list) {
        Vec3d vec3d2;
        if (list.size() < 4) {
            return null;
        }
        Vec3d vec3d3 = Vec3d.ZERO;
        for (Vec3d vec3d4 : list) {
            vec3d3 = vec3d3.add(vec3d4);
        }
        vec3d3 = vec3d3.multiply(1.0 / (double)list.size());
        double d = 0.0;
        double d2 = 0.0;
        double d3 = 0.0;
        double d4 = 0.0;
        double d5 = 0.0;
        double d6 = 0.0;
        for (Vec3d vec3d5 : list) {
            vec3d2 = vec3d5.subtract(vec3d3);
            d += vec3d2.x * vec3d2.x;
            d2 += vec3d2.x * vec3d2.y;
            d3 += vec3d2.x * vec3d2.z;
            d4 += vec3d2.y * vec3d2.y;
            d5 += vec3d2.y * vec3d2.z;
            d6 += vec3d2.z * vec3d2.z;
        }
        Vec3d vec3d6 = new Vec3d(0.6, 1.0, 0.05).normalize();
        for (int i = 0; i < 12; ++i) {
            vec3d2 = new Vec3d(d * vec3d6.x + d2 * vec3d6.y + d3 * vec3d6.z, d2 * vec3d6.x + d4 * vec3d6.y + d5 * vec3d6.z, d3 * vec3d6.x + d5 * vec3d6.y + d6 * vec3d6.z);
            if (vec3d2.lengthSquared() < 1.0E-12) {
                return null;
            }
            vec3d6 = vec3d2.normalize();
        }
        if (vec3d6.y < 0.0) {
            vec3d6 = vec3d6.multiply(-1.0);
        }
        double d7 = Double.POSITIVE_INFINITY;
        double d8 = Double.NEGATIVE_INFINITY;
        for (Vec3d vec3d7 : list) {
            double d9 = vec3d7.subtract(vec3d3).dotProduct(vec3d6);
            d7 = Math.min(d7, d9);
            d8 = Math.max(d8, d9);
        }
        if (d8 - d7 < 0.1) {
            return null;
        }
        Vec3d vec3d8 = Vec3d.ZERO;
        int n = 0;
        for (Vec3d vec3d9 : list) {
            if (!(vec3d9.subtract(vec3d3).dotProduct(vec3d6) >= d8 - (d8 - d7) * 0.025)) continue;
            vec3d8 = vec3d8.add(vec3d9);
            ++n;
        }
        vec3d8 = vec3d8.multiply(1.0 / (double)n);
        Vec3d vec3d = vec3d3.add(vec3d6.multiply(d7 + (d8 - d7) * 0.48));
        return new Blade(vec3d, vec3d8);
    }

    private WeaponBladeGeometry() {
    }

    public record Blade(Vec3d root, Vec3d tip) {
        public Blade transform(Matrix4fc matrix4fc, int n) {
            return new Blade(WeaponBladeGeometry.g(matrix4fc, this.root, n), WeaponBladeGeometry.g(matrix4fc, this.tip, n));
        }

        public double length() {
            return this.root.distanceTo(this.tip);
        }
    }
}


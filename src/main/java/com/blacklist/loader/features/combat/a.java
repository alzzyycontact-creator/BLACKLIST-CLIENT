/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.util.List;
import java.util.Optional;
import net.minecraft.item.BowItem;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class a {
    public static final double B = 4.0;
    public static final double E = 1.0;
    public static final double K = 0.1;

    public static double B(int n2) {
        return BowItem.getPullProgress(Math.max(0, n2)) * 3.0f;
    }

    public static double Z(double d2, double d3) {
        if (!Double.isFinite(d2) || !Double.isFinite(d3)) {
            return 4.0;
        }
        return 4.0 + 1.0 * Math.clamp(d3, 0.0, 1.0) * 1.5 * Math.min(Math.max(0.0, d2), 5.0);
    }

    public static double[] i(double d2) {
        return new double[]{a.Z(d2, 0.0), a.Z(d2, 0.5), a.Z(d2, 1.0)};
    }

    public static double i(float[] fArray) {
        return (fArray[0] + 4.0f * fArray[1] + fArray[2]) / 6.0f;
    }

    public static boolean S(Vec3d vec3d, Vec3d vec3d2, Box box, List<Box> list) {
        if (box.contains(vec3d)) {
            return false;
        }
        Optional<Vec3d> optional = box.raycast(vec3d, vec3d2);
        if (optional.isEmpty()) {
            return false;
        }
        double d2 = vec3d.squaredDistanceTo(optional.get());
        for (Box box2 : list) {
            if (box2.contains(vec3d)) {
                return false;
            }
            Optional<Vec3d> optional2 = box2.raycast(vec3d, vec3d2);
            if (!optional2.isPresent() || !(vec3d.squaredDistanceTo(optional2.get()) <= d2)) continue;
            return false;
        }
        return true;
    }

    private a() {
    }
}


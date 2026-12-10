/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.control;

import java.util.Optional;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class InteractionGeometry {
    public static Optional<Vec3d> hit(Vec3d vec3d, Vec3d vec3d2, Box box, double d) {
        if (!Double.isFinite(d) || d < 0.0) {
            return Optional.empty();
        }
        if (box.contains(vec3d)) {
            return Optional.of(vec3d);
        }
        return box.raycast(vec3d, vec3d.add(vec3d2.normalize().multiply(d)));
    }

    public static double distance(Vec3d vec3d, Box box) {
        return vec3d.distanceTo(new Vec3d(Math.clamp(vec3d.x, box.minX, box.maxX), Math.clamp(vec3d.y, box.minY, box.maxY), Math.clamp(vec3d.z, box.minZ, box.maxZ)));
    }

    public static boolean occludes(Vec3d vec3d, Vec3d vec3d2, Box box) {
        double d = vec3d.squaredDistanceTo(vec3d2);
        if (box.contains(vec3d)) {
            return d > 1.0E-7;
        }
        Optional optional = box.raycast(vec3d, vec3d2);
        return optional.isPresent() && vec3d.squaredDistanceTo((Vec3d)optional.get()) + 1.0E-7 < d;
    }

    private InteractionGeometry() {
    }
}


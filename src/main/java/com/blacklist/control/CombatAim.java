/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.control;

import com.blacklist.control.RotationController;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

public final class CombatAim {
    public static double trackingLeadScale(double d) {
        double d2 = Math.clamp(d - 0.5, 0.0, 1.0);
        return d2 * d2 * (3.0 - 2.0 * d2);
    }

    public static float[] trackingRotation(Box box, Vec3d vec3d, Vec3d vec3d2, float f, float f2) {
        if (box.contains(vec3d)) {
            return new float[]{f, f2};
        }
        float[] fArray = RotationController.toward(vec3d, vec3d2);
        if (Math.hypot(vec3d2.x - vec3d.x, vec3d2.z - vec3d.z) < 1.0E-6) {
            fArray[0] = f;
        }
        return fArray;
    }

    public static float[] follow(Box box, Vec3d vec3d, Vec3d vec3d2, Box box2, Vec3d vec3d3, float f, float f2, double d) {
        float[] fArray = CombatAim.trackingRotation(box, vec3d, vec3d2, f, f2);
        if (box.contains(vec3d)) {
            return fArray;
        }
        float f3 = f;
        float f4 = f2;
        if (box2 != null && vec3d3 != null && !box2.contains(vec3d3) && vec3d.squaredDistanceTo(vec3d3) <= 1.0 && box.getCenter().squaredDistanceTo(box2.getCenter()) <= 1.0) {
            Vec3d vec3d4 = CombatAim.restore(box2, CombatAim.relative(box, vec3d2));
            float[] fArray2 = RotationController.toward(vec3d3, vec3d4);
            float f5 = MathHelper.wrapDegrees((float)(fArray[0] - fArray2[0]));
            float f6 = fArray[1] - fArray2[1];
            if (Math.abs(f5) <= 60.0f && Math.abs(f6) <= 60.0f) {
                f3 += f5;
                f4 += f6;
            }
        }
        return RotationController.step(f3, f4, fArray[0], fArray[1], d);
    }

    public static Vec3d clamp(Box box, Vec3d vec3d) {
        double d = Math.min(0.001, Math.min(box.getLengthX(), Math.min(box.getLengthY(), box.getLengthZ())) / 4.0);
        return new Vec3d(Math.clamp(vec3d.x, box.minX + d, box.maxX - d), Math.clamp(vec3d.y, box.minY + d, box.maxY - d), Math.clamp(vec3d.z, box.minZ + d, box.maxZ - d));
    }

    public static Vec3d relative(Box box, Vec3d vec3d) {
        return new Vec3d((vec3d.x - box.minX) / Math.max(0.001, box.getLengthX()), (vec3d.y - box.minY) / Math.max(0.001, box.getLengthY()), (vec3d.z - box.minZ) / Math.max(0.001, box.getLengthZ()));
    }

    public static Vec3d restore(Box box, Vec3d vec3d) {
        return CombatAim.clamp(box, new Vec3d(box.minX + vec3d.x * box.getLengthX(), box.minY + vec3d.y * box.getLengthY(), box.minZ + vec3d.z * box.getLengthZ()));
    }

    public static Optional<Vec3d> find(Box box, Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Predicate<Vec3d> predicate) {
        Vec3d vec3d4 = CombatAim.clamp(box, vec3d2);
        if (predicate.test(vec3d4)) {
            return Optional.of(vec3d4);
        }
        if (vec3d3 != null && predicate.test(vec3d4 = CombatAim.restore(box, vec3d3))) {
            return Optional.of(vec3d4);
        }
        vec3d4 = CombatAim.clamp(box, vec3d);
        if (predicate.test(vec3d4)) {
            return Optional.of(vec3d4);
        }
        for (double d : new double[]{0.5, 0.9, 0.1}) {
            for (double[] dArray : new double[][]{{0.5, 0.5}, {0.1, 0.1}, {0.1, 0.9}, {0.9, 0.1}, {0.9, 0.9}}) {
                vec3d4 = CombatAim.restore(box, new Vec3d(dArray[0], d, dArray[1]));
                if (!predicate.test(vec3d4)) continue;
                return Optional.of(vec3d4);
            }
        }
        return Optional.empty();
    }

    public static Vec3d predict(Box box, Vec3d vec3d, Vec3d vec3d2, double d, Predicate<Vec3d> predicate) {
        Vec3d vec3d3;
        Vec3d vec3d4 = new Vec3d(vec3d2.x, 0.0, vec3d2.z).multiply(d);
        if (vec3d4.lengthSquared() > 0.25) {
            vec3d4 = vec3d4.normalize().multiply(0.5);
        }
        return predicate.test(vec3d3 = CombatAim.clamp(box, vec3d.add(vec3d4))) ? vec3d3 : vec3d;
    }

    private CombatAim() {
    }
}


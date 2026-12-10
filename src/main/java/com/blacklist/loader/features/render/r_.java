/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ParticleContact$Hit
 *  com.blacklist.render.ParticleContact$Trace
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.ParticleContact;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class r_ {
    private final Vec3d k;
    private final Vec3d Z;
    private final Vec3d a;
    private final Vec3d v;
    private final double g;

    public r_(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4) {
        this(vec3d, vec3d2, vec3d3, vec3d4, Double.NaN);
    }

    public r_(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4, double d2) {
        this.k = vec3d;
        this.Z = vec3d2;
        this.a = vec3d3;
        this.v = vec3d4;
        this.g = d2;
    }

    public static r_ r(Box box, Vec3d vec3d, Vec3d vec3d2, ParticleContact.Trace trace) {
        Vec3d vec3d3;
        ParticleContact.Hit hit;
        Vec3d vec3d4 = box.getCenter();
        Vec3d vec3d5 = vec3d2.lengthSquared() < 1.0E-8 ? vec3d4.subtract(vec3d).normalize() : vec3d2.normalize();
        Vec3d vec3d6 = box.raycast(vec3d, vec3d.add(vec3d5.multiply(64.0))).orElseGet(() -> new Vec3d(Math.clamp(vec3d.x, box.minX, box.maxX), Math.clamp(vec3d.y, box.minY, box.maxY), Math.clamp(vec3d.z, box.minZ, box.maxZ)));
        Vec3d vec3d7 = vec3d6.subtract(vec3d4).normalize();
        if (vec3d7.lengthSquared() < 1.0E-8) {
            vec3d7 = new Vec3d(0.0, 1.0, 0.0);
        }
        if ((hit = trace.trace((vec3d3 = new Vec3d(vec3d4.x, box.minY, vec3d4.z)).add(0.0, 0.25, 0.0), vec3d3.add(0.0, -4.0, 0.0))) != null && hit.normal().y > 0.5) {
            return new r_(vec3d6.add(vec3d7.multiply(0.025)), vec3d7, hit.point().add(hit.normal().multiply(0.035)), hit.normal(), hit.point().y);
        }
        return new r_(vec3d6.add(vec3d7.multiply(0.025)), vec3d7, vec3d6.add(vec3d7.multiply(0.04)), vec3d7);
    }




    public Vec3d V() {
        return this.k;
    }

    public Vec3d t() {
        return this.Z;
    }

    public Vec3d h() {
        return this.a;
    }

    public Vec3d c() {
        return this.v;
    }

    public double g() {
        return this.g;
    }
}


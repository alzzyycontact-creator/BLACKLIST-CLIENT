/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.control;

import com.blacklist.control.InteractionGeometry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class HitZoneGeometry {
    public static final double CELL = 0.25;
    public static final double OFFSET = 0.012;

    public static Mesh build(Box box, double d, double d2, Sampler sampler, boolean bl) {
        ArrayList<Line> arrayList = new ArrayList<Line>();
        ArrayList<Triangle> arrayList2 = new ArrayList<Triangle>();
        if (!(d > 0.0) || !Double.isFinite(d)) {
            return new Mesh(List.of(), List.of());
        }
        double d3 = Math.min(8.0, d + Math.max(box.getLengthX(), box.getLengthZ()) / 2.0 + 0.25);
        Vec3d vec3d = box.getCenter();
        int n = (int)Math.floor((vec3d.x - d3) / 0.25);
        int n2 = (int)Math.ceil((vec3d.x + d3) / 0.25);
        int n3 = (int)Math.floor((vec3d.z - d3) / 0.25);
        int n4 = (int)Math.ceil((vec3d.z + d3) / 0.25);
        for (int i = n; i < n2; ++i) {
            for (int j = n3; j < n4; ++j) {
                double d4 = (double)i * 0.25;
                double d5 = (double)j * 0.25;
                Surface surface = sampler.at(d4 + 0.125, d5 + 0.125);
                if (surface == null) continue;
                double d6 = Math.max(d4, surface.minX);
                double d7 = Math.min(d4 + 0.25, surface.maxX);
                double d8 = Math.max(d5, surface.minZ);
                double d9 = Math.min(d5 + 0.25, surface.maxZ);
                if (d6 >= d7 || d8 >= d9 || !HitZoneGeometry.g(sampler, d6 + 1.0E-5, d8 + 1.0E-5, surface.y) || !HitZoneGeometry.g(sampler, d7 - 1.0E-5, d8 + 1.0E-5, surface.y) || !HitZoneGeometry.g(sampler, d7 - 1.0E-5, d9 - 1.0E-5, surface.y) || !HitZoneGeometry.g(sampler, d6 + 1.0E-5, d9 - 1.0E-5, surface.y)) continue;
                Vec3d vec3d2 = new Vec3d(d6, surface.y + 0.012, d8);
                Vec3d vec3d3 = new Vec3d(d7, surface.y + 0.012, d8);
                Vec3d vec3d4 = new Vec3d(d7, surface.y + 0.012, d9);
                Vec3d vec3d5 = new Vec3d(d6, surface.y + 0.012, d9);
                HitZoneGeometry.B(box, d, d2, vec3d2, vec3d3, vec3d4, arrayList, bl ? arrayList2 : null);
                HitZoneGeometry.B(box, d, d2, vec3d2, vec3d4, vec3d5, arrayList, bl ? arrayList2 : null);
                HitZoneGeometry.z(box, d, d2, sampler, vec3d2, vec3d3, 0.0, -0.003, surface.y, arrayList);
                HitZoneGeometry.z(box, d, d2, sampler, vec3d3, vec3d4, 0.003, 0.0, surface.y, arrayList);
                HitZoneGeometry.z(box, d, d2, sampler, vec3d4, vec3d5, 0.0, 0.003, surface.y, arrayList);
                HitZoneGeometry.z(box, d, d2, sampler, vec3d5, vec3d2, -0.003, 0.0, surface.y, arrayList);
            }
        }
        return new Mesh(List.copyOf(arrayList), List.copyOf(arrayList2));
    }

    private static boolean g(Sampler sampler, double d, double d2, double d3) {
        Surface surface = sampler.at(d, d2);
        return surface != null && Math.abs(surface.y - d3) < 0.001;
    }

    private static void z(Box box, double d, double d2, Sampler sampler, Vec3d vec3d, Vec3d vec3d2, double d3, double d4, double d5, List<Line> list) {
        Surface surface = sampler.at((vec3d.x + vec3d2.x) / 2.0 + d3, (vec3d.z + vec3d2.z) / 2.0 + d4);
        if (surface == null || d5 - surface.y < 0.001 || d5 - surface.y > 1.05) {
            return;
        }
        Vec3d vec3d3 = vec3d.add(d3, 0.0, d4);
        Vec3d vec3d4 = vec3d2.add(d3, 0.0, d4);
        Vec3d vec3d5 = new Vec3d(vec3d4.x, surface.y + 0.012, vec3d4.z);
        Vec3d vec3d6 = new Vec3d(vec3d3.x, surface.y + 0.012, vec3d3.z);
        HitZoneGeometry.B(box, d, d2, vec3d3, vec3d4, vec3d5, list, null);
        HitZoneGeometry.B(box, d, d2, vec3d3, vec3d5, vec3d6, list, null);
    }

    public static double field(Box box, Vec3d vec3d, double d, double d2) {
        return InteractionGeometry.distance(vec3d.add(0.0, d - 0.012, 0.0), box) - d2;
    }

    private static void B(Box box, double d, double d2, Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, List<Line> list, List<Triangle> list2) {
        int n;
        Vec3d[] Vec3dArray = new Vec3d[]{vec3d, vec3d2, vec3d3};
        double[] dArray = new double[]{HitZoneGeometry.field(box, vec3d, d2, d), HitZoneGeometry.field(box, vec3d2, d2, d), HitZoneGeometry.field(box, vec3d3, d2, d)};
        double[] dArray2 = dArray;
        if (dArray2[0] > 0.0 && dArray2[1] > 0.0 && dArray2[2] > 0.0) {
            return;
        }
        if (list2 == null && dArray2[0] <= 0.0 && dArray2[1] <= 0.0 && dArray2[2] <= 0.0) {
            return;
        }
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>(4);
        ArrayList<Vec3d> arrayList2 = new ArrayList<Vec3d>(2);
        for (n = 0; n < 3; ++n) {
            int n2 = (n + 1) % 3;
            if (dArray2[n] <= 0.0) {
                arrayList.add(Vec3dArray[n]);
            }
            if (dArray2[n] <= 0.0 == dArray2[n2] <= 0.0) continue;
            Vec3d vec3d4 = HitZoneGeometry.E(box, d, d2, Vec3dArray[n], Vec3dArray[n2], dArray2[n] <= 0.0);
            arrayList.add(vec3d4);
            arrayList2.add(vec3d4);
        }
        if (arrayList2.size() == 2 && ((Vec3d)arrayList2.get(0)).squaredDistanceTo((Vec3d)arrayList2.get(1)) > 1.0E-12) {
            list.add(new Line((Vec3d)arrayList2.get(0), (Vec3d)arrayList2.get(1)));
        }
        if (list2 != null) {
            n = 1;
            while (n + 1 < arrayList.size()) {
                list2.add(new Triangle((Vec3d)arrayList.get(0), (Vec3d)arrayList.get(n), (Vec3d)arrayList.get(n + 1)));
                ++n;
            }
        }
    }

    private static Vec3d E(Box box, double d, double d2, Vec3d vec3d, Vec3d vec3d2, boolean bl) {
        double d3 = 0.0;
        double d4 = 1.0;
        for (int i = 0; i < 12; ++i) {
            double d5 = (d3 + d4) / 2.0;
            if (HitZoneGeometry.field(box, vec3d.lerp(vec3d2, d5), d2, d) <= 0.0 == bl) {
                d3 = d5;
                continue;
            }
            d4 = d5;
        }
        return vec3d.lerp(vec3d2, (d3 + d4) / 2.0);
    }

    public static Surface surface(List<Box> list, double d, double d2, double d3) {
        Box box = null;
        for (Box box2 : list) {
            if (d < box2.minX || d >= box2.maxX || d2 < box2.minZ || d2 >= box2.maxZ || box2.maxY < d3 - 1.5 || box2.maxY > d3 + 1.05) continue;
            boolean bl = false;
            for (Box box3 : list) {
                if (!(d >= box3.minX) || !(d < box3.maxX) || !(d2 >= box3.minZ) || !(d2 < box3.maxZ) || !(box3.minY <= box2.maxY + 0.001) || !(box3.maxY > box2.maxY + 0.001)) continue;
                bl = true;
                break;
            }
            if (bl || box != null && !(Math.abs(box2.maxY - d3) < Math.abs(box.maxY - d3)) && (Math.abs(box2.maxY - d3) != Math.abs(box.maxY - d3) || !(box2.maxY > box.maxY))) continue;
            box = box2;
        }
        if (box == null) {
            return null;
        }
        return new Surface(box.minX, box.minZ, box.maxX, box.maxZ, box.maxY);
    }

    private HitZoneGeometry() {
    }

    public record Mesh(List<Line> outline, List<Triangle> fill) {
    }

    @FunctionalInterface
    public static interface Sampler {
        public Surface at(double var1, double var3);
    }

    public record Surface(double minX, double minZ, double maxX, double maxZ, double y) {
    }

    public record Line(Vec3d from, Vec3d to) {
    }

    public record Triangle(Vec3d a, Vec3d b, Vec3d c) {
    }
}


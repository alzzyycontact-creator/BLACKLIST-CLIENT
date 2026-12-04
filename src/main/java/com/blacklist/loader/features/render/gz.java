/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class gz {
    public static final double h = 8.0;
    public static final double F = 0.012;
    public static final int p = 361;
    public static final int R = 32;
    public static final int j = 128;
    public static final int V = 4096;

    public static List<r> z(Vec3d vec3d, double d2, d d3) {
        int n2;
        double d4 = Math.clamp(d2, 0.5, 8.0);
        ArrayList<int[]> arrayList = new ArrayList<int[]>();
        int n3 = (int)Math.floor(vec3d.x - d4);
        while ((double)n3 <= Math.floor(vec3d.x + d4)) {
            n2 = (int)Math.floor(vec3d.z - d4);
            while ((double)n2 <= Math.floor(vec3d.z + d4)) {
                double d5;
                double d6 = Math.max(Math.max((double)n3 - vec3d.x, vec3d.x - (double)(n3 + 1)), 0.0);
                if (d6 * d6 + (d5 = Math.max(Math.max((double)n2 - vec3d.z, vec3d.z - (double)(n2 + 1)), 0.0)) * d5 <= d4 * d4) {
                    arrayList.add(new int[]{n3, n2});
                }
                ++n2;
            }
            ++n3;
        }
        arrayList.sort(Comparator.comparingDouble(nArray -> Math.hypot((double)nArray[0] + 0.5 - vec3d.x, (double)nArray[1] + 0.5 - vec3d.z)));
        LinkedHashMap<String, r> linkedHashMap = new LinkedHashMap<String, r>();
        n2 = 0;
        block2: for (int[] nArray2 : arrayList) {
            if (n2++ >= 361 || linkedHashMap.size() >= 4096) break;
            int n4 = nArray2[0];
            int n5 = nArray2[1];
            List<Box> list = d3.t(n4, n5);
            if (list.size() > 32) continue;
            List<a> list2 = gz.Y(list, n4, n5, vec3d.y);
            for (a a2 : list2) {
                gz.T(linkedHashMap, a2, gz.i(list2, a2, 0), 0, vec3d, d4);
                gz.T(linkedHashMap, a2, gz.i(list2, a2, 1), 1, vec3d, d4);
                gz.T(linkedHashMap, a2, gz.i(list2, a2, 2), 2, vec3d, d4);
                gz.T(linkedHashMap, a2, gz.i(list2, a2, 3), 3, vec3d, d4);
                if (linkedHashMap.size() < 4096) continue;
                continue block2;
            }
        }
        return List.copyOf(linkedHashMap.values());
    }

    private static List<a> Y(List<Box> list, int n2, int n3, double d2) {
        TreeSet<Double> treeSet = new TreeSet<Double>(List.of(Double.valueOf(n2), Double.valueOf((double)n2 + 1.0)));
        TreeSet<Double> treeSet2 = new TreeSet<Double>(List.of(Double.valueOf(n3), Double.valueOf((double)n3 + 1.0)));
        for (Box doubleArray2 : list) {
            treeSet.add(Math.clamp(doubleArray2.minX, (double)n2, (double)(n2 + 1)));
            treeSet.add(Math.clamp(doubleArray2.maxX, (double)n2, (double)(n2 + 1)));
            treeSet2.add(Math.clamp(doubleArray2.minZ, (double)n3, (double)(n3 + 1)));
            treeSet2.add(Math.clamp(doubleArray2.maxZ, (double)n3, (double)(n3 + 1)));
        }
        if ((treeSet.size() - 1) * (treeSet2.size() - 1) > 128) {
            return List.of();
        }
        Double[] doubleArray3 = (Double[])treeSet.toArray(Double[]::new);
        Double[] doubleArray = (Double[])treeSet2.toArray(Double[]::new);
        ArrayList<a> arrayList = new ArrayList<a>();
        int n4 = 0;
        while (n4 + 1 < doubleArray3.length) {
            int n5 = 0;
            while (n5 + 1 < doubleArray.length) {
                double d3 = gz.O(list, (doubleArray3[n4] + doubleArray3[n4 + 1]) / 2.0, (doubleArray[n5] + doubleArray[n5 + 1]) / 2.0, d2);
                if (Double.isFinite(d3)) {
                    arrayList.add(new a(doubleArray3[n4], doubleArray[n5], doubleArray3[n4 + 1], doubleArray[n5 + 1], d3));
                }
                ++n5;
            }
            ++n4;
        }
        return arrayList;
    }

    public static double O(List<Box> list, double d2, double d3, double d4) {
        ArrayList<Box> arrayList = new ArrayList<Box>();
        for (Box box2 : list) {
            if (!gz.v(box2, d2, d3)) continue;
            arrayList.add(box2);
        }
        arrayList.sort(Comparator.comparingDouble(box -> box.minY));
        double d5 = Double.NaN;
        int n2 = 0;
        while (n2 < arrayList.size()) {
            double d6 = ((Box)arrayList.get((int)n2)).minY;
            double d7 = ((Box)arrayList.get((int)n2++)).maxY;
            while (n2 < arrayList.size() && ((Box)arrayList.get((int)n2)).minY <= d7 + 0.001) {
                d7 = Math.max(d7, ((Box)arrayList.get((int)n2++)).maxY);
            }
            if (d7 < d4 - 1.5 || d7 > d4 + 1.05 || d7 > d4 + 0.05 && d6 > d4 + 0.05 || Double.isFinite(d5) && !(Math.abs(d7 - d4) < Math.abs(d5 - d4))) continue;
            d5 = d7;
        }
        return d5;
    }

    private static boolean v(Box box, double d2, double d3) {
        return d2 >= box.minX && d2 < box.maxX && d3 >= box.minZ && d3 < box.maxZ;
    }

    private static double i(List<a> list, a a2, int n2) {
        double d2 = (a2.e + a2.x) / 2.0;
        double d3 = (a2.Z + a2.A) / 2.0;
        if (n2 == 0) {
            d3 = a2.Z - 1.0E-4;
        }
        if (n2 == 1) {
            d2 = a2.x + 1.0E-4;
        }
        if (n2 == 2) {
            d3 = a2.A + 1.0E-4;
        }
        if (n2 == 3) {
            d2 = a2.e - 1.0E-4;
        }
        for (a a3 : list) {
            if (!(d2 >= a3.e) || !(d2 < a3.x) || !(d3 >= a3.Z) || !(d3 < a3.A)) continue;
            return a3.L;
        }
        return Double.NaN;
    }

    private static void T(Map<String, r> map, a a2, double d2, int n2, Vec3d vec3d, double d3) {
        Vec3d vec3d2;
        Vec3d vec3d3;
        if (Math.abs(d2 - a2.L) < 0.001 || map.size() >= 4096) {
            return;
        }
        double d4 = a2.L + 0.012;
        if (n2 == 0) {
            vec3d3 = new Vec3d(a2.e, d4, a2.Z);
            vec3d2 = new Vec3d(a2.x, d4, a2.Z);
        } else if (n2 == 1) {
            vec3d3 = new Vec3d(a2.x, d4, a2.Z);
            vec3d2 = new Vec3d(a2.x, d4, a2.A);
        } else if (n2 == 2) {
            vec3d3 = new Vec3d(a2.e, d4, a2.A);
            vec3d2 = new Vec3d(a2.x, d4, a2.A);
        } else {
            vec3d3 = new Vec3d(a2.e, d4, a2.Z);
            vec3d2 = new Vec3d(a2.e, d4, a2.A);
        }
        double d5 = Math.hypot((vec3d3.x + vec3d2.x) / 2.0 - vec3d.x, (vec3d3.z + vec3d2.z) / 2.0 - vec3d.z);
        if (d5 > d3) {
            return;
        }
        String string = vec3d3.toString() + "/" + String.valueOf(vec3d2);
        map.putIfAbsent(string, new r(vec3d3, vec3d2, d5));
    }

    private gz() {
    }

    public static interface d {
        public List<Box> t(int var1, int var2);
    }

    private static final class a {
        private final double e;
        private final double Z;
        private final double x;
        private final double A;
        private final double L;

        private a(double d2, double d3, double d4, double d5, double d6) {
            this.e = d2;
            this.Z = d3;
            this.x = d4;
            this.A = d5;
            this.L = d6;
        }




        public double x() {
            return this.e;
        }

        public double P() {
            return this.Z;
        }

        public double N() {
            return this.x;
        }

        public double y() {
            return this.A;
        }

        public double k() {
            return this.L;
        }
    }

    public static final class r {
        private final Vec3d s;
        private final Vec3d W;
        private final double n;

        public r(Vec3d vec3d, Vec3d vec3d2, double d2) {
            this.s = vec3d;
            this.W = vec3d2;
            this.n = d2;
        }




        public Vec3d U() {
            return this.s;
        }

        public Vec3d e() {
            return this.W;
        }

        public double C() {
            return this.n;
        }
    }
}


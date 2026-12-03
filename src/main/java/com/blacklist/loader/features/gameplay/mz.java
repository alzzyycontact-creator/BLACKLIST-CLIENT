/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.RotationController
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.RotationController;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;

public final class mz {
    private static final int w = 4;
    private static final int U = 8;
    public static final double y = 0.35;
    private static final List<Box> V = List.of(new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
    private static final float[] v = new float[]{0.0f, 10.0f, -10.0f, 20.0f, -20.0f, 30.0f, -30.0f, 40.0f, -40.0f};
    private static final float[] W = new float[]{0.0f};
    private static final float[] Y = Arrays.copyOfRange(v, 1, v.length);
    private static final double b = 15.0;
    private static final int a = 6;

    public static int Q(double d2) {
        return MathHelper.floor(d2 + 1.0E-6) - 1;
    }

    public static List<Integer> d(int n2, int n3) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        int n4 = Math.max(n3, n2 - 4 + 1);
        arrayList.add(n2);
        for (int i2 = n2 - 1; i2 >= n4; --i2) {
            arrayList.add(i2);
        }
        return List.copyOf(arrayList);
    }

    public static List<List<BlockPos>> o(Vec3d vec3d, Box box, Vec3d vec3d2, List<Integer> list, boolean bl, Predicate<BlockPos> predicate, Predicate<BlockPos> predicate2) {
        ArrayList<List<BlockPos>> arrayList = new ArrayList<List<BlockPos>>();
        for (int n2 : list) {
            List<BlockPos> list2;
            List<BlockPos> list3 = mz.D(vec3d, box, vec3d2, n2);
            arrayList.add(list3);
            if (!bl || (list2 = mz.p(list3, predicate, predicate2)).isEmpty()) continue;
            arrayList.add(list2);
        }
        return List.copyOf(arrayList);
    }

    public static List<BlockPos> p(List<BlockPos> list, Predicate<BlockPos> predicate, Predicate<BlockPos> predicate2) {
        LinkedHashSet<BlockPos> linkedHashSet = new LinkedHashSet<BlockPos>();
        for (BlockPos blockPos : list) {
            if (!predicate.test(blockPos) || mz.m(blockPos, predicate2)) continue;
            for (Direction direction : Direction$Type.field_11062) {
                BlockPos blockPos2 = blockPos.method_10093(direction);
                if (list.contains(blockPos2) || !predicate.test(blockPos2) || !mz.m(blockPos2, predicate2)) continue;
                linkedHashSet.add(blockPos2);
            }
        }
        return linkedHashSet.stream().limit(8L).toList();
    }

    private static boolean m(BlockPos blockPos, Predicate<BlockPos> predicate) {
        for (Direction direction : Direction.values()) {
            if (!predicate.test(blockPos.method_10093(direction))) continue;
            return true;
        }
        return false;
    }

    public static List<BlockPos> D(Vec3d vec3d, Box box, Vec3d vec3d2, int n2) {
        Vec3d vec3d3 = new Vec3d(vec3d2.x, 0.0, vec3d2.z);
        if (vec3d3.lengthSquared() > 0.36) {
            vec3d3 = vec3d3.normalize().multiply(0.6);
        }
        double d2 = Math.clamp(box.getLengthX() * 0.5 - 0.001, 0.0, 0.49);
        double d3 = Math.clamp(box.getLengthZ() * 0.5 - 0.001, 0.0, 0.49);
        LinkedHashSet<BlockPos> linkedHashSet = new LinkedHashSet<BlockPos>();
        BlockPos blockPos2 = new BlockPos(MathHelper.floor(vec3d.x), n2, MathHelper.floor(vec3d.z));
        linkedHashSet.add(blockPos2);
        for (double d4 : new double[]{0.0, 0.5, 1.0}) {
            Vec3d vec3d4 = vec3d.add(vec3d3.multiply(d4));
            for (double d5 : new double[]{-d2, 0.0, d2}) {
                for (double d6 : new double[]{-d3, 0.0, d3}) {
                    linkedHashSet.add(new BlockPos(MathHelper.floor(vec3d4.x + d5), n2, MathHelper.floor(vec3d4.z + d6)));
                }
            }
        }
        Object object = new ArrayList(linkedHashSet);
        ((ArrayList)object).remove(blockPos2);
        ((ArrayList)object).sort(Comparator.comparingDouble(blockPos -> Vec3d.ofCenter(blockPos).multiply(1.0, 0.0, 1.0).squaredDistanceTo(vec3d.multiply(1.0, 0.0, 1.0))));
        ((ArrayList)object).addFirst(blockPos2);
        return List.copyOf(((ArrayList)object).subList(0, Math.min(9, ((ArrayList)object).size())));
    }

    public static int L(List<Boolean> list, int n2) {
        int n3 = list.indexOf(true);
        if (n3 >= 0 || list.isEmpty()) {
            return n3;
        }
        return n2 >= 0 && n2 < list.size() ? n2 : 0;
    }

    public static List<Vec3d> I(BlockPos blockPos) {
        Vec3d vec3d = Vec3d.ofCenter(blockPos);
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>(27);
        for (double d2 : new double[]{0.3, 0.0, -0.3}) {
            for (double d3 : new double[]{0.0, -0.3, 0.3}) {
                for (double d4 : new double[]{0.0, -0.3, 0.3}) {
                    arrayList.add(vec3d.add(d3, d2, d4));
                }
            }
        }
        return arrayList;
    }

    public static Vec3d c(List<Vec3d> list, Vec3d vec3d, float f2, float f3, Predicate<Vec3d> predicate) {
        double[] dArray = new double[list.size()];
        ArrayList<Integer> arrayList = new ArrayList<Integer>(list.size());
        for (int i2 = 0; i2 < list.size(); ++i2) {
            Vec3d vec3d2 = list.get(i2).subtract(vec3d);
            double d2 = Math.hypot(vec3d2.x, vec3d2.z);
            float f4 = (float)Math.toDegrees(Math.atan2(vec3d2.z, vec3d2.x)) - 90.0f;
            float f5 = (float)(-Math.toDegrees(Math.atan2(vec3d2.y, d2)));
            dArray[i2] = Math.abs(MathHelper.wrapDegrees(f4 - f2)) + Math.abs(f5 - f3) + (float)(d2 < 0.35 ? 1000 : 0);
            arrayList.add(i2);
        }
        arrayList.sort(Comparator.comparingDouble(n2 -> dArray[n2]));
        Iterator iterator = arrayList.iterator();
        while (iterator.hasNext()) {
            int n3 = (Integer)iterator.next();
            if (!predicate.test(list.get(n3).subtract(vec3d))) continue;
            return list.get(n3);
        }
        return null;
    }

    public static float a(Vec3d vec3d, float f2) {
        return vec3d.x * vec3d.x + vec3d.z * vec3d.z < 1.0E-8 ? f2 : (float)Math.toDegrees(Math.atan2(-vec3d.z, -vec3d.x)) - 90.0f;
    }

    public static boolean X(float f2) {
        double d2 = MathHelper.wrapDegrees(f2 - 45.0f);
        return Math.abs(d2 - (double)(Math.round(d2 / 90.0) * 90L)) < 15.0;
    }

    public static float[] W(BlockPos blockPos, Direction direction, List<Vec3d> list, Vec3d vec3d, float f2, float f3, float f4, Predicate<Vec3d> predicate) {
        float[] fArray = mz.x(blockPos, direction, vec3d, f2, f3, predicate);
        if (fArray != null) {
            return fArray;
        }
        Vec3d vec3d2 = mz.c(list, vec3d, f2, f4, predicate);
        return vec3d2 == null ? null : RotationController.toward((Vec3d)vec3d, (Vec3d)vec3d2);
    }

    public static float[] x(BlockPos blockPos, Direction direction, Vec3d vec3d, float f2, float f3, Predicate<Vec3d> predicate) {
        if (mz.X(f2)) {
            return mz.l(v, blockPos, direction, vec3d, f2, f3, predicate);
        }
        float[] fArray = mz.l(W, blockPos, direction, vec3d, f2, f3, predicate);
        return fArray != null ? fArray : mz.l(Y, blockPos, direction, vec3d, f2, f3, predicate);
    }

    private static float[] l(float[] fArray, BlockPos blockPos, Direction direction, Vec3d vec3d, float f2, float f4, Predicate<Vec3d> predicate) {
        ArrayList<Float> arrayList = new ArrayList<Float>(fArray.length);
        for (float f5 : fArray) {
            arrayList.add(Float.valueOf(f2 + f5));
        }
        arrayList.sort(Comparator.comparingDouble(f3 -> Math.abs(MathHelper.wrapDegrees(f3.floatValue() - f4))));
        java.util.Iterator<Float> object = arrayList.iterator();
        while (object.hasNext()) {
            float f6 = object.next().floatValue();
            float f7 = mz.M(blockPos, direction, vec3d, f6, predicate);
            if (Float.isNaN(f7)) continue;
            return new float[]{f6, f7};
        }
        return null;
    }

    private static float M(BlockPos blockPos, Direction direction, Vec3d vec3d, float f2, Predicate<Vec3d> predicate) {
        ArrayList<Float> arrayList = new ArrayList<Float>();
        for (int i2 = 0; i2 <= 180; ++i2) {
            float f4 = (float)i2 * 0.5f;
            BlockHitResult blockHitResult = Box.raycast(V, vec3d, vec3d.add(Vec3d.fromPolar(f4, f2).multiply(8.0)), blockPos);
            if (blockHitResult == null || direction != null && blockHitResult.getSide() != direction) continue;
            arrayList.add(Float.valueOf(f4));
        }
        if (arrayList.isEmpty()) {
            return Float.NaN;
        }
        ArrayList<Float> arrayList2 = new ArrayList<Float>(6);
        double d2 = Math.max(1.0, (double)arrayList.size() / 6.0);
        for (double d3 = d2 / 2.0; d3 < (double)arrayList.size() && arrayList2.size() < 6; d3 += d2) {
            arrayList2.add((Float)arrayList.get((int)d3));
        }
        float f5 = ((Float)arrayList.get(arrayList.size() / 2)).floatValue();
        arrayList2.sort(Comparator.comparingDouble(f3 -> Math.abs(f3.floatValue() - f5)));
        Iterator iterator = arrayList2.iterator();
        while (iterator.hasNext()) {
            float f6 = ((Float)iterator.next()).floatValue();
            if (!predicate.test(Vec3d.fromPolar(f6, f2))) continue;
            return f6;
        }
        return Float.NaN;
    }

    public static float[] w(BlockPos blockPos, Vec3d vec3d, float f2, float f3, float f4, Predicate<Vec3d> predicate, Predicate<Vec3d> predicate2) {
        List<Vec3d> list = mz.I(blockPos);
        float[] fArray = mz.W(blockPos, null, list, vec3d, f2, f3, f4, predicate);
        return fArray != null ? fArray : mz.W(blockPos, null, list, vec3d, f2, f3, f4, predicate2);
    }

    public static float[] C(BlockPos blockPos, Direction direction, List<Vec3d> list, Vec3d vec3d, float f2, float f3, float f4, Predicate<Vec3d> predicate, Predicate<Vec3d> predicate2, boolean bl) {
        float[] fArray;
        boolean bl2 = !mz.X(f2);
        float[] fArray2 = bl2 ? Y : v;
        float[] fArray3 = fArray = bl2 ? mz.l(W, blockPos, direction, vec3d, f2, f3, predicate) : null;
        if (fArray == null && bl2) {
            fArray = mz.l(W, blockPos, direction, vec3d, f2, f3, predicate2);
        }
        if (fArray == null) {
            fArray = mz.l(fArray2, blockPos, direction, vec3d, f2, f3, predicate);
        }
        if (fArray == null) {
            fArray = mz.l(fArray2, blockPos, direction, vec3d, f2, f3, predicate2);
        }
        if (fArray != null || !bl) {
            return fArray;
        }
        fArray = mz.W(blockPos, direction, list, vec3d, f2, f3, f4, predicate);
        return fArray != null ? fArray : mz.W(blockPos, direction, list, vec3d, f2, f3, f4, predicate2);
    }

    public static boolean d(BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2, double d2) {
        return Box.raycast(V, vec3d, vec3d.add(vec3d2.normalize().multiply(d2)), blockPos) != null;
    }

    public static Vec3d v(Vec3d vec3d, Vec3d vec3d2, double d2) {
        Vec3d vec3d3 = new Vec3d(vec3d2.x, 0.0, vec3d2.z);
        if (vec3d3.lengthSquared() > 1.0E-8) {
            vec3d3 = vec3d3.normalize().multiply(d2);
        }
        return new Vec3d(vec3d.x, 0.0, vec3d.z).add(vec3d3);
    }

    public static double U(double d2, boolean bl, boolean bl2, double d3) {
        return bl ? (bl2 ? d3 : 0.0) : d2;
    }

    public static boolean S(int n2) {
        return n2 <= 1;
    }

    public static boolean y(Box box, Vec3d vec3d, double d2, Predicate<Box> predicate) {
        return predicate.test(new Box(box.minX + 1.0E-7 + vec3d.x, box.minY - d2 - 1.0E-7, box.minZ + 1.0E-7 + vec3d.z, box.maxX - 1.0E-7 + vec3d.x, box.minY, box.maxZ - 1.0E-7 + vec3d.z));
    }

    public static BlockPos H(List<BlockPos> list, Predicate<BlockPos> predicate, Predicate<BlockPos> predicate2, Predicate<BlockPos> predicate3) {
        for (BlockPos blockPos : list) {
            if (!predicate.test(blockPos)) continue;
            for (Direction direction : Direction.values()) {
                BlockPos blockPos2;
                if (direction == Direction.field_11036 || !predicate2.test(blockPos2 = blockPos.method_10093(direction)) || !predicate3.test(blockPos2)) continue;
                return blockPos2;
            }
        }
        return null;
    }

    private mz() {
    }
}


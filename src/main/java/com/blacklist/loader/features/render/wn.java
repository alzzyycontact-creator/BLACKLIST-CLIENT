/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.LongPredicate;
import net.minecraft.util.math.ChunkPos;

public final class wn {
    public static final int C = 8192;
    private final Map<Long, v[]> J = new LinkedHashMap<Long, v[]>();
    private final Set<Long> K = new HashSet<Long>();
    private final Set<Long> y = new HashSet<Long>();
    private final Set<Long> M = new HashSet<Long>();
    private int Y;
    private int S;

    public void clear() {
        this.J.clear();
        this.K.clear();
        this.y.clear();
        this.M.clear();
        this.Y = 0;
    }

    public void Y(long l5) {
        this.J.remove(l5);
        this.K.remove(l5);
        this.y.remove(l5);
        this.M.remove(l5);
    }

    public static boolean J(v[] vArray, int n2, int n3) {
        for (int i2 = 1; i2 <= Math.min(n2, vArray.length - 1); ++i2) {
            int n4 = (n3 + i2 - 1) * 16;
            int n5 = n4 + 15;
            if (n5 < -64 || n4 > 184 || n5 >= 62 || vArray[i2] != v.q) continue;
            return true;
        }
        return false;
    }

    public boolean S(int n2, int n3, int n4, int n5, BitSet bitSet, BitSet bitSet2, List<v> list) {
        int n6;
        long l9;
        boolean bl;
        if (n4 <= 0 || n4 > 256) {
            return false;
        }
        if (n4 != this.Y || n5 != this.S) {
            this.clear();
            this.Y = n4;
            this.S = n5;
        }
        boolean bl2 = bl = !this.J.containsKey(l9 = ChunkPos.toLong(n2, n3)) && this.J.size() >= 8192;
        if (bl) {
            this.Y(this.J.keySet().iterator().next());
        }
        v[] vArray2d = this.J.computeIfAbsent(l9, l5 -> {
            v[] vArray2d = new v[this.Y + 2];
            Arrays.fill((Object[])vArray2d, (Object)v.d);
            return vArray2d;
        });
        int n7 = 0;
        for (n6 = 0; n6 < vArray2d.length; ++n6) {
            if (bitSet != null && bitSet.get(n6)) {
                vArray2d[n6] = n7 < list.size() ? list.get(n7) : v.d;
                ++n7;
                continue;
            }
            if (bitSet2 == null || !bitSet2.get(n6)) continue;
            vArray2d[n6] = v.B;
        }
        n6 = wn.J(vArray2d, this.Y, this.S) && this.K.add(l9) ? 1 : 0;
        return n6 != 0 || bl;
    }

    public Set<Long> V() {
        return Set.copyOf(this.K);
    }

    public Set<Long> r() {
        return Set.copyOf(this.M);
    }

    public int tracked() {
        return this.J.size();
    }

    public static v s(byte[] byArray) {
        if (byArray == null || byArray.length != 2048) {
            return v.d;
        }
        boolean bl = true;
        boolean bl2 = true;
        for (byte by : byArray) {
            if ((bl &= by == 0) || (bl2 &= by == -1)) continue;
            return v.z;
        }
        return bl ? v.q : v.o;
    }

    public static List<List<Long>> K(Set<Long> set) {
        TreeSet<Long> treeSet = new TreeSet<Long>(set);
        ArrayList arrayList = new ArrayList();
        while (!treeSet.isEmpty()) {
            long l5 = (Long)treeSet.iterator().next();
            treeSet.remove(l5);
            ArrayDeque<Long> arrayDeque = new ArrayDeque<Long>();
            arrayDeque.add(l5);
            ArrayList<Long> arrayList2 = new ArrayList<Long>();
            while (!arrayDeque.isEmpty()) {
                long l9 = (Long)arrayDeque.removeFirst();
                arrayList2.add(l9);
                ChunkPos chunkPos = new ChunkPos(l9);
                for (int i2 = -2; i2 <= 2; ++i2) {
                    for (int i3 = -2; i3 <= 2; ++i3) {
                        long l10;
                        if (i2 == 0 && i3 == 0 || !treeSet.remove(l10 = ChunkPos.toLong(chunkPos.x + i2, chunkPos.z + i3))) continue;
                        arrayDeque.addLast(l10);
                    }
                }
            }
            arrayList.add(List.copyOf(arrayList2));
        }
        return List.copyOf(arrayList);
    }

    public static long a(List<Long> list, int n2, int n3) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException("Empty candidate group");
        }
        return list.stream().min(Comparator.comparingDouble(l5 -> {
            ChunkPos chunkPos = new ChunkPos((long)l5);
            double d2 = (double)chunkPos.x - (double)n2;
            double d3 = (double)chunkPos.z - (double)n3;
            return d2 * d2 + d3 * d3;
        }).thenComparingLong(Long::longValue)).orElseThrow();
    }

    public List<Long> P(int n2, int n3, int n4) {
        ArrayList<Long> arrayList = new ArrayList<Long>();
        for (List<Long> list : wn.K(this.K)) {
            long l5;
            if (list.size() < n2) continue;
            boolean bl = list.stream().anyMatch(this.y::contains);
            this.y.addAll(list);
            if (bl || !this.M.add(l5 = wn.a(list, n3, n4))) continue;
            arrayList.add(l5);
        }
        return List.copyOf(arrayList);
    }

    public boolean y(LongPredicate longPredicate) {
        boolean bl = false;
        for (long l5 : List.copyOf(this.J.keySet())) {
            if (longPredicate.test(l5)) continue;
            this.Y(l5);
            bl = true;
        }
        return bl;
    }

    public static enum v {

        d,
        B,
        q,
        o,
        z;

    }
}


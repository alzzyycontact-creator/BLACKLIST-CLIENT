/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.util.math.ChunkPos;

public final class w7 {
    public static List<h> H(Set<Long> set, int n2) {
        if (n2 < 0 || n2 > 4 || set.size() > 1024) {
            throw new IllegalArgumentException("Invalid finding zone bounds");
        }
        TreeSet<Long> treeSet = new TreeSet<Long>(set);
        ArrayList<h> arrayList = new ArrayList<h>();
        while (!treeSet.isEmpty()) {
            HashSet<Long> hashSet = new HashSet<Long>();
            ArrayDeque<Long> arrayDeque = new ArrayDeque<Long>();
            long l5 = treeSet.first();
            treeSet.remove(l5);
            arrayDeque.add(l5);
            double d2 = 0.0;
            double d3 = 0.0;
            while (!arrayDeque.isEmpty()) {
                long l9 = (Long)arrayDeque.removeFirst();
                hashSet.add(l9);
                ChunkPos chunkPos = new ChunkPos(l9);
                d2 += (double)chunkPos.getStartX() + 8.0;
                d3 += (double)chunkPos.getStartZ() + 8.0;
                for (int i2 = -n2; i2 <= n2; ++i2) {
                    for (int i3 = -n2; i3 <= n2; ++i3) {
                        long l10 = ChunkPos.toLong(chunkPos.x + i2, chunkPos.z + i3);
                        if (!treeSet.remove(l10)) continue;
                        arrayDeque.addLast(l10);
                    }
                }
            }
            arrayList.add(new h(Set.copyOf(hashSet), d2 / (double)hashSet.size(), d3 / (double)hashSet.size()));
        }
        return List.copyOf(arrayList);
    }

    private w7() {
    }

    public static final class h {
        private final Set<Long> Y;
        private final double G;
        private final double U;

        public h(Set<Long> set, double d2, double d3) {
            this.Y = set;
            this.G = d2;
            this.U = d3;
        }




        public Set<Long> M() {
            return this.Y;
        }

        public double A() {
            return this.G;
        }

        public double O() {
            return this.U;
        }
    }
}


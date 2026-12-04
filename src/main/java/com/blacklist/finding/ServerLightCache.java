/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.ChunkPos
 */
package com.blacklist.finding;

import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongPredicate;
import net.minecraft.util.math.ChunkPos;

public final class ServerLightCache {
    public static final int MIN_SECTION = -4;
    public static final int MAX_SECTION = 8;
    public static final int CHUNK_LIMIT = 625;
    private final Map<Long, byte[][]> I = new HashMap<Long, byte[][]>();
    private final Map<Long, BitSet> g = new HashMap<Long, BitSet>();
    private final Set<Long> U = new HashSet<Long>();
    private static final byte[] u = new byte[2048];

    public void clear() {
        this.I.clear();
        this.g.clear();
        this.U.clear();
    }

    public void unload(long l) {
        this.I.remove(l);
        this.g.remove(l);
        this.U.remove(l);
    }

    public void prune(LongPredicate longPredicate) {
        this.I.keySet().removeIf(l -> !longPredicate.test((long)l));
        this.g.keySet().retainAll(this.I.keySet());
        this.U.retainAll(this.I.keySet());
    }

    public int size() {
        return this.I.size();
    }

    public Set<Long> drainDirty() {
        Set<Long> set = Set.copyOf(this.U);
        this.U.clear();
        return set;
    }

    public void ingest(int n, int n2, int n3, BitSet bitSet, BitSet bitSet2, List<byte[]> list) {
        int n4;
        long l2 = ChunkPos.toLong((int)n, (int)n2);
        if (!this.I.containsKey(l2) && this.I.size() >= 625) {
            return;
        }
        byte[][] byArray = this.I.computeIfAbsent(l2, l -> new byte[13][]);
        BitSet bitSet3 = this.g.computeIfAbsent(l2, l -> new BitSet());
        boolean bl = false;
        int n5 = 0;
        int n6 = bitSet.nextSetBit(0);
        while (n6 >= 0) {
            byte[] byArray2 = n5 < list.size() ? list.get(n5) : null;
            ++n5;
            n4 = n3 + n6;
            if (n4 >= -4 && n4 <= 8 && byArray2 != null && byArray2.length == 2048) {
                int n7 = n4 - -4;
                bitSet3.set(n7, ServerLightCache.Q(byArray2));
                if (!Arrays.equals(byArray[n7], byArray2)) {
                    byArray[n7] = (byte[])byArray2.clone();
                    bl = true;
                }
            }
            n6 = bitSet.nextSetBit(n6 + 1);
        }
        n6 = bitSet2.nextSetBit(0);
        while (n6 >= 0) {
            int n8 = n3 + n6;
            if (n8 >= -4 && n8 <= 8) {
                n4 = n8 - -4;
                bitSet3.clear(n4);
                if (byArray[n4] == null || !Arrays.equals(byArray[n4], u)) {
                    byArray[n4] = u;
                    bl = true;
                }
            }
            n6 = bitSet2.nextSetBit(n6 + 1);
        }
        if (bl) {
            this.U.add(l2);
        }
    }

    private static boolean Q(byte[] byArray) {
        for (byte by : byArray) {
            if (!ServerLightCache.l(by & 0xF) && !ServerLightCache.l((by & 0xFF) >> 4)) continue;
            return true;
        }
        return false;
    }

    private static boolean l(int n) {
        return n >= 3 && n <= 5;
    }

    public boolean hasSection(int n, int n2, int n3) {
        BitSet bitSet = this.g.get(ChunkPos.toLong((int)n, (int)n3));
        return bitSet != null && n2 >= -4 && n2 <= 8 && bitSet.get(n2 - -4);
    }

    public int light(int n, int n2, int n3) {
        byte[][] byArray = this.I.get(ChunkPos.toLong((int)(n >> 4), (int)(n3 >> 4)));
        int n4 = n2 >> 4;
        if (byArray == null || n4 < -4 || n4 > 8 || byArray[n4 - -4] == null) {
            return -1;
        }
        int n5 = (n2 & 0xF) << 8 | (n3 & 0xF) << 4 | n & 0xF;
        int n6 = byArray[n4 - -4][n5 >> 1] & 0xFF;
        return n6 >> (n5 & 1) * 4 & 0xF;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.ChunkPos
 *  net.minecraft.util.math.BlockPos
 */
package com.blacklist.finding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.LongPredicate;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos;

public final class UndergroundActivity {
    public static final int CHUNKS = 625;
    public static final int PENDING = 4096;
    private static final byte[] Y = new byte[2048];
    private final LinkedHashMap<Long, byte[][]> d = new LinkedHashMap();
    private final LinkedHashMap<Long, Change> I = new LinkedHashMap();

    public void clear() {
        this.d.clear();
        this.I.clear();
    }

    public int tracked() {
        return this.d.size();
    }

    public int pending() {
        return this.I.size();
    }

    public boolean contains(long l) {
        return this.d.containsKey(l);
    }

    public void unload(long l) {
        this.d.remove(l);
        this.I.values().removeIf(change -> ChunkPos.toLong((int)(change.pos().getX() >> 4), (int)(change.pos().getZ() >> 4)) == l);
    }

    public void prune(LongPredicate longPredicate) {
        this.d.keySet().removeIf(l -> !longPredicate.test((long)l));
        this.I.values().removeIf(change -> !longPredicate.test(ChunkPos.toLong((int)(change.pos().getX() >> 4), (int)(change.pos().getZ() >> 4))));
    }

    public void ingest(int n, int n2, int n3, BitSet bitSet, BitSet bitSet2, List<byte[]> list, boolean bl) {
        long l2 = ChunkPos.toLong((int)n, (int)n2);
        if (bl) {
            this.unload(l2);
        }
        byte[][] byArray = this.d.computeIfAbsent(l2, l -> new byte[4][]);
        while (this.d.size() > 625) {
            this.unload(this.d.keySet().iterator().next());
        }
        int n4 = 0;
        int n5 = bitSet.nextSetBit(0);
        while (n5 >= 0) {
            byte[] byArray2 = n4 < list.size() ? list.get(n4) : null;
            ++n4;
            int n6 = n3 + n5;
            if (n6 >= -4 && n6 < 0 && byArray2 != null && byArray2.length == 2048) {
                this.U(byArray, n, n2, n6, byArray2, !bl);
            }
            n5 = bitSet.nextSetBit(n5 + 1);
        }
        n5 = bitSet2.nextSetBit(0);
        while (n5 >= 0) {
            int n7 = n3 + n5;
            if (n7 >= -4 && n7 < 0) {
                this.U(byArray, n, n2, n7, Y, !bl);
            }
            n5 = bitSet2.nextSetBit(n5 + 1);
        }
    }

    private void U(byte[][] byArray, int n, int n2, int n3, byte[] byArray2, boolean bl) {
        byte[] byArray3 = byArray[n3 + 4];
        if (bl && byArray3 != null && !Arrays.equals(byArray3, byArray2)) {
            for (int i = 0; i < 4096; ++i) {
                int n4 = (i & 1) * 4;
                int n5 = byArray3[i >> 1] >> n4 & 0xF;
                int n6 = byArray2[i >> 1] >> n4 & 0xF;
                if (n5 == n6) continue;
                BlockPos blockPos = new BlockPos((n << 4) + (i & 0xF), (n3 << 4) + (i >> 8), (n2 << 4) + (i >> 4 & 0xF));
                this.I.put(blockPos.asLong(), new Change(blockPos, n5, n6));
                if (this.I.size() <= 4096) continue;
                this.I.remove(this.I.keySet().iterator().next());
            }
        }
        byArray[n3 + 4] = byArray2 == Y ? Y : (byte[])byArray2.clone();
    }

    public List<Change> drain(int n) {
        ArrayList<Change> arrayList = new ArrayList<Change>();
        Iterator<Change> iterator = this.I.values().iterator();
        while (arrayList.size() < n && iterator.hasNext()) {
            arrayList.add(iterator.next());
            iterator.remove();
        }
        return List.copyOf(arrayList);
    }

    public record Change(BlockPos pos, int before, int after) {
    }
}


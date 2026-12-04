/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 */
package com.blacklist.render.block;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.util.math.BlockPos;

public final class PlacementHighlightMotion {
    public static final int MAX_BOXES = 4;
    public static final double REVEAL = 0.06;
    public static final double HOLD = 0.06;
    public static final double FADE = 0.18;
    public static final double SETTLE = 0.15;
    private final int z;
    private final List<Entry> e;
    private double P = Double.NaN;

    public PlacementHighlightMotion() {
        this(4);
    }

    public PlacementHighlightMotion(int n) {
        this.z = Math.max(1, n);
        this.e = new ArrayList<Entry>(this.z);
    }

    public int maxBoxes() {
        return this.z;
    }

    public void clear() {
        this.e.clear();
        this.P = Double.NaN;
    }

    public List<Sample> update(BlockPos blockPos, double d) {
        return this.update(blockPos, d, 0.06, 0.18);
    }

    public List<Sample> update(BlockPos blockPos, double d, double d2, double d3) {
        return this.update(blockPos == null ? List.of() : List.of(blockPos), d, d2, d3, 1.0);
    }

    public List<Sample> update(Collection<BlockPos> collection, double d, double d2, double d3, double d4) {
        d2 = Math.clamp(d2, 0.0, 3.0);
        d3 = Math.clamp(d3, 0.01, 2.0);
        d4 = Math.clamp(d4, 0.0, 1.0);
        double d5 = d2 + d3;
        if (d < this.P || d - this.P > 1.0) {
            this.clear();
        }
        this.P = d;
        this.e.removeIf(entry -> d - entry.seen >= d5);
        ArrayList<Entry> arrayList = new ArrayList<Entry>(this.e.size());
        for (Entry object : this.e) {
            if (!object.current) continue;
            arrayList.add(object);
        }
        for (Entry entry2 : this.e) {
            entry2.current = false;
        }
        for (BlockPos blockPos : collection) {
            if (blockPos == null) continue;
            Entry entry3 = this.e.stream().filter(entry -> entry.pos.equals((Object)blockPos)).findFirst().orElse(null);
            if (entry3 == null) {
                if (this.e.size() >= this.z) {
                    this.e.removeFirst();
                }
                entry3 = new Entry(blockPos, d);
                this.e.add(entry3);
            } else {
                if (!entry3.current && !arrayList.contains(entry3)) {
                    entry3.alphaFrom = PlacementHighlightMotion.K(entry3, d, d2, d3, d4);
                    entry3.appeared = d;
                }
                entry3.seen = d;
                this.e.remove(entry3);
                this.e.add(entry3);
            }
            entry3.current = true;
        }
        ArrayList arrayList2 = new ArrayList(this.e.size());
        for (Entry entry3 : this.e) {
            double d6 = PlacementHighlightMotion.K(entry3, d, d2, d3, d4);
            if (!(d6 > 0.001)) continue;
            arrayList2.add(new Sample(entry3.pos, d6));
        }
        return List.copyOf(arrayList2);
    }

    private static double K(Entry entry, double d, double d2, double d3, double d4) {
        double d5 = d - entry.seen;
        double d6 = d4 + (1.0 - d4) * (1.0 - PlacementHighlightMotion.P(d5 / 0.15));
        return (entry.alphaFrom + (1.0 - entry.alphaFrom) * PlacementHighlightMotion.P((d - entry.appeared) / 0.06)) * d6 * (1.0 - PlacementHighlightMotion.P((d5 - d2) / d3));
    }

    private static double P(double d) {
        d = Math.clamp(d, 0.0, 1.0);
        return d * d * (3.0 - 2.0 * d);
    }

    private static final class Entry {
        final BlockPos pos;
        double appeared;
        double alphaFrom;
        double seen;
        boolean current;

        Entry(BlockPos blockPos, double d) {
            this.pos = blockPos.toImmutable();
            this.appeared = this.seen = d;
        }
    }

    public record Sample(BlockPos pos, double alpha) {
    }
}


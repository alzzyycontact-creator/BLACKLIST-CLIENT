/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.LongIterator
 *  it.unimi.dsi.fastutil.longs.LongSet
 *  net.minecraft.util.math.ChunkPos
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.ChunkSectionPos
 *  net.minecraft.server.network.ChunkFilter
 */
package com.blacklist.control;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.function.LongConsumer;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.server.network.ChunkFilter;

public final class FreecamVisibility {
    public static void visitRoots(LongSet longSet, BlockPos blockPos, int n, int n2, int n3, LongConsumer longConsumer) {
        int n4 = ChunkSectionPos.getSectionCoord((int)blockPos.getX());
        int n5 = ChunkSectionPos.getSectionCoord((int)blockPos.getZ());
        int n6 = Math.clamp((long)ChunkSectionPos.getSectionCoord((int)blockPos.getY()), n2, n3);
        LongIterator longIterator = longSet.iterator();
        while (longIterator.hasNext()) {
            int n7;
            long l = longIterator.nextLong();
            int n8 = ChunkPos.getPackedX((long)l);
            if (!ChunkFilter.isWithinDistanceExcludingEdge((int)n4, (int)n5, (int)n, (int)n8, (int)(n7 = ChunkPos.getPackedZ((long)l)))) continue;
            longConsumer.accept(ChunkSectionPos.asLong((int)n8, (int)n6, (int)n7));
        }
    }

    private FreecamVisibility() {
    }
}


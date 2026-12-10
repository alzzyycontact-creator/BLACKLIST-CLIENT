/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.BlockState
 *  net.minecraft.world.chunk.WorldChunk
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import com.blacklist.loader.ChunkSurvey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.world.ClientWorld;

public interface BaseSurvey
extends ChunkSurvey {
    public void observeChunk(Host var1, ClientWorld var2, WorldChunk var3);

    public void observeServerUpdate(Host var1, ClientWorld var2, BlockPos var3, BlockState var4);

    public void diagnosticChanged(Host var1);

    public boolean diagnosticPaused();

    public int diagnosticObservations();

    public static interface Host
    extends ChunkSurvey.Host {
        public String detection();

        public int minimumStorage();

        public int minimumUtilities();

        public int minimumEnderChests();

        public int minimumScanY();

        public int maximumScanY();

        public boolean terrainClues();

        public boolean honeyClues();

        public boolean baseBoxes();

        public String baseStyle();

        public boolean visibilityDiagnostic();

        /**
         * Whether the chunk percentage readout is on.
         *
         * <p>The owner wanted the percentage inside Base Finding rather than as a
         * module of its own, so these three travel with the rest of the host settings.
         */
        public boolean percentScore();

        /** Lowest chunk score that still draws, as a percentage. */
        public int minimumPercent();

        /** Chunk score that counts as a found base, as a percentage. */
        public int alertPercent();
    }
}


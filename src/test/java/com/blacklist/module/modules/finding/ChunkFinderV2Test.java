package com.blacklist.module.modules.finding;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChunkFinderV2Test {
    @Test void mergesConnectedChunksAndKeepsDistantZones() {
        Set<Long> input = Set.of(ChunkClusters.pack(0, 0), ChunkClusters.pack(2, 0),
                ChunkClusters.pack(4, 0), ChunkClusters.pack(-20, -20));
        assertEquals(Set.of(ChunkClusters.pack(2, 0), ChunkClusters.pack(-20, -20)), ChunkClusters.merge(input, 2));
        assertEquals(4, input.size());
        assertTrue(ChunkClusters.merge(Set.of(), 4).isEmpty());
    }

    @Test void mergeIsIdentityForIsolatedChunks() {
        Set<Long> input = Set.of(ChunkClusters.pack(5, 9), ChunkClusters.pack(-3, 12));
        assertEquals(input, ChunkClusters.merge(input, 1));
    }

    @Test void mergeClustersDiagonalNeighboursWithinRadius() {
        // Radius 1 covers diagonals; the cluster centroid is truncated to the middle chunk.
        Set<Long> input = Set.of(ChunkClusters.pack(0, 0), ChunkClusters.pack(1, 1), ChunkClusters.pack(2, 2));
        assertEquals(Set.of(ChunkClusters.pack(1, 1)), ChunkClusters.merge(input, 1));
    }

    @Test void mergeDoesNotChainBeyondRadius() {
        Set<Long> input = Set.of(ChunkClusters.pack(0, 0), ChunkClusters.pack(2, 0), ChunkClusters.pack(4, 0));
        assertEquals(Set.of(ChunkClusters.pack(0, 0), ChunkClusters.pack(2, 0), ChunkClusters.pack(4, 0)),
                ChunkClusters.merge(input, 1));
    }

    @Test void packedCoordinatesSurviveNegativeValues() {
        long key = ChunkClusters.pack(-1234, 5678);
        assertEquals(-1234, ChunkClusters.x(key));
        assertEquals(5678, ChunkClusters.z(key));
    }
}

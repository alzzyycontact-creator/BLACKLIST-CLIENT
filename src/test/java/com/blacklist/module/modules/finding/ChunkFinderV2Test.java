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
}

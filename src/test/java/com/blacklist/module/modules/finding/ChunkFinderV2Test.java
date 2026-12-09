package com.blacklist.module.modules.finding;

import java.util.Set;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChunkFinderV2Test {
    @Test void mergesConnectedChunksAndKeepsDistantZones() {
        Set<Long> input = Set.of(ChunkPos.toLong(0, 0), ChunkPos.toLong(2, 0),
                ChunkPos.toLong(4, 0), ChunkPos.toLong(-20, -20));
        assertEquals(Set.of(ChunkPos.toLong(2, 0), ChunkPos.toLong(-20, -20)), ChunkFinderV2.merge(input, 2));
        assertEquals(4, input.size());
        assertTrue(ChunkFinderV2.merge(Set.of(), 4).isEmpty());
    }
}

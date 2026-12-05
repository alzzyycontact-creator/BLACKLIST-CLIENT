package com.blacklist.finding;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SoundClustersTest {
    @Test void requiresSustainedEvidenceAndExpires() {
        SoundClusters c = new SoundClusters();
        c.add("minecraft:entity.player.levelup", 1, 2, 3, 1000);
        assertTrue(c.recent(1000).isEmpty());
        for (int i = 0; i < 6; i++) c.add(i % 2 == 0 ? "minecraft:block.piston.extend" : "minecraft:entity.item.pickup", 1+i*.1, 2, 3, 1000+i*1000);
        assertEquals(1, c.candidates(6000).size());
        assertEquals(2, c.candidates(6000).getFirst().kinds());
        assertTrue(c.candidates(40000).isEmpty());
    }
    @Test void oneShortBurstIsNotAConfirmedArea() {
        SoundClusters c = new SoundClusters();
        for (int i = 0; i < 20; i++) c.add("minecraft:block.piston.extend", -1, 2, -1, 1000+i);
        assertTrue(c.candidates(1100).isEmpty());
    }
}

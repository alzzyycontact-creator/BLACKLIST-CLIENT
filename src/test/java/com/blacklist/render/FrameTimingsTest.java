package com.blacklist.render;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FrameTimingsTest {
    @Test void noInventedFpsBeforeFrames() {
        assertEquals(0, new FrameTimings().snapshot().frames());
    }
    @Test void measuresIntervalsAndPercentile() {
        var t = new FrameTimings();
        t.frame(1);
        for (int i = 1; i <= 100; i++) t.frame(1 + i * 10_000_000L);
        assertEquals(100, t.snapshot().frames());
        assertEquals(10, t.snapshot().meanMs(), .0001);
        assertEquals(10, t.snapshot().p95Ms(), .0001);
        assertEquals(100, t.snapshot().fps(), .0001);
    }
    @Test void boundedWindowAndReset() {
        var t = new FrameTimings();
        for (int i = 0; i <= 300; i++) t.frame(1 + i * 20_000_000L);
        assertEquals(240, t.snapshot().frames());
        t.reset();
        assertEquals(0, t.snapshot().frames());
    }
    @Test void pauseDoesNotPoisonMeasurement() {
        var t = new FrameTimings();
        t.frame(1); t.frame(10_000_001); t.frame(2_010_000_001L); t.frame(2_020_000_001L);
        assertEquals(2, t.snapshot().frames());
        assertEquals(10, t.snapshot().meanMs(), .0001);
    }
    @Test void p95UsesSlowTail() {
        var t = new FrameTimings(); long now = 1; t.frame(now);
        for (int i = 0; i < 100; i++) { now += (i < 94 ? 10 : 40) * 1_000_000L; t.frame(now); }
        assertEquals(40, t.snapshot().p95Ms(), .0001);
    }
}

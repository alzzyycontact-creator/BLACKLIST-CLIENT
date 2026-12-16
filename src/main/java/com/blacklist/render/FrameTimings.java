package com.blacklist.render;

import java.util.Arrays;
import java.util.Locale;

/** Rolling render-frame intervals, not GPU timings or a synthetic benchmark. */
public final class FrameTimings {
    private final double[] samples = new double[240];
    private int size, cursor;
    private long previous;

    public void reset() { size = cursor = 0; previous = 0; }

    public void frame(long now) {
        if (previous != 0 && now > previous) {
            double ms = (now - previous) / 1_000_000.0;
            // A pause, minimization or debugger stop must not poison the window.
            if (ms <= 1000) { samples[cursor] = ms; cursor = (cursor + 1) % samples.length; size = Math.min(size + 1, samples.length); }
        }
        previous = now;
    }

    public record Snapshot(int frames, double meanMs, double p95Ms, double fps) {
        public String label() {
            return frames == 0 ? "Collecting frame intervals…" : String.format(Locale.ROOT,
                    "%.0f FPS · %.2f ms avg · %.2f ms p95 · %d frames", fps, meanMs, p95Ms, frames);
        }
    }

    public Snapshot snapshot() {
        if (size == 0) return new Snapshot(0, 0, 0, 0);
        double[] sorted = Arrays.copyOf(samples, size);
        Arrays.sort(sorted);
        double mean = Arrays.stream(sorted).average().orElse(0);
        return new Snapshot(size, mean, sorted[(int)Math.ceil(size * .95) - 1], mean > 0 ? 1000 / mean : 0);
    }
}

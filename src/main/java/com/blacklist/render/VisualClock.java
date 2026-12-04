/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

public final class VisualClock {
    private static long j;
    private static double K;
    private static double N;
    private static float W;

    public static void tick() {
        ++j;
    }

    public static void frame(float f) {
        W = Math.clamp(f, 0.0f, 1.0f);
        double d = (double)((float)j + W) * 0.05;
        N = Math.clamp(d - K, 0.0, 0.1);
        K = d;
    }

    public static double time() {
        return K;
    }

    public static double delta() {
        return N;
    }

    public static float partial() {
        return W;
    }

    public static double tickTime() {
        return (double)j * 0.05;
    }

    private VisualClock() {
    }
}


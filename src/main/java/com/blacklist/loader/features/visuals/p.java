/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.FpsDisplay
 */
package com.blacklist.loader.features.visuals;

import com.blacklist.loader.FpsDisplay;
import java.util.concurrent.ThreadLocalRandom;

public final class p
implements FpsDisplay {
    private static final long w = 1000L;
    private static final int J = 99999;
    private int o = -1;
    private long L;
    private double f;

    public static FpsDisplay A() {
        return new p();
    }

    public int shown(int n2, String string, double d2, double d3, double d4, double d5) {
        long l5 = System.currentTimeMillis();
        if (n2 != this.o || l5 - this.L >= 1000L) {
            this.o = n2;
            this.L = l5;
            this.f = ThreadLocalRandom.current().nextDouble(-1.0, 1.0);
        }
        return p.X(string, n2, d2, d3, d4, d5 / 100.0 * this.f);
    }

    public static int X(String string, int n2, double d2, double d3, double d4, double d5) {
        double d6 = switch (string) {
            case "Add" -> (double)n2 + d3;
            case "Fixed" -> d4;
            default -> (double)n2 * d2;
        };
        return Math.clamp(Math.round(d6 * (1.0 + d5)), 1, 99999);
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.uhc;

import java.lang.Math;
import java.lang.Object;

public final class BowAim {
    public static final double FULL_SPEED = 3.0;
    public static final double CROSSBOW_SPEED = 3.15;

    private BowAim() {
    }

    public static double[] solve(double h, double dy, double speed) {
        double lo = -0.7;
        double hi = 0.8;
        double ticks = h / speed;
        for (int i = 0; i < 30; ++i) {
            double mid = (lo + hi) / 2.0;
            double[] r = BowAim.simulate(mid, h, speed);
            ticks = r[1];
            if (r[0] < dy) {
                lo = mid;
                continue;
            }
            hi = mid;
        }
        return new double[]{-Math.toDegrees((double)((lo + hi) / 2.0)), ticks};
    }

    private static double[] simulate(double angle, double h, double speed) {
        double x = 0.0;
        double y = 0.0;
        double vx = speed * Math.cos((double)angle);
        double vy = speed * Math.sin((double)angle);
        for (int t = 1; t < 200; ++t) {
            double nx = x + vx;
            double ny = y + vy;
            if (nx >= h) {
                double f = (h - x) / (nx - x);
                return new double[]{y + (ny - y) * f, (double)(t - 1) + f};
            }
            x = nx;
            y = ny;
            vx *= 0.99;
            vy = vy * 0.99 - 0.05;
        }
        return new double[]{-1.0E9, 200.0};
    }
}

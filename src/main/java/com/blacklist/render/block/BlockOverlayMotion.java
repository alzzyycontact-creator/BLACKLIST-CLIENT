/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Box
 */
package com.blacklist.render.block;

import net.minecraft.util.math.Box;

public final class BlockOverlayMotion {
    private Box W;
    private Box J;
    private double y;
    private double c;
    private double b;
    private double p;
    private double T;

    public void clear() {
        this.J = null;
        this.W = null;
        this.p = 0.0;
        this.b = 0.0;
    }

    public Sample sample(double d) {
        if (this.J == null) {
            return new Sample(null, 0.0);
        }
        double d2 = BlockOverlayMotion.L(this.c <= 0.0 ? 1.0 : (d - this.y) / this.c);
        double d3 = BlockOverlayMotion.L((d - this.T) / 0.1);
        return new Sample(new Box(BlockOverlayMotion.y(this.W.minX, this.J.minX, d2), BlockOverlayMotion.y(this.W.minY, this.J.minY, d2), BlockOverlayMotion.y(this.W.minZ, this.J.minZ, d2), BlockOverlayMotion.y(this.W.maxX, this.J.maxX, d2), BlockOverlayMotion.y(this.W.maxY, this.J.maxY, d2), BlockOverlayMotion.y(this.W.maxZ, this.J.maxZ, d2)), BlockOverlayMotion.y(this.b, this.p, d3));
    }

    public Sample update(Box box, double d, double d2) {
        double d3;
        Sample sample = this.sample(d);
        if (box != null && !box.equals((Object)this.J)) {
            boolean bl = sample.bounds == null || sample.alpha < 0.001 || box.getCenter().distanceTo(sample.bounds.getCenter()) > 8.0;
            this.W = bl ? box : sample.bounds;
            this.J = box;
            this.y = d;
            this.c = Math.max(0.0, d2);
            if (bl) {
                this.b = 0.0;
                this.p = 1.0;
                this.T = d;
            }
        }
        double d4 = d3 = box == null ? 0.0 : 1.0;
        if (d3 != this.p) {
            this.b = sample.alpha;
            this.p = d3;
            this.T = d;
        }
        return this.sample(d);
    }

    private static double L(double d) {
        d = Math.clamp(d, 0.0, 1.0);
        return 1.0 - Math.pow(1.0 - d, 3.0);
    }

    private static double y(double d, double d2, double d3) {
        return d + (d2 - d) * d3;
    }

    public record Sample(Box bounds, double alpha) {
    }
}


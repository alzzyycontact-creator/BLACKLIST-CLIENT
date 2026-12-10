/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public final class HudPlacement {
    public static Bounds handle(Bounds bounds, int n, int n2) {
        return new Bounds(HudPlacement.clamp(bounds.x() + bounds.width() - 4, 8, n), HudPlacement.clamp(bounds.y() + bounds.height() - 4, 8, n2), Math.min(8, n), Math.min(8, n2));
    }

    public static int clamp(int n, int n2, int n3) {
        return Math.clamp((long)n, 0, Math.max(0, n3 - n2));
    }

    public static Axis axis(int n, int n2, int n3, boolean bl, boolean bl2, int n4) {
        int n5 = Math.max(0, n3 - n2);
        int n6 = HudPlacement.clamp(n, n2, n3);
        if (bl) {
            int n7;
            int[] nArray = new int[]{0, n5 / 2, n5};
            int[] nArray2 = new int[]{0, n3 / 2, n3};
            for (n7 = 0; n7 < nArray.length; ++n7) {
                if (n4 != nArray2[n7] || Math.abs(n - nArray[n7]) > 7) continue;
                return new Axis(nArray[n7], nArray2[n7]);
            }
            n7 = -1;
            int n8 = 5;
            for (int i = 0; i < nArray.length; ++i) {
                int n9 = Math.abs(n - nArray[i]);
                if (n9 >= n8) continue;
                n7 = i;
                n8 = n9;
            }
            if (n7 >= 0) {
                return new Axis(nArray[n7], nArray2[n7]);
            }
        }
        if (bl2) {
            n6 = HudPlacement.clamp(HudPlacement.gridSnap(n6, n3, 8), n2, n3);
        }
        return new Axis(n6, -1);
    }

    public static int gridOrigin(int n, int n2) {
        return Math.floorMod(n / 2, n2);
    }

    public static int gridSnap(int n, int n2, int n3) {
        int n4 = n2 / 2;
        return n4 + Math.round((float)(n - n4) / (float)n3) * n3;
    }

    public static Bounds label(Bounds bounds, int n, int n2, int n3, int n4, List<Bounds> list) {
        Bounds[] boundsArray;
        int n5 = Math.min(n, Math.max(1, n3 - 4));
        int n6 = HudPlacement.clamp(bounds.x, n5, n3);
        for (Bounds bounds2 : boundsArray = new Bounds[]{new Bounds(n6, bounds.y - n2 - 3, n5, n2), new Bounds(n6, bounds.y + bounds.height + 3, n5, n2), new Bounds(bounds.x + bounds.width + 3, HudPlacement.clamp(bounds.y, n2, n4), n5, n2), new Bounds(bounds.x - n5 - 3, HudPlacement.clamp(bounds.y, n2, n4), n5, n2)}) {
            if (bounds2.x < 0 || bounds2.y < 0 || bounds2.x + bounds2.width > n3 || bounds2.y + bounds2.height > n4 || bounds2.intersects(bounds)) continue;
            if (!list.stream().noneMatch(bounds2::intersects)) continue;
            return bounds2;
        }
        return null;
    }

    public static double guiCoordinate(double d, double d2, int n) {
        return d * (double)n / Math.max(1.0, d2);
    }

    public static <T> T topmost(List<T> list, Predicate<T> predicate, Function<T, Bounds> function, double d, double d2) {
        for (int i = list.size() - 1; i >= 0; --i) {
            T t = list.get(i);
            if (!predicate.test(t) || !function.apply(t).contains(d, d2, 12)) continue;
            return t;
        }
        return null;
    }

    public static boolean previewEligible(boolean bl, boolean bl2, boolean bl3) {
        return bl || bl2 || bl3;
    }

    private HudPlacement() {
    }

    public record Bounds(int x, int y, int width, int height) {
        public boolean intersects(Bounds bounds) {
            return this.x < bounds.x + bounds.width && this.x + this.width > bounds.x && this.y < bounds.y + bounds.height && this.y + this.height > bounds.y;
        }

        public boolean contains(double d, double d2, int n) {
            int n2 = Math.max(this.width, n);
            int n3 = Math.max(this.height, n);
            return d >= (double)this.x - (double)(n2 - this.width) / 2.0 && d < (double)(this.x + this.width) + (double)(n2 - this.width) / 2.0 && d2 >= (double)this.y - (double)(n3 - this.height) / 2.0 && d2 < (double)(this.y + this.height) + (double)(n3 - this.height) / 2.0;
        }
    }

    public record Axis(int position, int guide) {
    }

    public record Resize(Bounds bounds, double mouseX, double mouseY, double initialScale) {
        public double scale(double d, double d2) {
            double d3 = Math.max(1, this.bounds.width());
            double d4 = Math.max(1, this.bounds.height());
            double d5 = 1.0 + ((d - this.mouseX) * d3 + (d2 - this.mouseY) * d4) / (d3 * d3 + d4 * d4);
            return Math.clamp(this.initialScale * d5, 0.2, 4.0);
        }
    }

    public record Grab(double x, double y) {
        public Placement move(double d, double d2, Bounds bounds, int n, int n2, boolean bl, boolean bl2, boolean bl3, int n3, int n4) {
            Axis axis = HudPlacement.axis((int)Math.round(d - this.x), bounds.width, n, bl && !bl3, bl2 && !bl3, n3);
            Axis axis2 = HudPlacement.axis((int)Math.round(d2 - this.y), bounds.height, n2, bl && !bl3, bl2 && !bl3, n4);
            return new Placement(axis.position, axis2.position, axis.guide, axis2.guide);
        }
    }

    public record Placement(int x, int y, int guideX, int guideY) {
    }
}


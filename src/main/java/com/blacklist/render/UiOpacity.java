/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;

public final class UiOpacity
implements AutoCloseable {
    private static final ThreadLocal<Double> G = ThreadLocal.withInitial(() -> 1.0);
    private final double b = G.get();
    private boolean a;

    private UiOpacity(double d) {
        G.set(this.b * Math.clamp(d, 0.0, 1.0));
    }

    public static UiOpacity push(double d) {
        return new UiOpacity(d);
    }

    public static int color(int n) {
        return ColorUtil.fade(n, G.get());
    }

    public static double current() {
        return G.get();
    }

    @Override
    public void close() {
        if (!this.a) {
            G.set(this.b);
            this.a = true;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

public interface BrightnessEffect
extends AutoCloseable {
    public void update(Host var1, String var2);

    @Override
    public void close();

    public static interface Host {
        public boolean inWorld();

        // Legacy streamed effect implementations still invoke these methods.
        // Gamma is now applied in the lightmap only, never the saved option.
        default double gamma() { return 1.0; }
        default void gamma(double value) { }

        public void nightVision(boolean var1);
    }
}


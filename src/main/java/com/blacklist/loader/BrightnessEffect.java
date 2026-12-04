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

        public double gamma();

        public void gamma(double var1);

        public void nightVision(boolean var1);
    }
}


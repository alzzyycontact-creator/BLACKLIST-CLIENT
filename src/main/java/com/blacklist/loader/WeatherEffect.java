/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

@FunctionalInterface
public interface WeatherEffect
extends AutoCloseable {
    public boolean hidden();

    @Override
    default public void close() {
    }
}


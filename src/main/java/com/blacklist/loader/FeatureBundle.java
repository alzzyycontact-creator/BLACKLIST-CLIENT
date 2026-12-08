/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

@FunctionalInterface
public interface FeatureBundle
extends AutoCloseable {
    public <T extends AutoCloseable> T create(Class<T> var1);

    @Override
    default public void close() {
    }
}


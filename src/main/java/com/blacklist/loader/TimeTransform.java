/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

@FunctionalInterface
public interface TimeTransform
extends AutoCloseable {
    public long transform(long var1, long var3);

    @Override
    default public void close() {
    }
}


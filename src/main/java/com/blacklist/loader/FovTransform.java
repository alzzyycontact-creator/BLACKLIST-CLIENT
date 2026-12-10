/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

@FunctionalInterface
public interface FovTransform
extends AutoCloseable {
    public float transform(float var1, float var2);

    @Override
    default public void close() {
    }
}


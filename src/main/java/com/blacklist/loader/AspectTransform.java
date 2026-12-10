/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

@FunctionalInterface
public interface AspectTransform
extends AutoCloseable {
    public float factor(float var1);

    @Override
    default public void close() {
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

@FunctionalInterface
public interface ParticleGrouping
extends AutoCloseable {
    public String group(String var1);

    @Override
    default public void close() {
    }
}


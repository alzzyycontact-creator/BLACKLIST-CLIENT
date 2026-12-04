/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

public interface ModelSpin
extends AutoCloseable {
    public void start(float var1);

    public void tick(float var1, boolean var2);

    public float bodyYaw(float var1);

    @Override
    default public void close() {
    }
}


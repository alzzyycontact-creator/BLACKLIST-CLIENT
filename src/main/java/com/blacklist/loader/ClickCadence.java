/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

public interface ClickCadence
extends AutoCloseable {
    public boolean ready(boolean var1, long var2);

    public void completed(boolean var1, long var2, double var4, double var6);

    public boolean preferRight();

    public void clear(boolean var1);

    public void clear();

    public void reset();

    @Override
    default public void close() {
        this.clear();
    }
}


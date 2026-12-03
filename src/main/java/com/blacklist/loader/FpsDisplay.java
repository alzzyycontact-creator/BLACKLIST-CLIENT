/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

public interface FpsDisplay
extends AutoCloseable {
    public int shown(int var1, String var2, double var3, double var5, double var7, double var9);

    @Override
    default public void close() {
    }
}


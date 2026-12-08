/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

public interface MotionBlurPass
extends AutoCloseable {
    public void invalidate();

    public void render(String var1, float var2, String var3, float var4);

    @Override
    public void close();
}


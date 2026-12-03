/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

public interface ZoomMotion
extends AutoCloseable {
    public void reset(boolean var1);

    public void input(boolean var1, boolean var2, boolean var3, double var4, boolean var6);

    public boolean scroll(double var1);

    public double sample(long var1, double var3, boolean var5);

    public boolean active();

    public double factor();

    public double magnification();

    public float fieldOfView(float var1);

    @Override
    default public void close() {
    }
}


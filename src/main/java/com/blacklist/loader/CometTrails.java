/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.render.Render3D;

public interface CometTrails
extends AutoCloseable {
    public void clear();

    public void prepare(Comets var1, float var2);

    public boolean glowing();

    public void render(Render3D var1, boolean var2);

    @Override
    default public void close() {
        this.clear();
    }

    public record Comets(double size, double speed, double radius, double trail, double glow, boolean bloom, int head, int tail) {
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.render.Render3D;
import java.util.function.IntUnaryOperator;

public interface CrystalModels
extends AutoCloseable {
    public void clear();

    public void prepare(Look var1, IntUnaryOperator var2, float var3);

    public boolean replaces(int var1);

    public boolean glowing();

    public void render(Render3D var1, boolean var2);

    @Override
    default public void close() {
        this.clear();
    }

    public record Look(String model, boolean original, double opacity, double scale, boolean rings, boolean glow, double bounce, double spin, Boolean base) {
    }
}


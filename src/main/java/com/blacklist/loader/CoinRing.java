/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.render.BitcoinRenderer;
import com.blacklist.render.Render3D;
import java.util.List;

public interface CoinRing
extends AutoCloseable {
    public void clear();

    public void prepare(Ring var1, float var2);

    public boolean glowing();

    public void render(Render3D var1, boolean var2, double var3);

    @Override
    default public void close() {
        this.clear();
    }

    public record Ring(List<BitcoinRenderer.Coin> chosen, int count, double size, double radius, double orbit, boolean trail, boolean firstPerson) {
    }
}


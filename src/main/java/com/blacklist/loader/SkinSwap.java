/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.SkinTextures
 */
package com.blacklist.loader;

import java.nio.file.Path;
import java.util.concurrent.Executor;
import net.minecraft.entity.player.SkinTextures;

public interface SkinSwap
extends AutoCloseable {
    public String status();

    public void report(String var1);

    public boolean holdsTexture();

    public void forget(boolean var1);

    public void edited(String var1);

    public void chosen();

    public void tick(Choice var1);

    public void applySelection(Choice var1);

    public void release();

    public void restore();

    public SkinTextures replace(SkinTextures var1, Choice var2);

    @Override
    default public void close() {
        this.release();
    }

    public static interface Choice {
        public String skin();

        public String model();

        public String copyPlayer();

        public boolean loading();

        public Path folder();

        public Executor worker();
    }
}


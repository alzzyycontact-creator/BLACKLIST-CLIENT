/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Identifier
 */
package com.blacklist.loader;

import com.blacklist.mapart.Mapart;
import java.util.List;
import net.minecraft.util.Identifier;

public interface MapartFaces
extends AutoCloseable {
    public void sync(Host var1);

    public void reloadAll(Host var1, String var2);

    public void forget(int var1);

    public void remove(int var1);

    public void releaseAll();

    public Identifier texture(int var1);

    public int shownCount();

    public boolean shown(int var1);

    public boolean loading(int var1);

    public String problem(int var1);

    @Override
    default public void close() {
        this.releaseAll();
    }

    public static interface Host {
        public boolean runtimeActive();

        public String world();

        public List<Mapart> stored(String var1);

        public String style();

        public boolean dither();

        public void background(Runnable var1);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Formatting
 */
package com.blacklist.loader;

import com.blacklist.appearance.RankTag;
import java.util.List;
import java.util.function.Function;
import net.minecraft.util.Formatting;

public interface RankStyle
extends AutoCloseable {
    public RankTag build(Choice var1);

    public boolean onServer(String var1, String var2);

    public <T> List<T> placeInTab(List<T> var1, int var2, RankTag var3, Function<T, String> var4);

    public void clear();

    @Override
    default public void close() {
        this.clear();
    }

    public record Choice(String server, String hypixelRank, Formatting plusColor, boolean goldTag, String donutRank, Formatting symbolColor, String prefix, Formatting nameColor) {
    }
}


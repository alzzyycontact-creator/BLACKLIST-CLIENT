/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.text.Text
 */
package com.blacklist.loader;

import java.util.List;
import net.minecraft.text.Text;

@FunctionalInterface
public interface SidebarLines
extends AutoCloseable {
    public List<Text> lines(Rows var1);

    @Override
    default public void close() {
    }

    public record Rows(boolean money, String moneyAmount, boolean shards, String shardsAmount, boolean kills, String killsAmount, boolean deaths, String deathsAmount, boolean playtime, String playtimeAmount) {
    }
}


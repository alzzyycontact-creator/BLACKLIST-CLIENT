/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.m3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(value=EnvType.CLIENT)
public class t {
    private static final t p = new t();
    public boolean X;

    private t() {
    }

    public static t e() {
        return p;
    }

    public void o(int n2) {
        m3.c().W(n2);
    }

    public void j(int ... nArray) {
        m3.c().F(nArray);
    }

    public void v() {
        m3.c().U();
    }

    public boolean b() {
        return m3.c().t() != -1;
    }

    public int H() {
        return m3.c().t();
    }

    public String pendingLabel() {
        return m3.c().pendingLabel();
    }

    public void tick(MinecraftClient minecraftClient) {
        if (!this.X) {
            m3.c().U();
            return;
        }
        m3.c().tick(minecraftClient);
    }
}


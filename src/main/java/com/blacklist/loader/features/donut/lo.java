/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.mn;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(value=EnvType.CLIENT)
public class lo {
    private static final lo H = new lo();
    public boolean q;

    private lo() {
    }

    public static lo F() {
        return H;
    }

    public void V(int n2) {
        mn.g().W(n2);
    }

    public void g(int ... nArray) {
        mn.g().F(nArray);
    }

    public void m() {
        mn.g().U();
    }

    public boolean B() {
        return mn.g().t() != -1;
    }

    public int O() {
        return mn.g().t();
    }

    public String pendingLabel() {
        return mn.g().pendingLabel();
    }

    public void tick(MinecraftClient minecraftClient) {
        if (!this.q) {
            mn.g().U();
            if (mn.g().e()) {
                mn.g().tick(minecraftClient);
            }
            return;
        }
        mn.g().tick(minecraftClient);
    }
}


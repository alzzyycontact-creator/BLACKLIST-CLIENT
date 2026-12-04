/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.BlackjackForceRig
 *  com.blacklist.loader.CasinoRig
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.BlackjackForceRig;
import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.features.donut.lc;
import com.blacklist.loader.features.donut.ly;
import com.blacklist.loader.features.donut.mj;
import com.blacklist.loader.features.donut.mt;
import net.minecraft.client.MinecraftClient;

public final class m6
implements BlackjackForceRig {
    private final lc U = new lc();

    public CasinoRig engine() {
        return this.U;
    }

    public String handText(int n2) {
        return ly.P().handText(n2);
    }

    public int countTemplates() {
        return mt.z().countTemplates();
    }

    public void setHandCount(int n2) {
        ly.P().setHandCount(n2);
    }

    public void selectHand(int n2) {
        ly.P().selectHand(n2);
    }

    public int selectedHand() {
        return ly.P().selectedHand();
    }

    public String planText() {
        return ly.P().B();
    }

    public boolean hasImportedTemplates() {
        return mj.z().hasImportedTemplates();
    }

    public String importHotbar() {
        return mj.z().a(MinecraftClient.getInstance());
    }

    public boolean visibleScreen(MinecraftClient minecraftClient) {
        return mj.z().C(minecraftClient);
    }

    public void setForceOnlySide(String string) {
        ly.P().setForceOnlySide(string);
    }

    public void close() {
        this.U.close();
    }
}


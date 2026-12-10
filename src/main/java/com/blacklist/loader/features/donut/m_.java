/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.HeldMapRendererAccess
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.mt;
import com.blacklist.loader.features.donut.r;
import com.blacklist.rig.HeldMapRendererAccess;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;

final class m_ {
    private m_() {
    }

    private static r<ItemStack> G(HeldMapRendererAccess heldMapRendererAccess) {
        Object object = heldMapRendererAccess.blacklistRig$dealInput();
        if (object instanceof r) {
            r r10 = (r)object;
            return r10;
        }
        r<ItemStack> r11 = new r<ItemStack>();
        heldMapRendererAccess.blacklistRig$dealInput(r11);
        return r11;
    }

    static void b(HeldMapRendererAccess heldMapRendererAccess, mt mt2, ItemStack itemStack, int n2) {
        if (mt2.J() && mt2.H()) {
            m_.G(heldMapRendererAccess).B(mt2, mt2.I(), n2, itemStack.copy());
        }
    }

    static void F(HeldMapRendererAccess heldMapRendererAccess, mt mt2, ItemStack itemStack) {
        if (!(mt2.J() && mt2.H() && mt2.B())) {
            m_.G(heldMapRendererAccess).J();
        }
    }

    static void l(HeldMapRendererAccess heldMapRendererAccess, ItemStack itemStack) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.world == null) {
            return;
        }
        mt mt2 = mt.j();
        if (!mt2.J()) {
            return;
        }
        mt2.B(minecraftClient.player.getMainHandStack());
        r<ItemStack> r10 = m_.G(heldMapRendererAccess);
        r10.P(mt2, mt2.I(), minecraftClient.player.getInventory().getSelectedSlot(), mt2.H());
        r10.m(itemStack);
    }
}


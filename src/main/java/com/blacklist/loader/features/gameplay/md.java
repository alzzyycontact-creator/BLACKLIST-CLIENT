/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.ElytraControl
 *  com.blacklist.loader.ArmorSwap
 *  com.blacklist.loader.ArmorSwap$Host
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.ElytraControl;
import com.blacklist.loader.ArmorSwap;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;

public final class md
implements ArmorSwap {
    private int k = 0;

    public void reset() {
        this.k = 0;
    }

    public void tick(ArmorSwap.Host host) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.k > 0) {
            --this.k;
            return;
        }
        if (ElytraControl.armorHeld()) {
            return;
        }
        for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{EquipmentSlot.field_6169, EquipmentSlot.field_6174, EquipmentSlot.field_6172, EquipmentSlot.field_6166}) {
            int n2;
            if (equipmentSlot == EquipmentSlot.field_6174 && ElytraControl.chestHeld()) continue;
            int n3 = md.b(equipmentSlot);
            ItemStack itemStack = minecraftClient.player.getEquippedStack(equipmentSlot);
            int n4 = host.protection(itemStack, equipmentSlot);
            int n5 = -1;
            int n6 = n4;
            for (n2 = 0; n2 < 36; ++n2) {
                int n7;
                ItemStack itemStack2 = minecraftClient.player.getInventory().getStack(n2);
                if (!host.canEquip(itemStack2, equipmentSlot) || (n7 = host.protection(itemStack2, equipmentSlot)) <= n6) continue;
                n6 = n7;
                n5 = n2;
            }
            if (n5 == -1) continue;
            n2 = minecraftClient.player.currentScreenHandler.syncId;
            int n8 = n5 < 9 ? n5 + 36 : n5;
            minecraftClient.interactionManager.clickSlot(n2, n8, 0, SlotActionType.PICKUP, minecraftClient.player);
            minecraftClient.interactionManager.clickSlot(n2, n3, 0, SlotActionType.PICKUP, minecraftClient.player);
            if (!itemStack.isEmpty()) {
                minecraftClient.interactionManager.clickSlot(n2, n8, 0, SlotActionType.PICKUP, minecraftClient.player);
            }
            this.k = 3;
            return;
        }
    }

    private static int b(EquipmentSlot equipmentSlot) {
        return switch (equipmentSlot) {
            case field_6169 -> 5;
            case field_6174 -> 6;
            case field_6172 -> 7;
            case field_6166 -> 8;
            default -> -1;
        };
    }
}


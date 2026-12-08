/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 */
package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class InventoryCleaner
extends Module {
    private final BooleanSetting C = this.addSetting(new BooleanSetting("Dirt", "Drop dirt blocks", true));
    private final BooleanSetting F = this.addSetting(new BooleanSetting("Cobble", "Drop cobblestone", true));
    private final BooleanSetting H = this.addSetting(new BooleanSetting("Gravel", "Drop gravel", true));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Seeds", "Drop seeds", true));
    private final BooleanSetting v = this.addSetting(new BooleanSetting("Rotten Flesh", "Drop rotten flesh", true));
    private int n = 0;

    public InventoryCleaner() {
        super("InvCleaner", "Throws junk items out of your inventory", Category.PLAYER, -1);
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        if (InventoryCleaner.mc.currentScreen != null) {
            return;
        }
        if (this.n > 0) {
            --this.n;
            return;
        }
        for (int i = 0; i < 36; ++i) {
            ItemStack itemStack = InventoryCleaner.mc.player.getInventory().getStack(i);
            if (itemStack.isEmpty() || !this.q(itemStack)) continue;
            int n = i < 9 ? i + 36 : i;
            InventoryCleaner.mc.interactionManager.clickSlot(InventoryCleaner.mc.player.currentScreenHandler.syncId, n, 1, SlotActionType.THROW, (PlayerEntity)InventoryCleaner.mc.player);
            this.n = 3;
            return;
        }
    }

    private boolean q(ItemStack itemStack) {
        Item item = itemStack.getItem();
        if (((Boolean)this.C.getValue()).booleanValue() && (item == Items.DIRT || item == Items.COARSE_DIRT)) {
            return true;
        }
        if (((Boolean)this.F.getValue()).booleanValue() && item == Items.COBBLESTONE) {
            return true;
        }
        if (((Boolean)this.H.getValue()).booleanValue() && (item == Items.GRAVEL || item == Items.FLINT)) {
            return true;
        }
        if (((Boolean)this.M.getValue()).booleanValue() && (item == Items.WHEAT_SEEDS || item == Items.BEETROOT_SEEDS || item == Items.MELON_SEEDS || item == Items.PUMPKIN_SEEDS)) {
            return true;
        }
        return (Boolean)this.v.getValue() != false && item == Items.ROTTEN_FLESH;
    }
}


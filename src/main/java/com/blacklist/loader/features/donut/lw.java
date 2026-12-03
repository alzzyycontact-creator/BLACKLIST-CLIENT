/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.lj;
import com.blacklist.loader.features.donut.mp;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;

public class lw {
    private static final lw y = new lw();
    public Item k = Items.TNT;
    public Item N = Items.field_8407;
    public boolean a;
    public boolean S;
    private final lj n = new lj(true, true);
    private boolean t;
    private boolean L;

    public static lw n() {
        return y;
    }

    public void h() {
        this.S = true;
        this.n.G = 2;
    }

    public boolean u(MinecraftClient minecraftClient, BlockPos blockPos, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        int n2 = this.n.G = this.S ? 2 : 1;
        if (blockPos == null || minecraftClient == null) {
            return false;
        }
        try {
            this.n.p(minecraftClient, blockPos, generic3x3ContainerScreenHandler);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return false;
        }
        this.N = this.n.O(1).getItem();
        this.k = this.n.O(2).getItem();
        return true;
    }

    private boolean e(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        mp mp2 = mp.c();
        BlockPos blockPos = this.n.Z(0);
        return this.a && blockPos != null && minecraftClient != null && minecraftClient.player != null && generic3x3ContainerScreenHandler == minecraftClient.player.currentScreenHandler && generic3x3ContainerScreenHandler.syncId == mp2.A() && mp2.m(minecraftClient, blockPos).equals(mp2.d());
    }

    public void tick(MinecraftClient minecraftClient) {
        if (this.t) {
            return;
        }
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null) {
            if (this.L && minecraftClient != null) {
                this.n.w(minecraftClient);
            }
            this.L = false;
            return;
        }
        if (!this.a) {
            if (this.L) {
                this.n.w(minecraftClient);
            }
            this.L = false;
            return;
        }
        this.L = true;
        if (this.n.S()) {
            this.S = false;
        }
        this.n.G = this.S ? 2 : 1;
        this.n.i(minecraftClient);
        if (this.n.S()) {
            this.S = false;
        }
    }

    public ItemStack c(ItemStack itemStack) {
        return this.a && itemStack != null && !itemStack.isEmpty() ? this.n.i(itemStack) : itemStack;
    }

    public ItemStack N(ItemStack itemStack) {
        return this.c(itemStack);
    }

    public ItemStack Q(LivingEntity livingEntity, ItemStack itemStack) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient != null && livingEntity == minecraftClient.player ? this.c(itemStack) : itemStack;
    }

    public ItemStack s(ItemEntity itemEntity, ItemStack itemStack) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.a || itemEntity == null || minecraftClient == null || minecraftClient.world == null) {
            return itemStack;
        }
        ItemStack itemStack2 = this.n.x(minecraftClient, itemEntity);
        return itemStack2 == itemEntity.getStack() ? itemStack : itemStack2;
    }

    public ItemStack V(MinecraftClient minecraftClient, Slot slot) {
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler;
        block3: {
            block2: {
                ScreenHandler screenHandler;
                if (minecraftClient == null || minecraftClient.player == null || slot.inventory == minecraftClient.player.getInventory() || !((screenHandler = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler)) break block2;
                generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
                if (slot.getIndex() >= 0 && slot.getIndex() < 9 && this.e(minecraftClient, generic3x3ContainerScreenHandler)) break block3;
            }
            return null;
        }
        return this.n.H(minecraftClient, generic3x3ContainerScreenHandler, 0, slot.getIndex());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean K(MinecraftClient minecraftClient, int n2, int n3, int n4, SlotActionType slotActionType) {
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler;
        block20: {
            block19: {
                ScreenHandler screenHandler;
                if (this.t || minecraftClient == null || minecraftClient.player == null || minecraftClient.interactionManager == null || !((screenHandler = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler)) break block19;
                generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
                if (generic3x3ContainerScreenHandler.syncId == n2 && n3 >= 0 && n3 < generic3x3ContainerScreenHandler.slots.size() && this.e(minecraftClient, generic3x3ContainerScreenHandler)) break block20;
            }
            return false;
        }
        if (slotActionType == SlotActionType.QUICK_MOVE && generic3x3ContainerScreenHandler.getSlot((int)n3).inventory == minecraftClient.player.getInventory()) {
            int n5 = generic3x3ContainerScreenHandler.getSlot(n3).getIndex();
            int n6 = this.n.k(minecraftClient, n5);
            if (n6 < 0 || n6 >= 9) {
                return false;
            }
            if (!generic3x3ContainerScreenHandler.getCursorStack().isEmpty() || !generic3x3ContainerScreenHandler.getSlot(n6).getStack().isEmpty() || generic3x3ContainerScreenHandler.getSlot(n3).getStack().getCount() != 1) {
                return true;
            }
            this.n.C(generic3x3ContainerScreenHandler, n5);
            this.t = true;
            try {
                if (n5 < 9) {
                    minecraftClient.interactionManager.clickSlot(n2, n6, n5, SlotActionType.SWAP, minecraftClient.player);
                } else {
                    minecraftClient.interactionManager.clickSlot(n2, n3, 40, SlotActionType.SWAP, minecraftClient.player);
                    minecraftClient.interactionManager.clickSlot(n2, n6, 40, SlotActionType.SWAP, minecraftClient.player);
                    minecraftClient.interactionManager.clickSlot(n2, n3, 40, SlotActionType.SWAP, minecraftClient.player);
                }
            }
            finally {
                this.t = false;
            }
            this.n.i(minecraftClient);
            return true;
        }
        if (n3 >= 9) {
            return false;
        }
        int n7 = this.n.N(minecraftClient, generic3x3ContainerScreenHandler, 0, n3);
        if (n7 == n3) {
            return false;
        }
        this.t = true;
        try {
            minecraftClient.interactionManager.clickSlot(n2, n7, n4, slotActionType, minecraftClient.player);
        }
        finally {
            this.t = false;
        }
        return true;
    }
}


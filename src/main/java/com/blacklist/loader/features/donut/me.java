/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.mp;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.registry.Registry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.component.DataComponentTypes;

@Environment(value=EnvType.CLIENT)
public final class me {
    private static final int o = 3;
    private static final me y = new me();
    public boolean C;
    public boolean a;
    private boolean q;
    private boolean d;
    private long I;
    private int i = -1;
    private ItemStack P = ItemStack.EMPTY;

    private me() {
    }

    public static me z() {
        return y;
    }

    public void E() {
        this.C = !this.C;
    }

    public void setRigOn(boolean bl) {
        this.a = bl && !mp.c().x();
    }

    public void e() {
        this.setRigOn(!this.a);
    }

    public boolean v() {
        return this.q;
    }

    public void f() {
        this.q = true;
    }

    public void T() {
        this.q = false;
    }

    public boolean j() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.a || minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null || minecraftClient.interactionManager == null || minecraftClient.getNetworkHandler() == null) {
            return false;
        }
        int n2 = this.o();
        return n2 >= 0 && n2 < 9;
    }

    public boolean t() {
        if (!(this.C || this.a || this.d)) {
            return false;
        }
        int n2 = this.o();
        return n2 >= 0 && n2 < 9;
    }

    public void D(int n2) {
        this.i = n2;
    }

    public int q() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.player == null) {
            return 0;
        }
        if (this.t() && this.i >= 0 && this.i < 9) {
            return this.i;
        }
        return minecraftClient.player.getInventory().getSelectedSlot();
    }

    public int o() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.player == null) {
            return -1;
        }
        PlayerInventory playerInventory = minecraftClient.player.getInventory();
        for (int i2 = 0; i2 < playerInventory.size(); ++i2) {
            if (!me.d(playerInventory.getStack(i2))) continue;
            return i2;
        }
        return -1;
    }

    private static boolean d(ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.FISHING_ROD)) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.world == null) {
            return false;
        }
        Registry<Enchantment> registry = minecraftClient.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        Optional<Enchantment> optional = registry.getOptionalValue(Enchantments.LURE);
        if (optional.isEmpty()) {
            return false;
        }
        return EnchantmentHelper.getLevel(registry.getEntry(optional.get()), itemStack) >= 3;
    }

    private static boolean E(ItemStack itemStack) {
        return itemStack != null && !itemStack.isEmpty() && itemStack.isOf(Items.FISHING_ROD);
    }

    private static ItemStack c(ItemStack itemStack) {
        if (!me.E(itemStack)) {
            return itemStack;
        }
        ItemStack itemStack2 = itemStack.copy();
        itemStack2.remove(DataComponentTypes.ENCHANTMENTS);
        itemStack2.remove(DataComponentTypes.STORED_ENCHANTMENTS);
        itemStack2.remove(DataComponentTypes.ITEM_NAME);
        itemStack2.remove(DataComponentTypes.CUSTOM_NAME);
        itemStack2.remove(DataComponentTypes.LORE);
        return itemStack2;
    }

    public ItemStack t(int n2, ItemStack itemStack) {
        if (n2 < 0) {
            return itemStack;
        }
        if ((this.C || this.a || this.d) && n2 == this.o()) {
            if (!this.P.isEmpty()) {
                return this.P;
            }
            return ItemStack.EMPTY;
        }
        return itemStack;
    }

    public ItemStack O() {
        return this.P;
    }

    public void S() {
        this.P = ItemStack.EMPTY;
    }

    public void e(ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty()) {
            return;
        }
        if (this.P.isEmpty()) {
            this.P = itemStack.copy();
            return;
        }
        if (ItemStack.areEqual(this.P, itemStack)) {
            this.P.increment(itemStack.getCount());
            if (this.P.getCount() > this.P.getMaxCount()) {
                this.P.setCount(this.P.getMaxCount());
            }
            return;
        }
        this.P = itemStack.copy();
    }

    public ItemStack y(int n2, ItemStack itemStack) {
        if (!this.C && !this.a) {
            return itemStack;
        }
        return me.c(itemStack);
    }

    public boolean P() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.player == null) {
            return false;
        }
        if (minecraftClient.player.getInventory().getSelectedSlot() == this.o()) {
            return false;
        }
        return me.E(minecraftClient.player.getMainHandStack());
    }

    public void tick(MinecraftClient minecraftClient) {
        if (!this.a || minecraftClient == null || minecraftClient.player == null || minecraftClient.interactionManager == null) {
            return;
        }
        if (minecraftClient.currentScreen != null) {
            return;
        }
        int n2 = this.o();
        if (n2 < 9 || n2 >= 36) {
            return;
        }
        long l5 = System.currentTimeMillis();
        if (l5 - this.I < 250L) {
            return;
        }
        this.I = l5;
        this.C(minecraftClient, n2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void C(MinecraftClient minecraftClient, int n2) {
        int n3;
        PlayerInventory playerInventory = minecraftClient.player.getInventory();
        int n4 = -1;
        for (n3 = 0; n3 < 9; ++n3) {
            if (!playerInventory.getStack(n3).isEmpty()) continue;
            n4 = n3;
            break;
        }
        if (n4 < 0 && playerInventory.getStack(n3 = playerInventory.getSelectedSlot()).isEmpty()) {
            n4 = n3;
        }
        if (n4 < 0) {
            return;
        }
        n3 = -1;
        for (Slot slot : minecraftClient.player.currentScreenHandler.slots) {
            if (slot.inventory != playerInventory || slot.getIndex() != n2) continue;
            n3 = slot.id;
            break;
        }
        if (n3 < 0) {
            return;
        }
        this.d = true;
        try {
            minecraftClient.interactionManager.clickSlot(minecraftClient.player.currentScreenHandler.syncId, n3, n4, SlotActionType.SWAP, minecraftClient.player);
        }
        finally {
            this.d = false;
        }
    }

    public String Q() {
        return this.a ? "On" : "Off";
    }
}


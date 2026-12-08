/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.lj;
import com.blacklist.loader.features.donut.mp;
import java.util.stream.IntStream;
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
import net.minecraft.component.DataComponentTypes;

public class c {
    private static final c C = new c();
    public Item B = Items.STONE;
    public Item v = Items.COBBLESTONE;
    public Item J = Items.DIAMOND;
    public e Q = e.q;
    public boolean k;
    private final lj O = new lj(true);
    private final e[] S = new e[9];
    private boolean z;
    private boolean c;

    public c() {
        this.D();
    }

    public static c q() {
        return C;
    }

    public void k() {
        this.Q = this.Q.next();
    }

    public Item B() {
        return switch (this.Q.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> this.B;
            case 1 -> this.v;
            case 2 -> this.J;
        };
    }

    public boolean e(MinecraftClient minecraftClient, BlockPos blockPos, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        ItemStack itemStack;
        int n2;
        this.O.G = this.Q.ordinal() + 1;
        if (blockPos == null || minecraftClient == null) {
            return false;
        }
        if (this.O.V() && blockPos.equals(this.O.Z(0)) && this.O.G(minecraftClient)) {
            this.O.w(generic3x3ContainerScreenHandler, 0, true);
            return true;
        }
        Item item = null;
        Item item2 = null;
        Item item3 = null;
        int n3 = 0;
        for (n2 = 0; n2 < 9; ++n2) {
            itemStack = generic3x3ContainerScreenHandler.getSlot(n2).getStack();
            if (itemStack.isEmpty()) continue;
            ++n3;
            if (n2 == 4) {
                item3 = itemStack.getItem();
                continue;
            }
            if (item == null) {
                item = itemStack.getItem();
                continue;
            }
            if (itemStack.getItem() == item || item2 != null) continue;
            item2 = itemStack.getItem();
        }
        if (n3 == 0) {
            return false;
        }
        if (!this.O.V() || !blockPos.equals(this.O.Z(0)) || n3 == 9) {
            if (item != null) {
                this.B = item;
            }
            if (item2 != null) {
                this.v = item2;
            }
            if (item3 != null) {
                this.J = item3;
            }
        }
        for (n2 = 0; n2 < 9; ++n2) {
            itemStack = generic3x3ContainerScreenHandler.getSlot(n2).getStack();
            if (itemStack.isEmpty()) continue;
            this.L(n2, n2 == 4 ? e.t : (itemStack.isOf(this.v) ? e.A : e.q));
        }
        this.O.a(minecraftClient, blockPos, generic3x3ContainerScreenHandler, this.B, this.v, this.J, this.K());
        return true;
    }

    public void D() {
        this.Y(new int[]{1, 1, 2, 1, 3, 2, 1, 2, 2});
    }

    public e S(int n2) {
        return n2 >= 0 && n2 < 9 ? this.S[n2] : null;
    }

    public void L(int n2, e e2) {
        if (n2 >= 0 && n2 < 9) {
            this.S[n2] = e2;
        }
    }

    public void b(int n2) {
        this.L(n2, null);
    }

    public int[] K() {
        int[] nArray = new int[9];
        for (int i2 = 0; i2 < 9; ++i2) {
            nArray[i2] = this.S[i2] == null ? 0 : this.S[i2].ordinal() + 1;
        }
        return nArray;
    }

    public void Y(int[] nArray) {
        if (nArray == null || nArray.length != 9) {
            this.D();
            return;
        }
        for (int i2 = 0; i2 < 9; ++i2) {
            this.S[i2] = nArray[i2] >= 1 && nArray[i2] <= 3 ? e.values()[nArray[i2] - 1] : null;
        }
    }

    public int[] d(e e2) {
        return IntStream.range(0, 9).filter(n2 -> e2 != null && this.S[n2] == e2).toArray();
    }

    public void y() {
    }

    public ItemStack M(ItemStack itemStack, boolean bl) {
        return this.X(itemStack);
    }

    public String T(ItemStack itemStack, String string) {
        return string;
    }

    public static ItemStack U(Item item, ItemStack itemStack, boolean bl) {
        ItemStack itemStack2 = new ItemStack(item, itemStack.getCount());
        for (int i2 = 1; i2 <= 3; ++i2) {
            ItemStack itemStack3 = com.blacklist.loader.features.donut.c.C.O.O(i2);
            if (!itemStack3.isOf(item)) continue;
            itemStack2 = itemStack3.copyWithCount(itemStack.getCount());
            break;
        }
        if (bl && itemStack.contains(DataComponentTypes.CUSTOM_NAME)) {
            itemStack2.set(DataComponentTypes.CUSTOM_NAME, itemStack.get(DataComponentTypes.CUSTOM_NAME));
        }
        return itemStack2;
    }

    private boolean j(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        mp mp2 = mp.c();
        BlockPos blockPos = this.O.Z(0);
        return this.k && blockPos != null && minecraftClient != null && minecraftClient.player != null && generic3x3ContainerScreenHandler == minecraftClient.player.currentScreenHandler && generic3x3ContainerScreenHandler.syncId == mp2.A() && mp2.m(minecraftClient, blockPos).equals(mp2.d());
    }

    public void tick(MinecraftClient minecraftClient) {
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null) {
            if (this.c && minecraftClient != null) {
                this.O.w(minecraftClient);
            }
            this.c = false;
            return;
        }
        if (!this.k) {
            if (this.c) {
                this.O.w(minecraftClient);
            }
            this.c = false;
            return;
        }
        this.c = true;
        this.O.G = this.Q.ordinal() + 1;
        this.O.i(minecraftClient);
    }

    public ItemStack X(ItemStack itemStack) {
        return this.k && itemStack != null && !itemStack.isEmpty() ? this.O.i(itemStack) : itemStack;
    }

    public ItemStack S(ItemStack itemStack) {
        return this.X(itemStack);
    }

    public boolean T(ItemStack itemStack) {
        return (itemStack.isOf(Items.WATER_BUCKET) || itemStack.isOf(Items.LAVA_BUCKET)) && this.X(itemStack).isOf(Items.TOTEM_OF_UNDYING);
    }

    public ItemStack U(LivingEntity livingEntity, ItemStack itemStack) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient != null && livingEntity == minecraftClient.player ? this.X(itemStack) : itemStack;
    }

    public ItemStack G(ItemEntity itemEntity, ItemStack itemStack) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.k || itemEntity == null || minecraftClient == null || minecraftClient.world == null) {
            return itemStack;
        }
        ItemStack itemStack2 = this.O.x(minecraftClient, itemEntity);
        return itemStack2 == itemEntity.getStack() ? itemStack : itemStack2;
    }

    public ItemStack Z(MinecraftClient minecraftClient, Slot slot) {
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler;
        block3: {
            block2: {
                ScreenHandler screenHandler;
                if (minecraftClient == null || minecraftClient.player == null || slot.inventory == minecraftClient.player.getInventory() || !((screenHandler = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler)) break block2;
                generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
                if (slot.getIndex() >= 0 && slot.getIndex() < 9 && this.j(minecraftClient, generic3x3ContainerScreenHandler)) break block3;
            }
            return null;
        }
        return this.O.H(minecraftClient, generic3x3ContainerScreenHandler, 0, slot.getIndex());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean Z(MinecraftClient minecraftClient, int n2, int n3, int n4, SlotActionType slotActionType) {
        int n5 = 0;
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler;
        block10: {
            block9: {
                ScreenHandler screenHandler;
                if (this.z || minecraftClient == null || minecraftClient.player == null || minecraftClient.interactionManager == null || !((screenHandler = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler)) break block9;
                generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
                if (generic3x3ContainerScreenHandler.syncId == n2 && n3 >= 0 && n3 < 9 && this.j(minecraftClient, generic3x3ContainerScreenHandler)) break block10;
            }
            return false;
        }
        int n6 = this.O.N(minecraftClient, generic3x3ContainerScreenHandler, 0, n3);
        int n7 = slotActionType == SlotActionType.SWAP && n4 >= 0 && n4 < 9 ? n4 : (n5 = slotActionType == SlotActionType.PICKUP && n4 == 0 ? 36 : -1);
        if (n5 >= 0 && this.O.x(minecraftClient, generic3x3ContainerScreenHandler, n6, n5)) {
            return true;
        }
        if (n6 == n3) {
            return false;
        }
        this.z = true;
        try {
            minecraftClient.interactionManager.clickSlot(n2, n6, n4, slotActionType, minecraftClient.player);
        }
        finally {
            this.z = false;
        }
        return true;
    }

    public static enum e {

        q("1st"),
        A("2nd"),
        t("Middle");
        public final String M;

        private e(String string2) {
            this.M = string2;
        }

        public e next() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> t;
                case 2 -> A;
                case 1 -> q;
            };
        }

    }
}


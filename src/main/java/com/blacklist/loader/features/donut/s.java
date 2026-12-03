/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.RigTable
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.k;
import com.blacklist.loader.features.donut.mp;
import com.blacklist.loader.features.donut.y;
import com.blacklist.rig.RigTable;
import com.blacklist.rig.log.CardEventLog;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

@Environment(value=EnvType.CLIENT)
public final class s {
    private static final Item[] d = new Item[]{Items.DIRT, Items.field_27022, Items.field_8620, Items.field_8477, Items.GILDED_BLACKSTONE, Items.ANCIENT_DEBRIS, Items.field_22020, Items.field_49814, Items.field_8547};
    private static final String c = "Host";
    private static final String g = "Viewer";
    private static final s E = new s();
    public Item w;
    public Item b;
    public boolean s = false;
    private final Item[] Z = new Item[9];
    private final Item[] M = new Item[9];
    private final ItemStack[] h = new ItemStack[9];
    private final ItemStack[] Y = new ItemStack[9];
    private boolean J;
    private boolean C;
    private long U;
    private q u;
    private String m;
    private String v;
    private final y W = new y();
    private boolean a;
    private boolean j;

    private s() {
        this.w = Items.field_8279;
        this.b = Items.field_8477;
        for (int i2 = 0; i2 < d.length; ++i2) {
            this.Z[i2] = d[i2];
            this.M[i2] = d[i2];
            this.h[i2] = new ItemStack(d[i2]);
            this.Y[i2] = new ItemStack(d[i2]);
        }
        this.J = true;
        this.C = false;
        this.u = q.R;
        this.m = c;
        this.v = g;
    }

    public static s R() {
        return E;
    }

    public q k() {
        return this.u;
    }

    public String g() {
        return this.u.i();
    }

    public String m() {
        return this.s ? this.g() : "off";
    }

    public String F() {
        return this.u.z();
    }

    public boolean P(q q2) {
        if (q2 == null || this.u == q2) {
            return false;
        }
        this.u = q2;
        this.H();
        CardEventLog.game((String)"Paper", (String)("Visual winner target switched to " + q2.z()));
        return true;
    }

    public boolean setTarget(String string) {
        if (string == null) {
            return false;
        }
        return switch (string.trim().toLowerCase(Locale.ROOT)) {
            case "host" -> this.P(q.R);
            case "viewer" -> this.P(q.X);
            default -> false;
        };
    }

    public void B() {
        this.P(this.u == q.R ? q.X : q.R);
    }

    public boolean T() {
        return this.J;
    }

    public long X() {
        return this.U;
    }

    public boolean setUniversalItems(boolean bl) {
        if (this.J == bl) {
            return false;
        }
        this.J = bl;
        if (bl) {
            for (int i2 = 0; i2 < this.Z.length; ++i2) {
                this.M[i2] = this.Z[i2];
                this.Y[i2] = com.blacklist.loader.features.donut.s.c(this.h[i2]);
            }
        }
        ++this.U;
        this.H();
        return true;
    }

    public boolean a() {
        return this.C;
    }

    public void r(boolean bl) {
        this.C = bl;
    }

    public String d() {
        return this.m;
    }

    public void a(String string) {
        String string2 = com.blacklist.loader.features.donut.s.F(string);
        if (string2 != null) {
            this.m = string2;
        }
    }

    public String v() {
        return this.v;
    }

    public void l(String string) {
        String string2 = com.blacklist.loader.features.donut.s.F(string);
        if (string2 != null) {
            this.v = string2;
        }
    }

    public Item V(boolean bl, int n2) {
        if (n2 < 0 || n2 >= this.Z.length) {
            return Items.field_8407;
        }
        if (this.J) {
            return this.Z[n2];
        }
        return bl ? this.Z[n2] : this.M[n2];
    }

    public ItemStack a(boolean bl, int n2) {
        if (n2 < 0 || n2 >= this.h.length) {
            return ItemStack.EMPTY;
        }
        ItemStack itemStack = this.J ? this.h[n2] : (bl ? this.h[n2] : this.Y[n2]);
        return com.blacklist.loader.features.donut.s.c(itemStack);
    }

    public boolean hasLearnedItems(boolean bl) {
        for (int i2 = 0; i2 < d.length; ++i2) {
            ItemStack itemStack;
            ItemStack itemStack2 = itemStack = this.J || bl ? this.h[i2] : this.Y[i2];
            if (com.blacklist.loader.features.donut.s.s(itemStack, new ItemStack(d[i2]))) continue;
            return true;
        }
        return false;
    }

    public void q(boolean bl, int n2, Item item) {
        if (n2 < 0 || n2 >= this.Z.length || item == null || item == Items.AIR) {
            return;
        }
        this.u(bl, n2, new ItemStack(item));
    }

    public boolean u(boolean bl, int n2, ItemStack itemStack) {
        if (n2 < 0 || n2 >= this.Z.length || itemStack == null) {
            return false;
        }
        ItemStack itemStack2 = com.blacklist.loader.features.donut.s.c(itemStack);
        if (this.J) {
            boolean bl2;
            boolean bl3 = bl2 = !com.blacklist.loader.features.donut.s.s(this.h[n2], itemStack2) || !com.blacklist.loader.features.donut.s.s(this.Y[n2], itemStack2);
            if (!bl2) {
                return false;
            }
            this.h[n2] = itemStack2;
            this.Y[n2] = com.blacklist.loader.features.donut.s.c(itemStack2);
            if (!itemStack2.isEmpty()) {
                this.Z[n2] = itemStack2.getItem();
                this.M[n2] = itemStack2.getItem();
            }
        } else if (bl) {
            boolean bl4;
            boolean bl5 = bl4 = !com.blacklist.loader.features.donut.s.s(this.h[n2], itemStack2);
            if (!bl4) {
                return false;
            }
            this.h[n2] = itemStack2;
            if (!itemStack2.isEmpty()) {
                this.Z[n2] = itemStack2.getItem();
            }
        } else {
            boolean bl6;
            boolean bl7 = bl6 = !com.blacklist.loader.features.donut.s.s(this.Y[n2], itemStack2);
            if (!bl6) {
                return false;
            }
            this.Y[n2] = itemStack2;
            if (!itemStack2.isEmpty()) {
                this.M[n2] = itemStack2.getItem();
            }
        }
        ++this.U;
        return true;
    }

    public boolean l(boolean bl, int n2, ItemStack itemStack) {
        if (itemStack.isEmpty() || this.W.x()) {
            return false;
        }
        int n3 = k.y(itemStack.getName().getString());
        if (n3 > 0 && k.M(itemStack.getName().getString()) != bl) {
            return false;
        }
        if (n3 < 1) {
            n3 = n2 + 1;
        }
        this.W.o(bl ? 0 : 1, n2, n3);
        return this.u(bl, n3 - 1, itemStack);
    }

    public void F(MinecraftClient minecraftClient, boolean bl, BlockPos blockPos) {
    }

    public void tick(MinecraftClient minecraftClient) {
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null) {
            if (this.a) {
                this.W.G(minecraftClient);
            }
            this.a = false;
            return;
        }
        mp mp2 = mp.c();
        this.W.T(minecraftClient, this, mp2.j(RigTable.PAPER_HOST), mp2.j(RigTable.PAPER_VIEWER));
        this.a = this.s;
        this.W.q(minecraftClient);
    }

    public void V(MinecraftClient minecraftClient, int n2, int n3, int n4) {
    }

    public ItemStack f(ItemEntity itemEntity, ItemStack itemStack) {
        if (!this.s || itemEntity == null) {
            return itemStack;
        }
        return this.W.L(MinecraftClient.getInstance(), itemEntity);
    }

    public ItemStack M(int n2, ItemStack itemStack) {
        return this.s ? this.W.x(itemStack) : itemStack;
    }

    public ItemStack l(ItemStack itemStack) {
        return this.s ? this.W.x(itemStack) : itemStack;
    }

    public ItemStack h(LivingEntity livingEntity, ItemStack itemStack) {
        return this.s && livingEntity == MinecraftClient.getInstance().player ? this.W.x(itemStack) : itemStack;
    }

    private int A(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        mp mp2 = mp.c();
        if (!this.s || minecraftClient == null || minecraftClient.player == null || generic3x3ContainerScreenHandler != minecraftClient.player.currentScreenHandler || generic3x3ContainerScreenHandler.syncId != mp2.A()) {
            return -1;
        }
        for (int i2 = 0; i2 < 2; ++i2) {
            BlockPos blockPos = this.W.r[i2];
            if (blockPos == null || !mp2.m(minecraftClient, blockPos).equals(mp2.d())) continue;
            return i2;
        }
        return -1;
    }

    public void D(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        mp mp2 = mp.c();
        this.W.T(minecraftClient, this, mp2.j(RigTable.PAPER_HOST), mp2.j(RigTable.PAPER_VIEWER));
        int n2 = this.A(minecraftClient, generic3x3ContainerScreenHandler);
        if (n2 >= 0) {
            this.W.d(generic3x3ContainerScreenHandler, n2, true);
        }
    }

    public ItemStack T(MinecraftClient minecraftClient, Slot slot) {
        ScreenHandler screenHandler;
        if (minecraftClient == null || minecraftClient.player == null || slot.inventory == minecraftClient.player.getInventory() || !((screenHandler = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler)) {
            return null;
        }
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
        int n2 = this.A(minecraftClient, generic3x3ContainerScreenHandler);
        return n2 < 0 ? null : this.W.H(minecraftClient, generic3x3ContainerScreenHandler, n2, slot.getIndex());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean B(MinecraftClient minecraftClient, int n2, int n3, int n4, SlotActionType slotActionType) {
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler;
        block10: {
            block9: {
                ScreenHandler screenHandler;
                if (this.j || minecraftClient == null || minecraftClient.player == null || minecraftClient.interactionManager == null || !((screenHandler = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler)) break block9;
                generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
                if (generic3x3ContainerScreenHandler.syncId == n2 && n3 >= 0 && n3 < 9) break block10;
            }
            return false;
        }
        int n5 = this.A(minecraftClient, generic3x3ContainerScreenHandler);
        if (n5 < 0) {
            return false;
        }
        int n6 = this.W.C(minecraftClient, generic3x3ContainerScreenHandler, n5, n3);
        if (n6 == n3) {
            return false;
        }
        this.j = true;
        try {
            minecraftClient.interactionManager.clickSlot(n2, n6, n4, slotActionType, minecraftClient.player);
        }
        finally {
            this.j = false;
        }
        return true;
    }

    private void H() {
        this.W.G(MinecraftClient.getInstance());
        this.a = false;
    }

    private static boolean s(ItemStack itemStack, ItemStack itemStack2) {
        boolean bl;
        boolean bl2 = itemStack == null || itemStack.isEmpty();
        boolean bl3 = bl = itemStack2 == null || itemStack2.isEmpty();
        return bl2 || bl ? bl2 == bl : ItemStack.areItemsAndComponentsEqual(itemStack, itemStack2);
    }

    private static ItemStack c(ItemStack itemStack) {
        return itemStack == null || itemStack.isEmpty() ? ItemStack.EMPTY : itemStack.copyWithCount(1);
    }

    private static String F(String string) {
        if (string == null) {
            return null;
        }
        String string2 = string.trim();
        if (string2.length() > 24) {
            string2 = string2.substring(0, 24);
        }
        return string2;
    }

    public static enum q {

        R("host", "Host"),
        X("viewer", "Viewer");
        private final String G;
        private final String P;

        private q(String string2, String string3) {
            this.G = string2;
            this.P = string3;
        }

        public String i() {
            return this.G;
        }

        public String z() {
            return this.P;
        }

    }
}


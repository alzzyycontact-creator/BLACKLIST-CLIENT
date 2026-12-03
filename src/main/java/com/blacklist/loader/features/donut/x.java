/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.spawner.RealItemProtection
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.m9;
import com.blacklist.loader.features.donut.ma;
import com.blacklist.loader.features.donut.mr;
import com.blacklist.loader.features.donut.w;
import com.blacklist.render.BlacklistLog;
import com.blacklist.spawner.RealItemProtection;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;

public final class x {
    private static mr q = new mr();
    private static Object E;
    private static int[] J;
    private static int W;
    private static int i;
    private static boolean N;
    private static ScreenHandler y;
    private static ScreenHandler u;
    private static final Map<Slot, v> F;
    private static final Map<Slot, CreativeInventoryScreen.CreativeSlot> C;
    private static final SimpleInventory l;
    private static boolean s;
    private static Object B;
    private static long L;
    private static int f;

    public static boolean cardSwapActive() {
        return m9.a();
    }

    public static void R() {
        s = true;
    }

    public static long U() {
        return L;
    }

    public static void reset() {
        B = null;
        E = null;
        J = null;
        u = null;
        y = null;
        F.clear();
        C.clear();
        f = -1;
        i = -1;
        N = false;
        q = new mr();
        s = true;
    }

    public static boolean active() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.player != null && ma.Q().K();
    }

    public static void s() {
        s = true;
        x.J();
    }

    private static void J() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!x.active()) {
            E = null;
            J = null;
            return;
        }
        if (minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
            f = -1;
        }
        if (E != minecraftClient.player) {
            E = minecraftClient.player;
            q = new mr();
            J = null;
            W = i = minecraftClient.player.getInventory().getSelectedSlot();
            N = false;
            s = true;
            BlacklistLog.debug((String)"FakeSpawner", (String)"Visual inventory initialized; ordinary slot positions retained", (Object[])new Object[0]);
        }
        if (B != minecraftClient.player.currentScreenHandler) {
            B = minecraftClient.player.currentScreenHandler;
            s = true;
        }
        if (!s && J != null) {
            return;
        }
        if (J != null && x.cardSwapActive()) {
            return;
        }
        long l5 = 0L;
        long l9 = 0L;
        for (int i2 = 0; i2 < 36; ++i2) {
            if (!minecraftClient.player.getInventory().getStack(i2).isEmpty() || w.L(i2) || ma.Q().B(i2)) {
                l5 |= 1L << i2;
            }
            if (!ma.Q().J(i2) || ma.Q().f(i2, minecraftClient.player.getInventory().getStack(i2)) != 0) continue;
            l9 |= 1L << i2;
        }
        s = false;
        int[] nArray = q.u(l5, l9);
        if (nArray == J) {
            return;
        }
        J = nArray;
        BlacklistLog.debug((String)"FakeSpawner", (String)"Mapping snapshot {} occupancy={} reserved={}", (Object[])new Object[]{++L, Long.toHexString(l5), Long.toHexString(l9)});
    }

    public static int k(int n2) {
        x.J();
        return J == null || n2 < 0 || n2 >= 36 ? n2 : J[n2];
    }

    public static ItemStack f(int n2) {
        int n3 = x.k(n2);
        return n3 < 0 ? ItemStack.EMPTY : x.F(n3, MinecraftClient.getInstance().player.getInventory().getStack(n3));
    }

    public static ItemStack F(int n2, ItemStack itemStack) {
        if (ma.Q().J(n2)) {
            return ma.Q().g(n2, itemStack);
        }
        return ma.Q().y(n2, w.C(n2, itemStack));
    }

    public static int visualSelected(int n2) {
        x.J();
        if (!x.active()) {
            return n2;
        }
        if (n2 != i) {
            W = n2;
            N = false;
        }
        i = n2;
        if (N && J != null && W >= 0 && W < 9 && J[W] < 0) {
            return W;
        }
        N = false;
        if (J != null) {
            for (int i2 = 0; i2 < 9; ++i2) {
                if (J[i2] != n2) continue;
                W = i2;
                break;
            }
        }
        return W;
    }

    public static int t() {
        x.J();
        for (int i2 = 0; i2 < 36; ++i2) {
            int n2;
            int n3 = n2 = J == null ? i2 : J[i2];
            if (n2 >= 0 && (!MinecraftClient.getInstance().player.getInventory().getStack(n2).isEmpty() || ma.Q().B(n2) || w.L(n2))) continue;
            return i2;
        }
        return -1;
    }

    public static void k(int n2, ItemStack itemStack, int n3) {
        if (n3 >= 0) {
            q.q(n3, n2);
        }
        x.s();
    }

    public static void c(int n2, ItemStack itemStack) {
        x.k(n2, itemStack, x.t());
    }

    public static Slot displaySlot(ScreenHandler screenHandler, Slot slot2) {
        Object object;
        MinecraftClient minecraftClient;
        block8: {
            CreativeInventoryScreen.CreativeSlot creativeSlot;
            block10: {
                block9: {
                    minecraftClient = MinecraftClient.getInstance();
                    if (!(screenHandler instanceof CreativeInventoryScreen.CreativeScreenHandler)) break block8;
                    if (!x.active() || !(slot2 instanceof CreativeInventoryScreen.CreativeSlot)) break block9;
                    creativeSlot = (CreativeInventoryScreen.CreativeSlot)slot2;
                    if (!(creativeSlot.slot instanceof v)) break block10;
                }
                return slot2;
            }
            x.p(screenHandler);
            return x.h(slot2, x.displaySlot(minecraftClient.player.playerScreenHandler, creativeSlot.slot));
        }
        if (!x.active() || slot2 instanceof v || slot2.inventory != minecraftClient.player.getInventory() || slot2.getIndex() < 0 || slot2.getIndex() >= 36) {
            return slot2;
        }
        int n2 = x.k(slot2.getIndex());
        Slot slot3 = null;
        if (n2 >= 0) {
            java.util.Iterator<Slot> slotIt = screenHandler.slots.iterator();
            while (slotIt.hasNext()) {
                Slot slot4 = slotIt.next();
                if (slot4.inventory != slot2.inventory || slot4.getIndex() != n2) continue;
                slot3 = slot4;
                break;
            }
        }
        if (y != screenHandler) {
            F.clear();
            C.clear();
            y = screenHandler;
        }
        if ((object = F.get(slot2)) == null || ((v)object).H != slot3) {
            object = new v(slot2, slot3);
            F.put(slot2, (v)object);
        }
        return (Slot)object;
    }

    private static Slot h(Slot slot2, Slot slot3) {
        CreativeInventoryScreen.CreativeSlot creativeSlot = C.get(slot2);
        if (creativeSlot == null || creativeSlot.slot != slot3) {
            creativeSlot = new CreativeInventoryScreen.CreativeSlot(slot3, slot2.getIndex(), slot2.x, slot2.y);
            creativeSlot.id = slot2.id;
            C.put(slot2, creativeSlot);
        }
        return creativeSlot;
    }

    private static void p(ScreenHandler screenHandler) {
        if (u != screenHandler) {
            C.clear();
            u = screenHandler;
        }
    }

    public static Slot unwrapCreativeSlot(Slot slot2) {
        Slot slot3;
        if (slot2 instanceof CreativeInventoryScreen.CreativeSlot) {
            CreativeInventoryScreen.CreativeSlot creativeSlot = (CreativeInventoryScreen.CreativeSlot)slot2;
            slot3 = creativeSlot.slot;
        } else {
            slot3 = slot2;
        }
        return slot3;
    }

    public static Slot inputSlot(ScreenHandler screenHandler, Slot slot3, Set<Slot> set) {
        v v2;
        Slot slot4;
        block15: {
            block14: {
                if (x.active() && screenHandler instanceof CreativeInventoryScreen.CreativeScreenHandler && slot3 instanceof CreativeInventoryScreen.CreativeSlot) {
                    CreativeInventoryScreen.CreativeSlot creativeSlot = (CreativeInventoryScreen.CreativeSlot)slot3;
                    x.p(screenHandler);
                    PlayerScreenHandler playerScreenHandler = MinecraftClient.getInstance().player.playerScreenHandler;
                    HashSet<Slot> hashSet = new HashSet<Slot>();
                    for (Slot object : set) {
                        hashSet.add(x.unwrapCreativeSlot(object));
                    }
                    Slot slot5 = x.inputSlot(playerScreenHandler, creativeSlot.slot, hashSet);
                    if (!set.isEmpty()) {
                        set.clear();
                        block1: for (Slot slot9 : hashSet) {
                            for (Slot arrayList : screenHandler.slots) {
                                Slot iterator = x.displaySlot(screenHandler, arrayList);
                                if (x.unwrapCreativeSlot(iterator) != slot9) continue;
                                set.add(iterator);
                                continue block1;
                            }
                        }
                    }
                    return x.h(slot3, slot5);
                }
                slot4 = x.displaySlot(screenHandler, slot3);
                if (!(slot4 instanceof v)) break block14;
                v2 = (v)slot4;
                if (v2.H == null && !x.cardSwapActive() && screenHandler.syncId >= 0 && !screenHandler.getCursorStack().isEmpty() && !RealItemProtection.isPreview((ItemStack)screenHandler.getCursorStack())) break block15;
            }
            return slot4;
        }
        PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();
        for (int i2 = 0; i2 < 2; ++i2) {
            for (Slot slot5 : screenHandler.slots) {
                int n2 = slot5.getIndex();
                if (slot5.inventory != playerInventory || n2 < 0 || n2 >= 36 || slot5.hasStack() || i2 == 0 && n2 == f || i2 == 1 && n2 != f || x.R(n2, slot5.getStack()) || !slot5.canInsert(screenHandler.getCursorStack()) || !slot5.isEnabled() || slot5.getMaxItemCount(screenHandler.getCursorStack()) < 1 || set.stream().anyMatch(slot2 -> slot2.inventory == playerInventory && slot2.getIndex() == n2)) continue;
                q.q(v2.w, n2);
                x.R();
                x.J();
                if (!set.isEmpty()) {
                    ArrayList<Slot> arrayList = new ArrayList<Slot>(set.size());
                    Iterator<Slot> iterator = set.iterator();
                    while (iterator.hasNext()) {
                        Slot slot6;
                        Slot slot7 = slot6 = iterator.next();
                        if (slot6.inventory == playerInventory) {
                            for (Slot slot8 : screenHandler.slots) {
                                if (slot8.inventory != playerInventory || slot8.getIndex() < 0 || slot8.getIndex() >= 36 || x.k(slot8.getIndex()) != slot6.getIndex()) continue;
                                slot7 = x.displaySlot(screenHandler, slot8);
                                break;
                            }
                        }
                        arrayList.add(slot7);
                    }
                    set.clear();
                    set.addAll(arrayList);
                }
                BlacklistLog.debug((String)"FakeSpawner", (String)"Visual gap bound logical={} physical={} menu={}", (Object[])new Object[]{v2.w, n2, screenHandler.syncId});
                return x.displaySlot(screenHandler, slot3);
            }
        }
        return slot4;
    }

    public static Slot m(ScreenHandler screenHandler, Slot slot2) {
        v v2;
        block4: {
            block3: {
                if (!(slot2 instanceof v)) break block3;
                v2 = (v)slot2;
                if (v2.H != null) break block4;
            }
            return slot2;
        }
        for (Slot slot3 : screenHandler.slots) {
            if (slot3.inventory != slot2.inventory || slot3.getIndex() != slot2.getIndex()) continue;
            return new v(new Slot(slot2.inventory, v2.w, slot2.x, slot2.y), slot3);
        }
        return slot2;
    }

    public static void pin(Slot slot2) {
        if (x.cardSwapActive()) {
            return;
        }
        if (slot2 instanceof v) {
            v v2 = (v)slot2;
            if (v2.H != null) {
                if (MinecraftClient.getInstance().player.currentScreenHandler.getCursorStack().isEmpty() && v2.hasStack()) {
                    f = v2.H.getIndex();
                }
                q.q(v2.w, v2.H.getIndex());
                x.R();
            }
        }
    }

    private static boolean R(int n2, ItemStack itemStack) {
        return n2 < 0 || ma.Q().J(n2) || w.L(n2) || ma.Q().B(n2);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean B(Slot slot2) {
        if (!(slot2 instanceof v)) return false;
        v v2 = (v)slot2;
        if (v2.H == null) return true;
        if (!x.R(v2.H.getIndex(), v2.H.getStack())) return false;
        return true;
    }

    public static void i(int n2, int n3) {
        q.q(n2, n3);
        x.s();
    }

    public static void swapWithVisualHotbar(ScreenHandler screenHandler, Slot slot2, int n2) {
        if (x.cardSwapActive()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (slot2 == null || x.B(slot2) || minecraftClient.interactionManager == null || !screenHandler.getCursorStack().isEmpty()) {
            return;
        }
        int n3 = x.k(n2);
        Slot slot3 = null;
        for (Slot slot4 : screenHandler.slots) {
            if (slot4.inventory != minecraftClient.player.getInventory() || slot4.getIndex() != n3) continue;
            slot3 = slot4;
            break;
        }
        if (slot3 == null || slot3.id == slot2.id || x.R(n3, slot3.getStack())) {
            return;
        }
        if (!(slot2.canTakeItems(minecraftClient.player) && slot3.canTakeItems(minecraftClient.player) && (slot3.getStack().isEmpty() || slot2.canInsert(slot3.getStack()) && slot3.getStack().getCount() <= slot2.getMaxItemCount(slot3.getStack())) && (slot2.getStack().isEmpty() || slot3.canInsert(slot2.getStack())))) {
            return;
        }
        if (n3 < 9) {
            if (!ma.Q().y(screenHandler, List.of(new m9.p(slot2.id, n3, SlotActionType.SWAP)))) {
                minecraftClient.interactionManager.clickSlot(screenHandler.syncId, slot2.id, n3, SlotActionType.SWAP, minecraftClient.player);
            }
        } else {
            int n4;
            for (n4 = 0; slot2.inventory == minecraftClient.player.getInventory() && slot2.getIndex() == n4; ++n4) {
            }
            int n5 = n4;
            Slot slot5 = slot3;
            if (ma.Q().J(n5)) {
                return;
            }
            List<m9.p> list = List.of(new m9.p(slot2.id, n5, SlotActionType.SWAP), new m9.p(slot5.id, n5, SlotActionType.SWAP), new m9.p(slot2.id, n5, SlotActionType.SWAP));
            if (!ma.Q().y(screenHandler, list)) {
                m9.P(screenHandler, "visual number-key swap", list, x::R, x::R);
            }
        }
        q.q(n2, n3);
        if (slot2 instanceof v) {
            x.pin(slot2);
        } else if (slot2.inventory == minecraftClient.player.getInventory()) {
            q.q(slot2.getIndex(), slot2.getIndex());
        }
        x.s();
    }

    public static void T(int n2) {
        if (x.cardSwapActive()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!x.active()) {
            minecraftClient.player.getInventory().setSelectedSlot(n2);
            return;
        }
        int n3 = x.k(n2);
        if (n3 < 0) {
            int n4;
            int n5;
            for (n5 = 0; n5 < 36; ++n5) {
                if (x.R(n5, minecraftClient.player.getInventory().getStack(n5)) || !minecraftClient.player.getInventory().getStack(n5).isEmpty()) continue;
                n4 = n5;
                if (n5 >= 9) {
                    n4 = n2;
                    if (!ma.Q().G(n5, n4)) continue;
                    q.d(n5, n4);
                    q.q(n2, n4);
                    x.R();
                }
                minecraftClient.player.getInventory().setSelectedSlot(n4);
                i = n4;
                W = n2;
                N = true;
                return;
            }
            n5 = n2;
            for (n4 = 0; n4 < 9; ++n4) {
                if (!ma.Q().J(n4)) continue;
                n5 = n4;
                break;
            }
            minecraftClient.player.getInventory().setSelectedSlot(n5);
            i = n5;
            W = n2;
            N = true;
            return;
        }
        N = false;
        if (n3 < 9) {
            minecraftClient.player.getInventory().setSelectedSlot(n3);
            i = n3;
            W = n2;
            return;
        }
        if (minecraftClient.interactionManager == null || minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler || !minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty()) {
            return;
        }
        for (int i2 = 0; i2 < 9; ++i2) {
            if (ma.Q().J(i2)) continue;
            ma ma2 = ma.Q();
            if (minecraftClient.player.getInventory().getStack(n3).isOf(Items.BONE)) {
                ma2.keepBoneSlotVisible(i2);
            }
            if (minecraftClient.player.getInventory().getStack(i2).isOf(Items.BONE)) {
                ma2.keepBoneSlotVisible(n3);
            }
            minecraftClient.interactionManager.clickSlot(0, n3, i2, SlotActionType.SWAP, minecraftClient.player);
            q.d(n3, i2);
            x.R();
            minecraftClient.player.getInventory().setSelectedSlot(i2);
            i = i2;
            W = n2;
            return;
        }
        if (ma.Q().G(n3, n2)) {
            q.d(n3, n2);
            q.q(n2, n2);
            minecraftClient.player.getInventory().setSelectedSlot(n2);
            i = n2;
            W = n2;
            x.s();
        }
    }

    static {
        i = -1;
        F = new IdentityHashMap<Slot, v>();
        C = new IdentityHashMap<Slot, CreativeInventoryScreen.CreativeSlot>();
        l = new SimpleInventory(1);
        s = true;
        f = -1;
    }

    public static final class v
    extends Slot {
        private final Slot H;
        private final int w;

        v(Slot slot2, Slot slot3) {
            super(slot3 == null ? l : slot3.inventory, slot3 == null ? 0 : slot3.getIndex(), slot2.x, slot2.y);
            this.H = slot3;
            this.w = slot2.getIndex();
            this.id = slot3 == null ? -1 : slot3.id;
        }

        @Override
        public ItemStack getStack() {
            return this.H == null ? ItemStack.EMPTY : com.blacklist.loader.features.donut.x.F(this.H.getIndex(), this.H.getStack());
        }

        @Override
        public boolean canInsert(ItemStack itemStack) {
            return this.H != null && !com.blacklist.loader.features.donut.x.B(this) && this.H.canInsert(itemStack);
        }

        @Override
        public boolean canTakeItems(PlayerEntity playerEntity) {
            return this.H != null && (!com.blacklist.loader.features.donut.x.B(this) || ma.Q().f(this.H.getIndex(), this.H.getStack()) > 0) && this.H.canTakeItems(playerEntity);
        }

        @Override
        public int getMaxItemCount() {
            return this.H == null ? 0 : this.H.getMaxItemCount();
        }

        @Override
        public int getMaxItemCount(ItemStack itemStack) {
            return this.H == null ? 0 : this.H.getMaxItemCount(itemStack);
        }

        @Override
        public boolean isEnabled() {
            return this.H != null && this.H.isEnabled();
        }

        @Override
        public Identifier getBackgroundSprite() {
            return this.H == null ? null : this.H.getBackgroundSprite();
        }

        @Override
        public boolean disablesDynamicDisplay() {
            return this.H != null && this.H.disablesDynamicDisplay();
        }
    }
}


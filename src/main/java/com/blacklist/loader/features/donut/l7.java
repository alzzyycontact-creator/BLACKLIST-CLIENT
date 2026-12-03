/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.li;
import com.blacklist.loader.features.donut.lz;
import com.blacklist.loader.features.donut.mx;
import com.blacklist.loader.features.donut.n;
import com.blacklist.rig.log.CardEventLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiConsumer;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.registry.Registries;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;

final class l7 {
    final ScreenHandler n;
    final List<ItemStack> v = new ArrayList<ItemStack>();
    private final List<ItemStack> S = new ArrayList<ItemStack>();
    private final Set<Integer> i = new HashSet<Integer>();
    private final mx g = new mx();
    private ItemStack C = ItemStack.EMPTY;
    private ItemStack h = ItemStack.EMPTY;
    private n.i D;
    private BiConsumer<Integer, Integer> Y;
    private boolean M;
    private long m;
    private int G;
    private int J;
    boolean T;
    boolean u;
    boolean k;
    boolean B;
    boolean a;
    String A;
    private final long Q = System.nanoTime();
    private final ArrayDeque<String> X = new ArrayDeque();

    void C(String string) {
        if (this.X.size() == 48) {
            this.X.removeFirst();
        }
        this.X.addLast((System.nanoTime() - this.Q) / 1000000L + "ms " + string);
    }

    String v() {
        return "sync=" + this.n.syncId + " revision=" + this.n.getRevision() + " pending=" + this.T + " ack[" + this.g.z() + "] source{" + this.L(this.G) + "} destination{" + this.L(this.J) + "} " + this.L(-1) + " events=" + String.valueOf(this.X);
    }

    l7(ScreenHandler screenHandler) {
        this.n = screenHandler;
    }

    l7 a() {
        l7 l72 = new l7(this.n);
        if (this.B) {
            l72.T(this.v, this.C);
        }
        return l72;
    }

    void T(List<ItemStack> list, ItemStack itemStack) {
        if (list.size() != this.n.slots.size()) {
            return;
        }
        this.v.clear();
        for (ItemStack itemStack2 : list) {
            this.v.add(itemStack2.copy());
        }
        this.C = itemStack.copy();
        this.B = true;
        this.g.f(this.n, ++this.m, true, -1, true);
    }

    void y(int n2, ItemStack itemStack) {
        if (!this.B) {
            return;
        }
        if (n2 == -1) {
            this.C = itemStack.copy();
        } else if (n2 >= 0 && n2 < this.v.size()) {
            this.v.set(n2, itemStack.copy());
        } else {
            return;
        }
        this.g.f(this.n, ++this.m, false, n2, n2 == -1);
    }

    boolean R() {
        if (!(this.B && li.N(this.C, this.h) && li.N(this.n.getCursorStack(), this.h))) {
            return false;
        }
        for (int i2 = 0; i2 < this.v.size(); ++i2) {
            if (li.N(this.v.get(i2), this.n.getSlot(i2).getStack()) && (!this.i.contains(i2) || li.N(this.v.get(i2), this.S.get(i2)))) continue;
            return false;
        }
        return true;
    }

    ItemStack w(int n2) {
        return this.S.get(n2);
    }

    boolean c(int n2) {
        return this.i.contains(n2);
    }

    boolean V() {
        return this.B && !this.T && this.A == null && this.C.isEmpty() && this.n.getCursorStack().isEmpty();
    }

    boolean C() {
        return this.Q(true);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    boolean Q(boolean bl) {
        if (this.u) {
            return false;
        }
        if (this.A != null) {
            return false;
        }
        if (!this.T) {
            return true;
        }
        if (this.g.s(li.N(this.v.get(this.G), this.S.get(this.G)), li.N(this.v.get(this.J), this.S.get(this.J)), li.N(this.C, this.h)) && (!this.M || this.g.S()) && this.R()) {
            if (this.D != null) {
                ItemStack itemStack = this.v.get(this.G);
                if (!(ItemStack.areEqual(itemStack, this.n.getSlot(this.G).getStack()) && ItemStack.areEqual(this.C, this.n.getCursorStack()) && (ItemStack.areItemsAndComponentsEqual(itemStack, this.C) || lz.h(itemStack, this.C)) && this.n.getSlot(this.G).canInsert(this.C) && itemStack.getCount() + this.C.getCount() <= Math.min(this.n.getSlot(this.G).getMaxItemCount(this.C), this.C.getMaxCount()))) {
                    this.A = "unsafe authoritative surplus return; no replay";
                    return false;
                }
                this.S.set(this.G, itemStack.copyWithCount(this.D.f().K()));
                this.h = ItemStack.EMPTY;
                this.D = null;
                this.g.u(this.n, this.G, this.J, this.m);
                this.k = true;
                this.u = true;
                try {
                    this.Y.accept(this.G, 0);
                }
                catch (RuntimeException runtimeException) {
                    this.A = "surplus click failed; no replay: " + runtimeException.getClass().getSimpleName();
                }
                finally {
                    this.k = false;
                    this.u = false;
                    this.Y = null;
                }
                return false;
            }
            this.T = false;
            return true;
        }
        if (bl && this.g.O()) {
            this.A = "batch acknowledgement timeout; no replay " + this.g.z();
        }
        return false;
    }

    n.i g(MinecraftClient minecraftClient, int n2, int n3, boolean bl) {
        return this.s(minecraftClient, n2, n3, bl).Q();
    }

    n.i u(MinecraftClient minecraftClient, int n2, int n3) {
        return this.F(minecraftClient, n2, n3, false, true).Q();
    }

    e s(MinecraftClient minecraftClient, int n2, int n3, boolean bl) {
        return this.F(minecraftClient, n2, n3, bl, false);
    }

    e F(MinecraftClient minecraftClient, int n2, int n3, boolean bl, boolean bl2) {
        if (!this.B) {
            return new e(null, "authoritative inventory missing");
        }
        if (n2 < 0 || n3 < 0 || n2 >= this.v.size() || n3 >= this.v.size()) {
            return new e(null, "source/destination slot unavailable");
        }
        Slot slot2 = this.n.getSlot(n2);
        Slot slot3 = this.n.getSlot(n3);
        ItemStack itemStack = this.v.get(n2);
        ItemStack itemStack2 = bl ? ItemStack.EMPTY : this.v.get(n3);
        ItemStack itemStack3 = slot2.getStack();
        ItemStack itemStack4 = bl ? ItemStack.EMPTY : slot3.getStack();
        boolean bl3 = itemStack2.isEmpty() || ItemStack.areItemsAndComponentsEqual(itemStack, itemStack2) || bl2 && lz.h(itemStack, itemStack2);
        boolean bl4 = itemStack4.isEmpty() || ItemStack.areItemsAndComponentsEqual(itemStack3, itemStack4) || bl2 && lz.h(itemStack3, itemStack4);
        boolean bl5 = bl3 && bl4;
        n.i i2 = com.blacklist.loader.features.donut.n.W(n2, n3, itemStack.getCount(), itemStack2.getCount(), bl5, Math.min(slot2.getMaxItemCount(itemStack), itemStack.getMaxCount()), Math.min(slot3.getMaxItemCount(itemStack), itemStack.getMaxCount()));
        n.i i3 = com.blacklist.loader.features.donut.n.W(n2, n3, itemStack3.getCount(), itemStack4.getCount(), bl5, Math.min(slot2.getMaxItemCount(itemStack3), itemStack3.getMaxCount()), Math.min(slot3.getMaxItemCount(itemStack3), itemStack3.getMaxCount()));
        Object object = null;
        if (n2 == n3) {
            object = "source equals destination";
        } else if (!bl5) {
            object = (String)(!bl3 ? "server merge mismatch " + l7.t(itemStack, itemStack2) : "") + (!bl3 && !bl4 ? "; " : "") + (String)(!bl4 ? "local merge mismatch " + l7.t(itemStack3, itemStack4) : "");
        } else if (i2 == null) {
            object = "server count/capacity rejected";
        } else if (i3 == null) {
            object = "local count/capacity rejected";
        } else if (!i2.equals(i3)) {
            object = "local/server plan divergence server=" + String.valueOf(i2) + " local=" + String.valueOf(i3);
        } else if (!slot2.canTakeItems(minecraftClient.player)) {
            object = "source take permission denied";
        } else if (!slot3.canInsert(itemStack)) {
            object = "destination insert permission denied (server stack)";
        } else if (!slot3.canInsert(itemStack3)) {
            object = "destination insert permission denied (local stack)";
        } else if (i2.u() == 3 && !slot2.canInsert(itemStack)) {
            object = "source remainder insert permission denied (server stack)";
        } else if (i2.u() == 3 && !slot2.canInsert(itemStack3)) {
            object = "source remainder insert permission denied (local stack)";
        }
        return new e(object == null ? i2 : null, (String)(object == null ? "ok" : object));
    }

    private static String t(ItemStack itemStack, ItemStack itemStack2) {
        HashSet<ComponentType<?>> hashSet = new HashSet<>(itemStack.getComponents().getTypes());
        hashSet.addAll(itemStack2.getComponents().getTypes());
        TreeSet<String> treeSet = new TreeSet<String>();
        for (ComponentType<?> componentType : hashSet) {
            if (Objects.equals(itemStack.getComponents().get(componentType), itemStack2.getComponents().get(componentType))) continue;
            treeSet.add(String.valueOf(Registries.DATA_COMPONENT_TYPE.getId(componentType)));
        }
        return "itemEqual=" + itemStack.isOf(itemStack2.getItem()) + " componentKeys=" + String.valueOf(treeSet) + (String)(treeSet.contains("minecraft:lore") ? " loreA=" + lz.d(itemStack) + " loreB=" + lz.d(itemStack2) : "");
    }

    String L(int n2) {
        if (n2 == -1) {
            return "cursor server{" + l7.G(this.C, null) + "} local{" + l7.G(this.n.getCursorStack(), null) + "} server/local " + l7.t(this.C, this.n.getCursorStack());
        }
        if (!this.B || n2 < 0 || n2 >= this.v.size()) {
            return "slot=" + n2 + " unavailable";
        }
        Slot slot2 = this.n.getSlot(n2);
        ItemStack itemStack = this.v.get(n2);
        ItemStack itemStack2 = slot2.getStack();
        return "slot=" + n2 + " server{" + l7.G(itemStack, slot2) + "} local{" + l7.G(itemStack2, slot2) + "} server/local " + l7.t(itemStack, itemStack2);
    }

    private static String G(ItemStack itemStack, Slot slot2) {
        MapIdComponent mapIdComponent = itemStack.get(DataComponentTypes.MAP_ID);
        return "map=" + (mapIdComponent == null ? -1 : mapIdComponent.id()) + " count=" + itemStack.getCount() + (String)(slot2 == null ? "" : " limit=" + Math.min(slot2.getMaxItemCount(itemStack), itemStack.getMaxCount()));
    }

    String m(int n2, int n3) {
        Slot slot2 = this.n.getSlot(n2);
        Slot slot3 = this.n.getSlot(n3);
        ItemStack itemStack = this.v.get(n2);
        ItemStack itemStack2 = slot2.getStack();
        return "effectiveLimits(server/local) source=" + Math.min(slot2.getMaxItemCount(itemStack), itemStack.getMaxCount()) + "/" + Math.min(slot2.getMaxItemCount(itemStack2), itemStack2.getMaxCount()) + " destination=" + Math.min(slot3.getMaxItemCount(itemStack), itemStack.getMaxCount()) + "/" + Math.min(slot3.getMaxItemCount(itemStack2), itemStack2.getMaxCount());
    }

    boolean E(MinecraftClient minecraftClient, int n2, int n3, String string) {
        return this.M(minecraftClient, n2, n3, string, false);
    }

    boolean M(MinecraftClient minecraftClient, int n4, int n5, String string, boolean bl) {
        if (this.T || this.A != null) {
            return false;
        }
        if (minecraftClient.interactionManager == null) {
            this.A = "interaction manager unavailable; no replay";
            return false;
        }
        ClientPlayNetworkHandler clientPlayNetworkHandler = minecraftClient.getNetworkHandler();
        PlayerListEntry playerListEntry = clientPlayNetworkHandler == null ? null : clientPlayNetworkHandler.getPlayerListEntry(minecraftClient.player.getUuid());
        this.g.u(playerListEntry == null ? 0 : playerListEntry.getLatency());
        n.i i2 = this.F(minecraftClient, n4, n5, false, bl).Q();
        if (!this.R() || i2 == null || minecraftClient.player.currentScreenHandler != this.n) {
            this.A = "unsafe pre-batch ledger, permission, capacity or vanilla merge";
            return false;
        }
        CardEventLog.debug((String)("SWAP " + string + " batch clicks=" + i2.u() + " source=" + n4 + " destination=" + n5));
        return this.y(n4, n5, i2, string, (n2, n3) -> {
            if (minecraftClient.player.currentScreenHandler != this.n) {
                throw new IllegalStateException("handler lost");
            }
            minecraftClient.interactionManager.clickSlot(this.n.syncId, (int)n2, (int)n3, SlotActionType.PICKUP, minecraftClient.player);
        }, bl);
    }

    boolean V(int n2, int n3, n.i i2, String string, BiConsumer<Integer, Integer> biConsumer) {
        return this.y(n2, n3, i2, string, biConsumer, false);
    }

    boolean y(int n2, int n3, n.i i2, String string, BiConsumer<Integer, Integer> biConsumer, boolean bl) {
        if (this.T || this.A != null || i2 == null || !this.R()) {
            return false;
        }
        ItemStack itemStack = this.v.get(n2);
        ItemStack itemStack2 = this.v.get(n3);
        ItemStack itemStack3 = this.n.getSlot(n2).getStack().copy();
        ItemStack itemStack4 = this.n.getSlot(n3).getStack().copy();
        boolean bl2 = this.M = bl && !itemStack2.isEmpty() && (!ItemStack.areItemsAndComponentsEqual(itemStack, itemStack2) || !ItemStack.areItemsAndComponentsEqual(itemStack3, itemStack4));
        if (this.M && (!ItemStack.areItemsAndComponentsEqual(itemStack, itemStack2) && !lz.h(itemStack, itemStack2) || !ItemStack.areItemsAndComponentsEqual(itemStack3, itemStack4) && !lz.h(itemStack3, itemStack4))) {
            this.A = "worth return policy rejected before clicks; no replay";
            return false;
        }
        if (this.S.isEmpty()) {
            for (ItemStack itemStack5 : this.v) {
                this.S.add(itemStack5.copy());
            }
        }
        this.i.add(n2);
        this.i.add(n3);
        this.D = this.M && i2.u() == 3 ? i2 : null;
        this.Y = this.D == null ? null : biConsumer;
        this.h = this.D == null ? ItemStack.EMPTY : itemStack.copyWithCount(i2.i().q());
        this.S.set(n2, itemStack.copyWithCount(this.D == null ? i2.f().K() : i2.S().K()));
        this.S.set(n3, (itemStack2.isEmpty() ? itemStack : itemStack2).copyWithCount(i2.i().K()));
        this.G = n2;
        this.J = n3;
        this.C("issue " + string + " source=" + n2 + " destination=" + n3 + " clicks=" + i2.u());
        this.a = true;
        this.T = true;
        this.g.u(this.n, n2, n3, this.m);
        return i2.l(n4 -> {
            int n5 = 0;
            int n6;
            this.u = true;
            this.k = n4 == (this.M ? 1 : i2.u() - 1);
            try {
                this.C("click call index=" + n4 + " probe=" + this.k + " revision=" + this.n.getRevision());
                biConsumer.accept(n4 == 1 ? n3 : n2, n4 == 0 ? i2.J() : (n4 == 1 ? 1 : 0));
            }
            catch (RuntimeException runtimeException) {
                this.A = "batch click failed; no replay: " + runtimeException.getClass().getSimpleName();
                boolean bl2d = false;
                return bl2d;
            }
            finally {
                this.k = false;
                this.u = false;
            }
            if (this.M && n4 == 1) {
                return false;
            }
            this.C("click returned index=" + n4);
            int n7 = n4 == 2 ? i2.f().K() : i2.S().K();
            int n8 = n6 = n4 == 0 ? itemStack4.getCount() : i2.i().K();
            int n9 = n4 == 0 ? i2.S().q() : (n5 = n4 == 1 ? i2.i().q() : 0);
            if (!(ItemStack.areEqual(this.n.getSlot(n2).getStack(), itemStack3.copyWithCount(n7)) && ItemStack.areEqual(this.n.getSlot(n3).getStack(), (itemStack4.isEmpty() ? itemStack3 : itemStack4).copyWithCount(n6)) && ItemStack.areEqual(this.n.getCursorStack(), itemStack3.copyWithCount(n5)))) {
                this.A = "batch prediction diverged after click=" + n4 + "; no replay";
                return false;
            }
            return true;
        }) || this.M && this.A == null;
    }

    static final class e {
        private final n.i R;
        private final String G;

        e(n.i i2, String string) {
            this.R = i2;
            this.G = string;
        }




        public n.i Q() {
            return this.R;
        }

        public String e() {
            return this.G;
        }
    }
}


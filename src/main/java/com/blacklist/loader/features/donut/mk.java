/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.m1;
import com.blacklist.loader.features.donut.m2;
import com.blacklist.loader.features.donut.me;
import com.blacklist.loader.features.donut.mj;
import com.blacklist.loader.features.donut.mp;
import com.blacklist.loader.features.donut.mt;
import com.blacklist.loader.features.donut.q;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

public final class mk {
    private static final q i = new q();
    private static final Map<String, Map<Integer, Integer>> F = new HashMap<String, Map<Integer, Integer>>();
    private static final Map<Integer, ItemStack> r = new HashMap<Integer, ItemStack>();
    private static final Map<q.p, Entity> s = new HashMap<q.p, Entity>();
    private static final Map<q.b, x> E = new IdentityHashMap<q.b, x>();
    private static ClientWorld W;
    private static long c;
    private static Map<Integer, m1.w> N;
    private static final Map<Integer, ItemStack> M;
    private static boolean j;
    private static int Z;
    private static int b;
    private static boolean a;

    private static Map<Integer, m1.w> k() {
        Map<Integer, m1.w> map;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || mk.i.O.isEmpty()) {
            N = Map.of();
            M.clear();
            return N;
        }
        int[] nArray = new int[36];
        int[] nArray2 = new int[36];
        for (int i2 = 0; i2 < 36; ++i2) {
            map = minecraftClient.player.getInventory().getStack(i2);
            nArray[i2] = mk.F((ItemStack)((Object)map));
            nArray2[i2] = ((ItemStack)((Object)map)).getCount();
        }
        ArrayList<m1.b> arrayList = new ArrayList<m1.b>();
        for (q.b b3 : mk.i.O) {
            if (b3.j == null || !b3.j.M().equals("inventory") || b3.j.w() >= 36) continue;
            arrayList.add(new m1.b(b3.j.w(), b3.W, b3.o, 1));
        }
        map = m1.t(nArray, nArray2, arrayList, N);
        if (!map.equals(N)) {
            N = map;
            M.clear();
            map.forEach((n2, w10) -> {
                if (w10.T() == 0) {
                    M.put((Integer)n2, ItemStack.EMPTY);
                    return;
                }
                ItemStack itemStack = minecraftClient.player.getInventory().getStack(w10.L().getFirst().A()).copyWithCount(w10.T());
                itemStack.set(DataComponentTypes.field_49646, new MapIdComponent(w10.P()));
                M.put((Integer)n2, itemStack);
            });
        }
        return N;
    }

    public static int I(int n2) {
        if (a) {
            return n2;
        }
        Z = n2;
        b = n2;
        m1.w w10 = mk.k().get(n2);
        if (w10 == null || w10.L().isEmpty()) {
            return n2;
        }
        m1.b b3 = w10.L().getFirst();
        if (b3.A() >= 9) {
            return n2;
        }
        b = b3.A();
        i.Q(mk.b(b3.A()), w10.P());
        return b3.A();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static int p() {
        m1.w w10;
        int n2;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null) {
            return -1;
        }
        int n3 = minecraftClient.player.getInventory().getSelectedSlot();
        if (mt.j().e() || me.z().t()) {
            return n3;
        }
        if (Z < 0 || Z >= 9 || n3 != b) {
            Z = n3;
            b = n3;
        }
        int n4 = n2 = (w10 = mk.k().get(Z)) == null || w10.L().isEmpty() ? Z : w10.L().getFirst().A();
        if (n2 < 9 && n2 != n3) {
            a = true;
            try {
                minecraftClient.player.getInventory().setSelectedSlot(n2);
                b = n2;
            }
            finally {
                a = false;
            }
        }
        return Z;
    }

    public static boolean v() {
        m1.w w10 = mk.k().get(mk.p());
        return w10 == null || w10.T() > 0;
    }

    public static boolean s(boolean bl) {
        if (!mk.v()) {
            return false;
        }
        m1.w w10 = mk.k().get(mk.p());
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return !bl || w10 == null || w10.L().size() == 1 && w10.T() == minecraftClient.player.getMainHandStack().getCount();
    }

    public static boolean M(int n2) {
        m1.w w10 = mk.k().get(n2);
        return w10 != null && w10.L().size() > 1;
    }

    public static void preferHeld() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null) {
            return;
        }
        m1.w w10 = mk.k().get(mk.p());
        if (w10 != null) {
            i.Q(mk.b(minecraftClient.player.getInventory().getSelectedSlot()), w10.P());
        }
    }

    private static int r(int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        for (Slot slot : minecraftClient.player.currentScreenHandler.slots) {
            if (slot.inventory != minecraftClient.player.getInventory() || slot.getIndex() != n2) continue;
            return slot.id;
        }
        return -1;
    }

    private static void s(int n2, int n3, SlotActionType slotActionType) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        minecraftClient.interactionManager.clickSlot(minecraftClient.player.currentScreenHandler.syncId, n2, n3, slotActionType, minecraftClient.player);
        mk.I();
    }

    private static void V(m1.b b4, int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        int n3 = mk.r(b4.A());
        int n4 = minecraftClient.player.getInventory().getStack(b4.A()).getCount();
        i.Q(mk.b(b4.A()), b4.v());
        mk.s(n3, 0, SlotActionType.PICKUP);
        for (int i2 = n2; i2 < n4; ++i2) {
            int n5;
            int n6 = mk.F(minecraftClient.player.currentScreenHandler.getCursorStack());
            long l5 = mk.i.O.stream().filter(b3 -> mk.P().equals(b3.j)).count();
            int n7 = n5 = (long)minecraftClient.player.currentScreenHandler.getCursorStack().getCount() > l5 ? n6 : b4.v();
            if (n5 == b4.v()) {
                for (q.b b5 : mk.i.O) {
                    if (!mk.P().equals(b5.j) || b5.o == b4.v()) continue;
                    n5 = b5.o;
                    break;
                }
            }
            i.Q(mk.P(), n5);
            mk.s(n3, 1, SlotActionType.PICKUP);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void H(MinecraftClient minecraftClient) {
        if (minecraftClient.player == null || minecraftClient.interactionManager == null || mk.i.O.isEmpty() || j || mt.j().e() || mt.j().k() || m2.S().o() || mj.z().B() || mt.j().R() || !minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
            return;
        }
        mk.I();
        for (q.b b4 : mk.i.O) {
            int n2;
            int n3;
            if (b4.j == null || !b4.j.M().equals("inventory") || b4.j.w() >= 36) continue;
            int n4 = b4.j.w();
            int n5 = b4.W;
            int n6 = b4.o;
            ItemStack itemStack = minecraftClient.player.getInventory().getStack(n4);
            if (mk.F(itemStack) != n5 || (n3 = (int)mk.i.O.stream().filter(b3 -> mk.b(n4).equals(b3.j) && b3.W == n5 && b3.o == n6).count()) >= itemStack.getCount()) continue;
            int n7 = -1;
            for (n2 = 0; n2 < 36; ++n2) {
                if (!minecraftClient.player.getInventory().getStack(n2).isEmpty() || mk.r(n2) < 0) continue;
                n7 = n2;
                break;
            }
            if (n7 < 0 || mk.r(n4) < 0) {
                return;
            }
            j = true;
            try {
                mk.s(mk.r(n4), 0, SlotActionType.PICKUP);
                for (n2 = 0; n2 < n3; ++n2) {
                    i.Q(mk.P(), n6);
                    mk.s(mk.r(n7), 1, SlotActionType.PICKUP);
                }
                if (!minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
                    mk.s(mk.r(n4), 0, SlotActionType.PICKUP);
                }
            }
            finally {
                j = false;
            }
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean H(int n2, int n3, int n4, SlotActionType slotActionType) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (j || minecraftClient.player == null || mk.i.O.isEmpty() || mt.j().e() || m2.S().o() || mj.z().B()) {
            return false;
        }
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        if (screenHandler.syncId != n2 || n3 < 0 || n3 >= screenHandler.slots.size()) {
            return false;
        }
        Slot slot = screenHandler.getSlot(n3);
        if (slot.inventory != minecraftClient.player.getInventory() || slot.getIndex() < 0 || slot.getIndex() >= 36) {
            return false;
        }
        mk.I();
        m1.w w10 = mk.k().get(slot.getIndex());
        if (w10 == null) {
            return false;
        }
        if (slotActionType != SlotActionType.PICKUP && slotActionType != SlotActionType.QUICK_MOVE && slotActionType != SlotActionType.THROW) {
            return true;
        }
        j = true;
        try {
            if (!screenHandler.getCursorStack().isEmpty()) {
                if (slotActionType != SlotActionType.PICKUP) {
                    boolean bl = true;
                    return bl;
                }
                ItemStack itemStack = mk.z(screenHandler.getCursorStack());
                int n5 = -1;
                if (w10.P() == mk.F(itemStack)) {
                    for (m1.b object : w10.L()) {
                        if (!ItemStack.areItemsAndComponentsEqual(minecraftClient.player.getInventory().getStack(object.A()), screenHandler.getCursorStack()) || minecraftClient.player.getInventory().getStack(object.A()).getCount() >= screenHandler.getCursorStack().getMaxCount()) continue;
                        n5 = mk.r(object.A());
                        break;
                    }
                }
                if (n5 < 0 && (w10.T() == 0 || w10.P() == mk.F(itemStack))) {
                    for (int i2 = 0; i2 < 36; ++i2) {
                        if (!minecraftClient.player.getInventory().getStack(i2).isEmpty()) continue;
                        n5 = mk.r(i2);
                        break;
                    }
                }
                if (n5 < 0 && w10.P() != mk.F(itemStack) && !w10.L().isEmpty()) {
                    m1.b b3 = w10.L().getFirst();
                    ItemStack n8 = minecraftClient.player.getInventory().getStack(b3.A());
                    if (ItemStack.areItemsAndComponentsEqual(n8, screenHandler.getCursorStack())) {
                        boolean bool = true;
                        return bool;
                    }
                    if (b3.R() == n8.getCount()) {
                        n5 = mk.r(b3.A());
                    }
                }
                if (n5 >= 0) {
                    mk.s(n5, n4, slotActionType);
                }
                boolean bl = true;
                return bl;
            }
            if (w10.L().isEmpty()) {
                boolean bl = true;
                return bl;
            }
            if (slotActionType == SlotActionType.QUICK_MOVE) {
                for (m1.b b4 : w10.L()) {
                    int n5;
                    int n7 = minecraftClient.player.getInventory().getStack(b4.A()).getCount();
                    if (n7 == b4.R()) {
                        i.Q(mk.b(b4.A()), b4.v());
                        mk.s(mk.r(b4.A()), 0, slotActionType);
                        continue;
                    }
                    if (!(screenHandler instanceof Generic3x3ContainerScreenHandler)) continue;
                    int n6 = -1;
                    ItemStack itemStack = minecraftClient.player.getInventory().getStack(b4.A());
                    for (n5 = 0; n5 < 9; ++n5) {
                        ItemStack bool = screenHandler.getSlot(n5).getStack();
                        if (bool.isEmpty() || !ItemStack.areItemsAndComponentsEqual(bool, itemStack) || bool.getCount() + b4.R() > bool.getMaxCount()) continue;
                        n6 = n5;
                        break;
                    }
                    if (n6 < 0) {
                        for (n5 = 0; n5 < 9; ++n5) {
                            if (!screenHandler.getSlot(n5).getStack().isEmpty()) continue;
                            n6 = n5;
                            break;
                        }
                    }
                    if (n6 < 0) continue;
                    mk.V(b4, b4.R());
                    mk.s(n6, 0, SlotActionType.PICKUP);
                    if (screenHandler.getCursorStack().isEmpty()) continue;
                    mk.s(mk.r(b4.A()), 0, SlotActionType.PICKUP);
                }
            } else {
                m1.b b5 = w10.L().getFirst();
                int n9 = slotActionType == SlotActionType.THROW ? (n4 == 0 ? 1 : b5.R()) : Math.min(b5.R(), n4 == 1 ? (w10.T() + 1) / 2 : b5.R());
                mk.V(b5, n9);
                if (slotActionType == SlotActionType.THROW) {
                    mk.s(-999, 0, SlotActionType.PICKUP);
                }
            }
            boolean bl = true;
            return bl;
        }
        finally {
            j = false;
        }
    }

    private static q.p b(int n2) {
        return new q.p("inventory", "", n2);
    }

    private static q.p P() {
        return new q.p("cursor", "", 0);
    }

    private static q.p z(Entity entity2) {
        return new q.p("entity", entity2.getUuidAsString(), 0);
    }

    private static int F(ItemStack itemStack) {
        MapIdComponent mapIdComponent = itemStack.isOf(Items.field_8204) ? itemStack.get(DataComponentTypes.field_49646) : null;
        return mapIdComponent == null ? -1 : mapIdComponent.comp_2315();
    }

    private static void u(Map<q.p, q.j> map, q.p p2, ItemStack itemStack) {
        map.put(p2, new q.j(mk.F(itemStack), itemStack.getCount()));
        if (mk.F(itemStack) >= 0) {
            r.put(mk.F(itemStack), itemStack.copyWithCount(1));
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private static String N(MinecraftClient minecraftClient) {
        mp mp2 = mp.c();
        if (minecraftClient.player == null) return null;
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        if (!(screenHandler instanceof Generic3x3ContainerScreenHandler)) return null;
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
        if (mp2.A() != generic3x3ContainerScreenHandler.syncId) return null;
        String string = mp2.d();
        return string;
    }

    private static Map<q.p, q.j> v(MinecraftClient minecraftClient) {
        Object object;
        LinkedHashMap<q.p, q.j> linkedHashMap = new LinkedHashMap<q.p, q.j>();
        if (minecraftClient.player == null || minecraftClient.world == null) {
            return linkedHashMap;
        }
        for (int i2 = 0; i2 < minecraftClient.player.getInventory().size(); ++i2) {
            mk.u(linkedHashMap, mk.b(i2), minecraftClient.player.getInventory().getStack(i2));
        }
        mk.u(linkedHashMap, mk.P(), minecraftClient.player.currentScreenHandler.getCursorStack());
        String string2 = mk.N(minecraftClient);
        if (string2 != null) {
            Iterator<Map.Entry<q.p, Entity>> iterator = F.computeIfAbsent(string2, string -> new HashMap());
            for (int i3 = 0; i3 < 9; ++i3) {
                object = minecraftClient.player.currentScreenHandler.getSlot(i3).getStack();
                mk.u(linkedHashMap, new q.p("stock", string2, i3), (ItemStack)object);
                if (mk.F((ItemStack)object) < 0) continue;
                iterator.put(mk.F((ItemStack)object), i3);
            }
        }
        for (Entity entity2 : minecraftClient.world.getEntities()) {
            ItemStack itemStack;
            if (!(entity2 instanceof ItemFrameEntity) && !(entity2 instanceof ItemEntity)) continue;
            object = mk.z(entity2);
            s.put((q.p)object, entity2);
            if (entity2 instanceof ItemFrameEntity) {
                ItemFrameEntity itemFrameEntity = (ItemFrameEntity)entity2;
                itemStack = itemFrameEntity.getHeldItemStack();
            } else {
                itemStack = ((ItemEntity)entity2).getStack();
            }
            mk.u(linkedHashMap, (q.p)object, itemStack);
        }
        for (Map.Entry<q.p, Entity> entry : s.entrySet()) {
            if (!entry.getValue().isRemoved()) continue;
            mk.u(linkedHashMap, entry.getKey(), ItemStack.EMPTY);
        }
        return linkedHashMap;
    }

    public static void s() {
        i.t();
        F.clear();
        r.clear();
        s.clear();
        E.clear();
        c = Long.MIN_VALUE;
        N = Map.of();
        M.clear();
        Z = -1;
        b = -1;
    }

    public static void tick(MinecraftClient minecraftClient) {
        if (W != minecraftClient.world) {
            mk.s();
            W = minecraftClient.world;
        }
        if (minecraftClient.player != null && minecraftClient.world != null && minecraftClient.world.getTime() != c) {
            c = minecraftClient.world.getTime();
            if (!mk.i.O.isEmpty()) {
                i.Z(mk.v(minecraftClient));
            }
            E.keySet().retainAll(mk.i.O);
            mk.p();
        }
    }

    public static void I() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        mk.tick(minecraftClient);
        if (minecraftClient.player != null && minecraftClient.world != null && !mk.i.O.isEmpty()) {
            i.Z(mk.v(minecraftClient));
        }
    }

    public static boolean Y(MinecraftClient minecraftClient) {
        PlayerInput playerInput = minecraftClient.player.input.playerInput;
        return !minecraftClient.player.isOnGround() || minecraftClient.player.getVelocity().horizontalLengthSquared() > 1.0E-6 || playerInput.comp_3159() || playerInput.comp_3160() || playerInput.comp_3161() || playerInput.comp_3162() || playerInput.comp_3163() || minecraftClient.options.forwardKey.isPressed() || minecraftClient.options.backKey.isPressed() || minecraftClient.options.leftKey.isPressed() || minecraftClient.options.rightKey.isPressed() || minecraftClient.options.jumpKey.isPressed();
    }

    public static boolean h(mt mt2, int n2, int n3) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        mk.tick(minecraftClient);
        String string2 = mt2.h();
        if (string2 == null || n2 < 0 || minecraftClient.player == null) {
            return false;
        }
        ItemStack itemStack = minecraftClient.player.getInventory().getStack(n2);
        int n4 = mk.F(itemStack);
        int n5 = mt2.w(n3);
        if (n4 < 0 || n5 < 0 || n4 == n5) {
            return false;
        }
        Map map = F.computeIfAbsent(string2, string -> new HashMap());
        for (int i2 = 1; i2 <= 10; ++i2) {
            int n6 = mt2.w(i2);
            int n7 = mt2.K(i2);
            if (n7 < 0) {
                n7 = mt2.J(i2);
            }
            if (n6 < 0 || n7 < 0 || n7 >= 9) continue;
            map.putIfAbsent(n6, n7);
        }
        ItemStack bool = itemStack.copyWithCount(1);
        bool.set(DataComponentTypes.field_49646, new MapIdComponent(n5));
        r.putIfAbsent(n5, bool);
        i.C(string2, n4, n5, mk.b(n2), mk.v(minecraftClient));
        return true;
    }

    private static ItemStack D(q.p p2, ItemStack itemStack) {
        q.b b3 = i.r(p2, mk.F(itemStack));
        if (b3 == null) {
            return null;
        }
        x x2 = E.get(b3);
        if (x2 != null && ItemStack.areEqual(x2.e(), itemStack)) {
            return x2.k();
        }
        ItemStack bool = itemStack.copy();
        bool.set(DataComponentTypes.field_49646, new MapIdComponent(b3.o));
        E.put(b3, new x(itemStack.copy(), bool));
        return bool;
    }

    public static ItemStack U(int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || n2 < 0 || n2 >= minecraftClient.player.getInventory().size() || mk.i.O.isEmpty()) {
            return null;
        }
        mk.tick(minecraftClient);
        if (n2 < 36) {
            mk.k();
            return M.get(n2);
        }
        return mk.D(mk.b(n2), minecraftClient.player.getInventory().getStack(n2));
    }

    public static ItemStack D(String string, ItemStack itemStack) {
        mk.tick(MinecraftClient.getInstance());
        for (q.b b3 : mk.i.O) {
            if (b3.j == null || b3.r() || b3.W != mk.F(itemStack)) continue;
            Entity entity2 = s.get(b3.j);
            if ((!b3.j.M().equals("inventory") || !string.equals("inventory[" + b3.j.w() + "]")) && (!(entity2 instanceof ItemFrameEntity) || !string.equals("item_frame[" + entity2.getId() + "]"))) continue;
            return mk.D(b3.j, itemStack);
        }
        return itemStack;
    }

    public static ItemStack z(ItemStack itemStack) {
        mk.tick(MinecraftClient.getInstance());
        ItemStack bool = mk.D(mk.P(), itemStack);
        return bool == null ? itemStack : bool;
    }

    public static ItemStack N(Entity entity2, ItemStack itemStack) {
        if (mk.i.O.isEmpty()) {
            return itemStack;
        }
        mk.tick(MinecraftClient.getInstance());
        ItemStack bool = mk.D(mk.z(entity2), itemStack);
        if (bool == null && mk.F(itemStack) >= 0) {
            mk.I();
            bool = mk.D(mk.z(entity2), itemStack);
        }
        return bool == null ? itemStack : bool;
    }

    public static ItemStack g(Slot slot) {
        int n2;
        Map.Entry entry2;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || slot == null) {
            return null;
        }
        if (slot.inventory == minecraftClient.player.getInventory()) {
            return mk.U(slot.getIndex());
        }
        String string = mk.N(minecraftClient);
        if (string == null || slot.id < 0 || slot.id >= 9 || mk.i.O.isEmpty()) {
            return null;
        }
        mk.tick(minecraftClient);
        Map map = F.getOrDefault(string, Map.of());
        ItemStack itemStack = slot.getStack();
        int n3 = mk.F(itemStack);
        if (n3 < 0) {
            for (Map.Entry entry2 : map.entrySet()) {
                if ((Integer)entry2.getValue() != slot.id || i.l(string, (Integer)entry2.getKey()) <= 0) continue;
                n3 = (Integer)entry2.getKey();
                break;
            }
        }
        int n4 = n2 = map.getOrDefault(n3, -1) == slot.id ? i.l(string, n3) : 0;
        if (n2 == 0) {
            return null;
        }
        Map.Entry entry3 = entry2 = itemStack.isEmpty() ? r.get(n3) : itemStack;
        if (entry2 == null) {
            return null;
        }
        int n5 = Math.max(0, itemStack.getCount() + n2);
        return n5 == 0 ? ItemStack.EMPTY : ((ItemStack)((Object)entry2)).copyWithCount(n5);
    }

    public static void G(int n2, int n3) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.player.currentScreenHandler.syncId != n2 || n3 < 0 || n3 >= 9) {
            return;
        }
        String string = mk.N(minecraftClient);
        if (string == null) {
            return;
        }
        mk.I();
        i.v(new q.p("stock", string, n3));
    }

    public static void o(int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.player.currentScreenHandler.syncId != n2 || mk.N(minecraftClient) == null) {
            return;
        }
        mk.I();
        i.Q();
    }

    static {
        c = Long.MIN_VALUE;
        N = Map.of();
        M = new HashMap<Integer, ItemStack>();
        Z = -1;
        b = -1;
    }

    private static final class x {
        private final ItemStack C;
        private final ItemStack N;

        private x(ItemStack itemStack, ItemStack bool) {
            this.C = itemStack;
            this.N = bool;
        }




        public ItemStack e() {
            return this.C;
        }

        public ItemStack k() {
            return this.N;
        }
    }
}


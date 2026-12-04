/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.ma;
import com.blacklist.loader.features.donut.x;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;

public final class m9 {
    private static ScreenHandler l;
    private static Object E;
    private static Object w;
    private static List<p> s;
    private static List<ItemStack> U;
    private static ItemStack a;
    private static ItemStack j;
    private static Runnable B;
    private static Runnable z;
    private static String m;
    private static int N;
    private static int h;
    private static boolean d;

    private m9() {
    }

    public static boolean a() {
        return l != null;
    }

    public static boolean T() {
        return d;
    }

    public static void t(Runnable runnable) {
        if (m9.a() && !d) {
            return;
        }
        boolean bl = d;
        d = true;
        try {
            runnable.run();
        }
        finally {
            d = bl;
        }
    }

    public static int P(int n2) {
        return n2 == 40 ? 45 : (n2 < 9 ? n2 + 36 : n2);
    }

    public static List<p> p(int n2, int n3, int n4, int n5) {
        if (n2 == n3 || n4 <= 0 || n4 > n5 || n5 > 64) {
            throw new IllegalArgumentException("Invalid backing transfer");
        }
        ArrayList<p> arrayList = new ArrayList<p>();
        arrayList.add(new p(m9.P(n2), 0, SlotActionType.PICKUP));
        if (n4 == n5) {
            arrayList.add(new p(m9.P(n3), 0, SlotActionType.PICKUP));
        } else {
            for (int i2 = 0; i2 < n4; ++i2) {
                arrayList.add(new p(m9.P(n3), 1, SlotActionType.PICKUP));
            }
            arrayList.add(new p(m9.P(n2), 0, SlotActionType.PICKUP));
        }
        return arrayList;
    }

    public static boolean N(String string, List<p> list, Runnable runnable, Runnable runnable2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.player != null && m9.P(minecraftClient.player.playerScreenHandler, string, list, runnable, runnable2);
    }

    public static boolean P(ScreenHandler screenHandler, String string, List<p> list, Runnable runnable, Runnable runnable2) {
        return m9.t(screenHandler, string, list, ItemStack.EMPTY, runnable, runnable2);
    }

    public static boolean t(ScreenHandler screenHandler, String string, List<p> list, ItemStack itemStack, Runnable runnable, Runnable runnable2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (m9.a() || list.isEmpty() || list.size() > 132 || minecraftClient.player == null || minecraftClient.interactionManager == null || minecraftClient.player.currentScreenHandler != screenHandler || !screenHandler.getCursorStack().isEmpty()) {
            return false;
        }
        l = screenHandler;
        E = minecraftClient.player;
        w = minecraftClient.world;
        s = List.copyOf(list);
        h = 0;
        N = 0;
        B = runnable;
        z = runnable2;
        m = string;
        j = itemStack.copy();
        m9.L();
        BlacklistLog.debug((String)"FakeSpawner", (String)"Transaction started: {} clicks={} container={}", (Object[])new Object[]{string, list.size(), m9.l.syncId});
        return true;
    }

    private static void L() {
        U = m9.l.slots.stream().map(slot -> slot.getStack().copy()).toList();
        a = l.getCursorStack().copy();
    }

    static boolean K(ScreenHandler screenHandler, List<ItemStack> list, ItemStack itemStack) {
        if (screenHandler.slots.size() != list.size() || !ItemStack.areEqual(screenHandler.getCursorStack(), itemStack)) {
            return false;
        }
        for (int i2 = 0; i2 < list.size(); ++i2) {
            if (ItemStack.areEqual(screenHandler.getSlot(i2).getStack(), list.get(i2))) continue;
            return false;
        }
        return true;
    }

    public static void Y() {
        if (m9.a() && !m9.K(l, U, a)) {
            m9.E("server inventory correction");
        }
        x.R();
    }

    public static void tick() {
        if (!m9.a()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player != E || minecraftClient.world != w || minecraftClient.player.currentScreenHandler != l || !minecraftClient.player.isAlive() || !ma.Q().K()) {
            m9.E("owner or container changed");
            return;
        }
        if (++h > 200 || !m9.K(l, U, a)) {
            m9.E(h > 200 ? "timeout" : "inventory changed");
            return;
        }
        if (N == s.size()) {
            if (!ItemStack.areEqual(l.getCursorStack(), j)) {
                m9.E("unexpected cursor at completion");
                return;
            }
            Runnable runnable = B;
            BlacklistLog.debug((String)"FakeSpawner", (String)"Transaction predicted complete: {} clicks={}", (Object[])new Object[]{m, N});
            m9.H();
            if (runnable != null) {
                runnable.run();
            }
            x.R();
            return;
        }
        for (int i2 = 0; i2 < 4 && N < s.size(); ++i2) {
            p p2 = s.get(N++);
            d = true;
            try {
                minecraftClient.interactionManager.clickSlot(m9.l.syncId, p2.p, p2.L, p2.X, minecraftClient.player);
            }
            finally {
                d = false;
            }
            m9.L();
            x.R();
        }
    }

    public static void E(String string) {
        if (!m9.a()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Runnable runnable = z;
        boolean bl = minecraftClient.player == E && minecraftClient.world == w && minecraftClient.player.currentScreenHandler == l;
        BlacklistLog.debug((String)"FakeSpawner", (String)"Transaction cancelled: {} step={}/{} reason={}; native cursor recovery={}", (Object[])new Object[]{m, N, s.size(), string, bl});
        m9.H();
        if (bl) {
            minecraftClient.player.closeHandledScreen();
        }
        if (runnable != null) {
            runnable.run();
        }
        x.R();
    }

    private static void H() {
        l = null;
        w = null;
        E = null;
        s = List.of();
        U = List.of();
        a = j = ItemStack.EMPTY;
        z = null;
        B = null;
        m = null;
        h = 0;
        N = 0;
    }

    static {
        s = List.of();
        U = List.of();
        a = ItemStack.EMPTY;
        j = ItemStack.EMPTY;
    }

    public static final class p {
        private final int p;
        private final int L;
        private final SlotActionType X;

        public p(int n2, int n3, SlotActionType slotActionType) {
            this.p = n2;
            this.L = n3;
            this.X = slotActionType;
        }




        public int M() {
            return this.p;
        }

        public int Z() {
            return this.L;
        }

        public SlotActionType K() {
            return this.X;
        }
    }
}


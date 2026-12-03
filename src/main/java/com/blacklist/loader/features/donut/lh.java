/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.m3;
import com.blacklist.loader.features.donut.t;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

public final class lh {
    private static final lh S = new lh();
    private final List<Integer> i = new ArrayList<Integer>();
    private final List<Integer> A = new ArrayList<Integer>();
    private final Deque<s> y = new ArrayDeque<s>();
    private final Map<Integer, Integer> a = new HashMap<Integer, Integer>();
    private Map<Integer, Integer> R;
    private Map<String, Integer> Y = new HashMap<String, Integer>();
    private g r = g.k;
    private int q = -1;
    private boolean I;
    private boolean x;
    private int P;

    private lh() {
    }

    public static lh S() {
        return S;
    }

    public void w(MinecraftClient minecraftClient, m3 m32) {
        int n2;
        if (!this.I) {
            this.W(minecraftClient);
        }
        s s10 = (n2 = this.w() + this.y.size()) == 0 ? s.o : (n2 == 1 ? s.h : (this.r == g.b ? s.h : s.o));
        this.y.addLast(s10);
        if (m32.v()) {
            return;
        }
        int n3 = this.q;
        this.f(m32);
        if (n2 >= 2 && s10 == s.h && this.r == g.b && t.e().X) {
            int n4 = this.q = n3 >= 1 ? n3 : this.R(m32);
            if (this.q >= 1) {
                m32.W(this.q);
                this.x = true;
            }
        }
    }

    public void j(MinecraftClient minecraftClient, m3 m32, boolean bl) {
        if (!bl || minecraftClient == null || minecraftClient.player == null) {
            this.I(m32);
            return;
        }
        if (m32.v()) {
            return;
        }
        Map<Integer, Integer> map = this.c(minecraftClient);
        Map<String, Integer> map2 = this.b(minecraftClient);
        if (this.R == null) {
            this.R = new HashMap<Integer, Integer>(map);
            this.Y = new HashMap<String, Integer>(map2);
            return;
        }
        if (this.I && !this.y.isEmpty()) {
            for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
                int n2 = Math.max(0, entry.getValue() - this.R.getOrDefault(entry.getKey(), 0));
                while (n2-- > 0 && !this.y.isEmpty()) {
                    int n3 = this.w(minecraftClient, m32, entry.getKey(), map2);
                    if (n3 < 1 || n3 > 9) continue;
                    this.a(this.y.removeFirst(), n3, entry.getKey());
                }
            }
        }
        this.R = new HashMap<Integer, Integer>(map);
        this.Y = new HashMap<String, Integer>(map2);
        this.z(m32, map);
        this.o(m32);
    }

    private void z(m3 m32, Map<Integer, Integer> map) {
        if (this.w() <= 0) {
            this.P = 0;
            return;
        }
        int n2 = 0;
        for (Map.Entry<Integer, Integer> entry : this.a.entrySet()) {
            int n3 = map.getOrDefault(entry.getKey(), 0);
            n2 += Math.min(entry.getValue(), n3);
        }
        int n4 = this.P = n2 <= 0 ? this.P + 1 : 0;
        if (this.P >= 6) {
            this.T(m32, map);
        }
    }

    public void e(m3 m32) {
        this.f(m32);
        this.r = switch (this.r.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> g.b;
            case 1 -> g.k;
        };
        this.o(m32);
    }

    public void a(String string, m3 m32) {
        g g10;
        if (string == null) {
            return;
        }
        switch (string.trim().toLowerCase(Locale.ROOT)) {
            case "player": {
                g g11 = g.k;
                break;
            }
            case "dealer": {
                g g11 = g.b;
                break;
            }
            case "off": {
                g g11 = g.k;
                break;
            }
            default: {
                g g11 = g10 = null;
            }
        }
        if (g10 != null && g10 != this.r) {
            this.f(m32);
            this.r = g10;
            this.o(m32);
        }
    }

    private void o(m3 m32) {
        if (m32.v() || !this.y.isEmpty()) {
            return;
        }
        if (this.r != g.b || this.w() < 2 || !t.e().X) {
            this.q = -1;
        } else if (this.q < 1) {
            this.q = this.R(m32);
        }
    }

    private void W(MinecraftClient minecraftClient) {
        m3.c().G();
        this.i.clear();
        this.A.clear();
        this.a.clear();
        this.q = -1;
        this.y.clear();
        this.P = 0;
        this.I = true;
        this.x = false;
        if (minecraftClient != null && minecraftClient.player != null) {
            this.R = this.c(minecraftClient);
            this.Y = this.b(minecraftClient);
        }
    }

    private void a(s s10, int n2, int n3) {
        m3.c().K(n2, n3);
        if (s10 == s.o) {
            this.i.add(n2);
        } else {
            this.A.add(n2);
        }
        this.a.merge(n3, 1, Integer::sum);
        this.x = false;
        this.q = -1;
    }

    private int R(m3 m32) {
        int n2 = lh.N(this.i);
        int n3 = lh.N(this.A);
        if (n2 > 9 || n3 >= 9) {
            return -1;
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        int n4 = -1;
        for (int i2 = 1; i2 <= 9; ++i2) {
            int n5;
            if (m32.d(i2) == null || (n5 = n3 + i2) > 9) continue;
            if (n2 >= 1 && n5 >= n2) {
                arrayList.add(i2);
            }
            if (n5 > n4) {
                n4 = n5;
                arrayList2.clear();
                arrayList2.add(i2);
                continue;
            }
            if (n5 != n4) continue;
            arrayList2.add(i2);
        }
        if (!arrayList.isEmpty()) {
            return (Integer)arrayList.get(ThreadLocalRandom.current().nextInt(arrayList.size()));
        }
        return arrayList2.isEmpty() ? -1 : (Integer)arrayList2.get(ThreadLocalRandom.current().nextInt(arrayList2.size()));
    }

    private void f(m3 m32) {
        if (m32 != null) {
            m32.U();
        }
        this.x = false;
        this.q = -1;
    }

    private void I(m3 m32) {
        m32.G();
        this.f(m32);
        this.i.clear();
        this.A.clear();
        this.a.clear();
        this.R = null;
        this.Y.clear();
        this.y.clear();
        this.P = 0;
        this.I = false;
    }

    private Map<Integer, Integer> c(MinecraftClient minecraftClient) {
        HashMap<Integer, Integer> hashMap = new HashMap<Integer, Integer>();
        for (int i2 = 0; i2 < minecraftClient.player.getInventory().size(); ++i2) {
            lh.i(hashMap, minecraftClient.player.getInventory().getStack(i2));
        }
        if (minecraftClient.player.currentScreenHandler != null) {
            lh.i(hashMap, minecraftClient.player.currentScreenHandler.getCursorStack());
        }
        return hashMap;
    }

    private static void i(Map<Integer, Integer> map, ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204)) {
            return;
        }
        MapIdComponent mapIdComponent = itemStack.getComponents().get(DataComponentTypes.field_49646);
        if (mapIdComponent != null) {
            map.merge(mapIdComponent.comp_2315(), itemStack.getCount(), Integer::sum);
        }
    }

    private Map<String, Integer> b(MinecraftClient minecraftClient) {
        HashMap<String, Integer> hashMap = new HashMap<String, Integer>();
        for (int i2 = 0; i2 < minecraftClient.player.getInventory().size(); ++i2) {
            MapIdComponent mapIdComponent;
            ItemStack itemStack = minecraftClient.player.getInventory().getStack(i2);
            if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204) || (mapIdComponent = itemStack.getComponents().get(DataComponentTypes.field_49646)) == null) continue;
            hashMap.put("inventory[" + i2 + "]#" + mapIdComponent.comp_2315(), itemStack.getCount());
        }
        return hashMap;
    }

    private int w(MinecraftClient minecraftClient, m3 m32, int n2, Map<String, Integer> map) {
        MapIdComponent mapIdComponent;
        ItemStack itemStack;
        int n3;
        for (n3 = 0; n3 < minecraftClient.player.getInventory().size(); ++n3) {
            itemStack = minecraftClient.player.getInventory().getStack(n3);
            if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204)) continue;
            mapIdComponent = itemStack.getComponents().get(DataComponentTypes.field_49646);
            String string = "inventory[" + n3 + "]";
            String string2 = string + "#" + n2;
            if (mapIdComponent == null || mapIdComponent.comp_2315() != n2 || map.getOrDefault(string2, 0) <= this.Y.getOrDefault(string2, 0)) continue;
            return m32.y(string, itemStack);
        }
        for (n3 = 0; n3 < minecraftClient.player.getInventory().size(); ++n3) {
            itemStack = minecraftClient.player.getInventory().getStack(n3);
            if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204) || (mapIdComponent = itemStack.getComponents().get(DataComponentTypes.field_49646)) == null || mapIdComponent.comp_2315() != n2) continue;
            return m32.y("inventory[" + n3 + "]", itemStack);
        }
        return -1;
    }

    private void T(m3 m32, Map<Integer, Integer> map) {
        this.f(m32);
        this.i.clear();
        this.A.clear();
        this.a.clear();
        this.y.clear();
        this.P = 0;
        this.I = false;
        this.R = new HashMap<Integer, Integer>(map);
        this.Y = this.b(MinecraftClient.getInstance());
    }

    private String t(List<Integer> list) {
        if (list.isEmpty()) {
            return "-";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (int n2 : list) {
            if (!stringBuilder.isEmpty()) {
                stringBuilder.append(", ");
            }
            stringBuilder.append(n2);
        }
        stringBuilder.append(" = ").append(lh.N(list));
        if (lh.N(list) > 9) {
            stringBuilder.append(" BUST");
        }
        return stringBuilder.toString();
    }

    private int w() {
        return this.a.values().stream().mapToInt(Integer::intValue).sum();
    }

    private static int N(List<Integer> list) {
        int n2 = 0;
        for (int n3 : list) {
            n2 += n3;
        }
        return n2;
    }

    public int r() {
        return lh.N(this.i);
    }

    public int l() {
        return lh.N(this.A);
    }

    public String e() {
        return this.t(this.i);
    }

    public String Q() {
        return this.t(this.A);
    }

    public int p() {
        return this.q;
    }

    public int A() {
        int n2 = m3.c().t();
        return n2 >= 1 ? n2 : this.q;
    }

    public String X() {
        return this.r.name().toLowerCase(Locale.ROOT);
    }

    private static enum g {

        k,
        b;

    }

    public static enum s {

        o,
        h;

    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.log.BaccaratTraceLog
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.lo;
import com.blacklist.loader.features.donut.mn;
import com.blacklist.rig.log.BaccaratTraceLog;
import com.blacklist.rig.log.CardEventLog;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

public final class ml {
    private static final ml L = new ml();
    private final List<Integer> B = new ArrayList<Integer>();
    private final List<Integer> E = new ArrayList<Integer>();
    private final Deque<y> C = new ArrayDeque<y>();
    private final Map<Integer, Integer> M = new HashMap<Integer, Integer>();
    private final Map<Integer, Integer> f = new HashMap<Integer, Integer>();
    private Map<Integer, Integer> d = new HashMap<Integer, Integer>();
    private int Q = -1;
    private Map<Integer, Integer> g;
    private Map<String, Integer> w = new HashMap<String, Integer>();
    private b t = b.P;
    private int P;
    private int S = -1;
    private boolean yV;
    private boolean l;
    private boolean h;
    private boolean K;
    private final ArrayDeque<Integer> J = new ArrayDeque();

    private ml() {
    }

    public static ml W() {
        return L;
    }

    public void o(MinecraftClient minecraftClient, mn mn2, y y2) {
        BaccaratTraceLog.log((String)("DISP side=" + String.valueOf((Object)y2) + " roundActive=" + this.yV + " roundComplete=" + this.l + " dealtCards=" + this.P + " pending=" + String.valueOf(this.C) + " target=" + String.valueOf((Object)this.t) + " enabled=" + lo.F().q));
        if (!this.yV || this.l) {
            this.l(minecraftClient);
        }
        if (mn2.v()) {
            this.C.addLast(y2);
            return;
        }
        if (this.K) {
            if (!mn2.P() && !this.J.isEmpty()) {
                mn2.W(this.J.removeFirst());
            }
            if (mn2.P()) {
                BaccaratTraceLog.log((String)("PRESET draw side=" + String.valueOf((Object)y2) + " value=" + mn2.t() + " left=" + String.valueOf(this.J)));
                this.C.addLast(y2);
                return;
            }
            this.K = false;
            CardEventLog.game((String)"Baccarat", (String)"Preset used up; the automatic plan resumes");
        }
        this.w(mn2);
        if (lo.F().q && this.t != b.P && this.P >= 3 && this.Z(y2) >= 1) {
            this.S = this.P(mn2, y2);
            if (this.S >= 1) {
                mn2.W(this.S);
                this.h = true;
            }
        }
        this.C.addLast(y2);
    }

    public void t(MinecraftClient minecraftClient, mn mn2, boolean bl) {
        if (!bl || minecraftClient == null || minecraftClient.player == null) {
            this.S(mn2);
            return;
        }
        Map<Integer, Integer> map = this.H(minecraftClient);
        Map<String, Integer> map2 = this.J(minecraftClient);
        if (this.g == null) {
            this.g = new HashMap<Integer, Integer>(map);
            this.w = new HashMap<String, Integer>(map2);
            return;
        }
        if (mn2.v()) {
            BaccaratTraceLog.log((String)("HOLD swapBusy=" + mn2.e() + " defer=" + mn2.f()));
            return;
        }
        if (this.yV && !this.C.isEmpty()) {
            for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
                int n2 = Math.max(0, entry.getValue() - this.g.getOrDefault(entry.getKey(), 0));
                while (n2-- > 0 && !this.C.isEmpty()) {
                    int n3 = this.S(minecraftClient, mn2, entry.getKey(), map2);
                    int n4 = this.h && this.S >= 1 && n3 < 1 ? this.S : n3;
                    BaccaratTraceLog.log((String)("TICK mapId=" + String.valueOf(entry.getKey()) + " physical=" + n3 + " chosen=" + n4 + " pending=" + String.valueOf(this.C) + " prev=" + String.valueOf(this.g.getOrDefault(entry.getKey(), 0)) + " cur=" + String.valueOf(entry.getValue())));
                    if (n4 >= 1 && n4 <= 9) {
                        this.S(this.C.removeFirst(), n4, entry.getKey());
                        continue;
                    }
                    BaccaratTraceLog.log((String)("DROPPED mapId=" + String.valueOf(entry.getKey()) + " value=" + n4 + " (consumed added but pending side not removed)"));
                }
            }
        }
        this.g = new HashMap<Integer, Integer>(map);
        this.w = new HashMap<String, Integer>(map2);
        if (this.P > 0 && this.E(minecraftClient)) {
            this.H(mn2, map);
        }
    }

    public void y(mn mn2) {
        this.w(mn2);
        this.t = switch (this.t.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> b.F;
            case 1 -> b.x;
            case 2 -> b.P;
        };
    }

    public void j(String string, mn mn2) {
        b b3;
        if (string == null) {
            return;
        }
        switch (string.trim().toLowerCase(Locale.ROOT)) {
            case "player": {
                b b4 = b.F;
                break;
            }
            case "banker": {
                b b4 = b.x;
                break;
            }
            case "off": {
                b b4 = b.P;
                break;
            }
            default: {
                b b4 = b3 = null;
            }
        }
        if (b3 != null && b3 != this.t) {
            this.w(mn2);
            this.t = b3;
        }
    }

    private void l(MinecraftClient minecraftClient) {
        mn.g().G();
        this.B.clear();
        this.E.clear();
        this.M.clear();
        this.f.clear();
        this.d.clear();
        this.Q = -1;
        this.P = 0;
        this.S = -1;
        this.C.clear();
        this.yV = true;
        this.l = false;
        this.h = false;
        if (minecraftClient != null && minecraftClient.player != null) {
            this.g = this.H(minecraftClient);
            this.w = this.J(minecraftClient);
        }
    }

    private void S(y y2, int n2, int n3) {
        mn.g().K(n2, n3);
        BaccaratTraceLog.log((String)("RECORD side=" + String.valueOf((Object)y2) + " value=" + n2 + " mapId=" + n3 + " player=" + String.valueOf(this.B) + " banker=" + String.valueOf(this.E)));
        if (y2 == com.blacklist.loader.features.donut.ml.y.C) {
            this.B.add(n2);
        } else {
            this.E.add(n2);
        }
        this.M.merge(n3, 1, Integer::sum);
        ++this.P;
        this.l = this.A();
        this.h = false;
        this.S = -1;
    }

    private boolean A() {
        if (this.B.size() < 2 || this.E.size() < 2) {
            return false;
        }
        int n2 = ml.M(this.B);
        int n3 = ml.M(this.E);
        if (this.B.size() == 2 && this.E.size() == 2) {
            if (n2 >= 8 || n3 >= 8) {
                return true;
            }
            return n2 > 5 && n3 > 5;
        }
        boolean bl = this.B.size() >= 3 || n2 > 5;
        boolean bl2 = this.E.size() >= 3 || n3 > 5;
        return bl && bl2;
    }

    private int Z(y y2) {
        return y2 == com.blacklist.loader.features.donut.ml.y.C ? this.B.size() : this.E.size();
    }

    private int P(mn mn2, y y2) {
        int n2 = Integer.MIN_VALUE;
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        ArrayList<Integer> arrayList3 = new ArrayList<Integer>();
        for (int i2 = 1; i2 <= 9; ++i2) {
            if (mn2.d(i2) == null) continue;
            int n3 = this.w(mn2, y2, i2);
            if (n3 >= 100) {
                arrayList2.add(i2);
            } else if (n3 == 50) {
                arrayList3.add(i2);
            }
            if (n3 > n2) {
                n2 = n3;
                arrayList.clear();
                arrayList.add(i2);
                continue;
            }
            if (n3 != n2) continue;
            arrayList.add(i2);
        }
        if (!arrayList2.isEmpty()) {
            return (Integer)arrayList2.get(ThreadLocalRandom.current().nextInt(arrayList2.size()));
        }
        if (!arrayList3.isEmpty()) {
            return (Integer)arrayList3.get(ThreadLocalRandom.current().nextInt(arrayList3.size()));
        }
        return arrayList.isEmpty() ? -1 : (Integer)arrayList.get(ThreadLocalRandom.current().nextInt(arrayList.size()));
    }

    private int w(mn mn2, y y2, int n2) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>(this.B);
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>(this.E);
        if (y2 == com.blacklist.loader.features.donut.ml.y.C) {
            arrayList.add(n2);
        } else {
            arrayList2.add(n2);
        }
        int n3 = this.U(mn2, arrayList, arrayList2);
        if (arrayList.size() == 2 && arrayList2.size() == 2) {
            int n4;
            int n5 = n4 = this.t == b.F ? ml.M(arrayList) - ml.M(arrayList2) : ml.M(arrayList2) - ml.M(arrayList);
            if ((y2 == com.blacklist.loader.features.donut.ml.y.C && this.t == b.F || y2 == com.blacklist.loader.features.donut.ml.y.W && this.t == b.x) && n4 > 0) {
                n3 += 1000 + n4;
            }
        }
        return n3;
    }

    private int U(mn mn2, List<Integer> list, List<Integer> list2) {
        if (list.size() < 2 || list2.size() < 2) {
            return this.t(ml.M(list), ml.M(list2));
        }
        int n2 = ml.M(list);
        int n3 = ml.M(list2);
        if (list.size() == 2 && list2.size() == 2) {
            if (n2 >= 8 || n3 >= 8) {
                return this.t(n2, n3);
            }
            if (n2 <= 5) {
                return this.P(mn2, list, list2, com.blacklist.loader.features.donut.ml.y.C);
            }
            if (n3 <= 5) {
                return this.P(mn2, list, list2, com.blacklist.loader.features.donut.ml.y.W);
            }
            return this.t(n2, n3);
        }
        if (list.size() >= 3 && list2.size() == 2 && n3 <= 5) {
            return this.P(mn2, list, list2, com.blacklist.loader.features.donut.ml.y.W);
        }
        return this.t(n2, n3);
    }

    private int P(mn mn2, List<Integer> list, List<Integer> list2, y y2) {
        int n2 = Integer.MIN_VALUE;
        for (int i2 = 1; i2 <= 9; ++i2) {
            if (mn2.d(i2) == null) continue;
            ArrayList<Integer> arrayList = new ArrayList<Integer>(list);
            ArrayList<Integer> arrayList2 = new ArrayList<Integer>(list2);
            if (y2 == com.blacklist.loader.features.donut.ml.y.C) {
                arrayList.add(i2);
            } else {
                arrayList2.add(i2);
            }
            n2 = Math.max(n2, this.U(mn2, arrayList, arrayList2));
        }
        return n2 == Integer.MIN_VALUE ? this.t(ml.M(list), ml.M(list2)) : n2;
    }

    private int t(int n2, int n3) {
        int n4;
        int n5 = n4 = this.t == b.F ? n2 - n3 : n3 - n2;
        if (n4 > 0) {
            return 100 + n4;
        }
        if (n4 == 0) {
            return 50;
        }
        return n4;
    }

    public boolean E(mn mn2, int n2, int n3) {
        if (this.t == b.P || n2 < 1 || n3 < 1) {
            return true;
        }
        y y2 = this.C.peekFirst();
        if (y2 == null) {
            return true;
        }
        int n4 = this.w(mn2, y2, n2);
        int n5 = this.w(mn2, y2, n3);
        boolean bl = n4 < 100 && (n5 >= 100 || n4 < 50 && n5 == 50);
        BaccaratTraceLog.log((String)("SWAP_DECISION side=" + String.valueOf((Object)y2) + " target=" + String.valueOf((Object)this.t) + " real=" + n2 + " armed=" + n3 + " realScore=" + n4 + " armedScore=" + n5 + " swap=" + bl));
        return bl;
    }

    public boolean c(mn mn2, int[] nArray) {
        if (mn2 == null || nArray == null || nArray.length == 0) {
            return false;
        }
        if (mn2.v()) {
            return false;
        }
        this.w(mn2);
        for (int n2 : nArray) {
            if (mn2.d(n2) == null) continue;
            this.J.addLast(n2);
        }
        if (this.J.isEmpty()) {
            return false;
        }
        mn2.W(this.J.removeFirst());
        this.K = mn2.P();
        if (!this.K) {
            this.J.clear();
        }
        return this.K;
    }

    public String presetText() {
        if (!this.K) {
            return "";
        }
        StringBuilder stringBuilder = new StringBuilder();
        int n2 = mn.g().t();
        if (n2 >= 1) {
            stringBuilder.append(n2);
        }
        for (int n3 : this.J) {
            stringBuilder.append(stringBuilder.isEmpty() ? "" : " ").append(n3);
        }
        return stringBuilder.toString();
    }

    private void w(mn mn2) {
        this.K = false;
        this.J.clear();
        if (mn2 != null) {
            mn2.U();
        }
        this.h = false;
        this.S = -1;
    }

    private void S(mn mn2) {
        mn2.G();
        this.w(mn2);
        this.B.clear();
        this.E.clear();
        this.M.clear();
        this.f.clear();
        this.d.clear();
        this.Q = -1;
        this.g = null;
        this.w.clear();
        this.C.clear();
        this.P = 0;
        this.yV = false;
        this.l = false;
    }

    private Map<Integer, Integer> H(MinecraftClient minecraftClient) {
        HashMap<Integer, Integer> hashMap = new HashMap<Integer, Integer>();
        for (int i2 = 0; i2 < minecraftClient.player.getInventory().size(); ++i2) {
            ml.h(hashMap, minecraftClient.player.getInventory().getStack(i2));
        }
        if (minecraftClient.player.currentScreenHandler != null) {
            ml.h(hashMap, minecraftClient.player.currentScreenHandler.getCursorStack());
        }
        return hashMap;
    }

    private static void h(Map<Integer, Integer> map, ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204)) {
            return;
        }
        MapIdComponent mapIdComponent = itemStack.getComponents().get(DataComponentTypes.field_49646);
        if (mapIdComponent != null) {
            map.merge(mapIdComponent.comp_2315(), itemStack.getCount(), Integer::sum);
        }
    }

    private Map<String, Integer> J(MinecraftClient minecraftClient) {
        HashMap<String, Integer> hashMap = new HashMap<String, Integer>();
        for (int i2 = 0; i2 < minecraftClient.player.getInventory().size(); ++i2) {
            MapIdComponent mapIdComponent;
            ItemStack itemStack = minecraftClient.player.getInventory().getStack(i2);
            if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204) || (mapIdComponent = itemStack.getComponents().get(DataComponentTypes.field_49646)) == null) continue;
            hashMap.put("inventory[" + i2 + "]#" + mapIdComponent.comp_2315(), itemStack.getCount());
        }
        return hashMap;
    }

    private int S(MinecraftClient minecraftClient, mn mn2, int n2, Map<String, Integer> map) {
        MapIdComponent mapIdComponent;
        ItemStack itemStack;
        int n3;
        for (n3 = 0; n3 < minecraftClient.player.getInventory().size(); ++n3) {
            itemStack = minecraftClient.player.getInventory().getStack(n3);
            if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204)) continue;
            mapIdComponent = itemStack.getComponents().get(DataComponentTypes.field_49646);
            String string = "inventory[" + n3 + "]";
            String string2 = string + "#" + n2;
            if (mapIdComponent == null || mapIdComponent.comp_2315() != n2 || map.getOrDefault(string2, 0) <= this.w.getOrDefault(string2, 0)) continue;
            return mn2.y(string, itemStack);
        }
        for (n3 = 0; n3 < minecraftClient.player.getInventory().size(); ++n3) {
            itemStack = minecraftClient.player.getInventory().getStack(n3);
            if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204) || (mapIdComponent = itemStack.getComponents().get(DataComponentTypes.field_49646)) == null || mapIdComponent.comp_2315() != n2) continue;
            return mn2.y("inventory[" + n3 + "]", itemStack);
        }
        return -1;
    }

    private boolean E(MinecraftClient minecraftClient) {
        Object object = minecraftClient.player.currentScreenHandler;
        if (!(object instanceof Generic3x3ContainerScreenHandler)) {
            this.Q = -1;
            this.d.clear();
            return false;
        }
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)object;
        object = new HashMap();
        for (Slot object2 : generic3x3ContainerScreenHandler.slots) {
            if (object2 == null || object2.inventory instanceof PlayerInventory) continue;
            ml.h((Map<Integer, Integer>)object, object2.getStack());
        }
        if (generic3x3ContainerScreenHandler.syncId != this.Q) {
            this.Q = generic3x3ContainerScreenHandler.syncId;
            this.d = object;
            return false;
        }
        for (Map.Entry entry : object.entrySet()) {
            int n2;
            if (!this.M.containsKey(entry.getKey()) || (n2 = Math.max(0, (Integer)entry.getValue() - this.d.getOrDefault(entry.getKey(), 0))) <= 0) continue;
            this.f.merge((Integer)entry.getKey(), n2, Integer::sum);
        }
        this.d = object;
        for (Map.Entry entry : this.M.entrySet()) {
            if (this.f.getOrDefault(entry.getKey(), 0) >= (Integer)entry.getValue()) continue;
            return false;
        }
        return true;
    }

    private void H(mn mn2, Map<Integer, Integer> map) {
        this.w(mn2);
        this.B.clear();
        this.E.clear();
        this.M.clear();
        this.f.clear();
        this.d.clear();
        this.Q = -1;
        this.C.clear();
        this.P = 0;
        this.yV = false;
        this.l = false;
        this.g = new HashMap<Integer, Integer>(map);
        this.w = this.J(MinecraftClient.getInstance());
    }

    private static int M(List<Integer> list) {
        int n2 = 0;
        for (int n3 : list) {
            n2 += n3;
        }
        return Math.floorMod(n2, 10);
    }

    public int V() {
        return ml.M(this.B);
    }

    public int C() {
        return ml.M(this.E);
    }

    public int X() {
        return this.S;
    }

    public int K() {
        return this.P;
    }

    public String c() {
        return this.t.name().toLowerCase(Locale.ROOT);
    }

    private static enum b {

        P,
        F,
        x;

    }

    public static enum y {

        C,
        W;

    }
}


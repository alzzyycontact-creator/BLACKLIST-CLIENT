/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.RigTable
 *  com.blacklist.rig.log.AppLog
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.mj;
import com.blacklist.loader.features.donut.mp;
import com.blacklist.loader.features.donut.mt;
import com.blacklist.rig.RigTable;
import com.blacklist.rig.log.AppLog;
import com.blacklist.rig.log.CardEventLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

public final class ly {
    private static final ly O = new ly();
    private static final AppLog I = AppLog.get((String)"BJAssistant");
    private final List<List<Integer>> P = new ArrayList<List<Integer>>();
    private final List<Integer> p = new ArrayList<Integer>();
    private int w = 1;
    private int A;
    private d G;
    private int U = -1;
    private Map<Integer, Integer> n;
    private Map<Integer, Integer> Z = new HashMap<Integer, Integer>();
    private Map<Integer, Integer> l = new HashMap<Integer, Integer>();
    private int h;
    private d M = d.L;
    private final long H = System.currentTimeMillis();
    private int a;
    private int F;
    private int f;
    private boolean x;
    private boolean B;
    private boolean R = true;
    private boolean X;
    private long i;
    private int m;
    private int L = -1;

    private ly() {
    }

    public static ly P() {
        return O;
    }

    public void K(boolean bl) {
        this.X = bl;
    }

    public void R(MinecraftClient minecraftClient) {
        this.X(minecraftClient, false);
    }

    public void X(MinecraftClient minecraftClient, boolean bl) {
        if (!this.x) {
            mt.z().G();
            this.P.clear();
            this.p.clear();
            this.m = 0;
            this.L = -1;
            this.U = -1;
            this.a = 0;
            this.F = 0;
            this.x = true;
            this.B = bl;
            if (this.n == null && minecraftClient != null && minecraftClient.player != null) {
                this.n = this.a(minecraftClient);
                this.Z = new HashMap<Integer, Integer>(this.n);
                this.l = new HashMap<Integer, Integer>(this.n);
                this.h = 0;
            }
        }
        ++this.f;
    }

    public void f(MinecraftClient minecraftClient, mt mt2, boolean bl) {
        int n2;
        if (!bl || minecraftClient == null || minecraftClient.player == null) {
            this.T();
            return;
        }
        if (mt2 != null && mt2.v()) {
            return;
        }
        Map<Integer, Integer> map = this.a(minecraftClient);
        if (!map.equals(this.l)) {
            this.l = new HashMap<Integer, Integer>(map);
            this.h = 0;
        } else {
            ++this.h;
        }
        if (this.n == null) {
            this.n = new HashMap<Integer, Integer>(map);
            this.Z = new HashMap<Integer, Integer>(map);
            this.l = new HashMap<Integer, Integer>(map);
            return;
        }
        if (!this.x) {
            this.n = new HashMap<Integer, Integer>(map);
            this.Z = new HashMap<Integer, Integer>(map);
            this.l = new HashMap<Integer, Integer>(map);
            this.a = 0;
            this.F = 0;
            return;
        }
        int n3 = this.e(map);
        if (this.h >= 2 && n3 > this.a) {
            n2 = n3 - this.a;
            int n4 = Math.min(n2, this.f);
            if (n2 > n4) {
                CardEventLog.debug((String)("BJ hand ignored duplicate map-count rise=" + n2 + " activations=" + this.f));
            }
            if (n4 != 0) {
                int n5 = 0;
                for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
                    int n6 = Math.max(0, entry.getValue() - this.Z.getOrDefault(entry.getKey(), 0));
                    while (n6-- > 0 && n5 < n4) {
                        int n7 = this.t(minecraftClient, mt2, entry.getKey());
                        if (n7 < 1 || n7 > 10) continue;
                        mt2.K(n7, entry.getKey());
                        this.m(n7);
                        --this.f;
                        ++n5;
                        this.Z.merge(entry.getKey(), 1, Integer::sum);
                    }
                    if (n5 < n4) continue;
                    break;
                }
                if (n5 > 0) {
                    this.a += n5;
                }
            }
        }
        int n8 = this.F = n3 <= 0 && !mj.z().G() ? this.F + 1 : 0;
        if (this.m > 0 && this.F >= 1 && this.F % 5 == 1) {
            I.debug("BJ {} reset-watch dealtCards={} extras={} emptyHandTicks={} busy={}", new Object[]{this.l(), this.m, n3, this.F, mt2 != null && mt2.v()});
        }
        if (this.m > 0 && this.F >= 6) {
            I.debug("BJ {} round reset (cards returned)", new Object[]{this.l()});
            this.P.clear();
            this.p.clear();
            this.m = 0;
            this.L = -1;
            this.U = -1;
            this.n = new HashMap<Integer, Integer>(map);
            this.Z = new HashMap<Integer, Integer>(map);
            this.l = new HashMap<Integer, Integer>(map);
            this.a = 0;
            this.F = 0;
            this.f = 0;
            this.x = false;
            if (this.M != d.L || this.A != 0) {
                this.M = d.L;
                this.A = 0;
                CardEventLog.game((String)"Blackjack", (String)"Round over; side reset to hand 1");
            }
        }
        if (mj.z().r()) {
            this.u();
        }
        if (this.m >= (n2 = this.w * 2 + 1) && this.M == d.R) {
            int[] nArray = this.I(mt2);
            if (nArray == null) {
                this.L = -1;
                this.U = -1;
            } else {
                this.L = nArray[0];
                this.U = nArray[1];
            }
        } else {
            this.L = -1;
            this.U = -1;
        }
        this.A(mt2);
    }

    public boolean r(int n2, int n3) {
        if (this.M != d.R) {
            return true;
        }
        if (this.P.isEmpty()) {
            return true;
        }
        int n4 = this.V();
        if (n4 < 0) {
            return false;
        }
        if (n4 < 2 || n2 < 1 || n3 < 1) {
            return true;
        }
        int n5 = ly.k(this.p, (int)n2).v;
        return n5 < 17 || n5 > 21 || n5 <= n4;
    }

    private void A(mt mt2) {
        if (mt2 == null || mt2.v() || !this.X) {
            return;
        }
        if (this.L >= 1) {
            int n2 = mt2.t();
            if (n2 != this.L || mt2.q(1) != this.U) {
                mt2.F(this.L, this.U);
                CardEventLog.debug((String)("SRIG " + this.l() + " armed plan rec=" + String.valueOf(this.U >= 1 ? this.L + "->" + this.U : Integer.valueOf(this.L))));
            }
        } else if (mt2.P()) {
            mt2.U();
            CardEventLog.debug((String)("SRIG " + this.l() + " cleared plan (no recommendation)"));
        }
    }

    private void m(int n2) {
        int n3 = this.w;
        if (this.m < n3) {
            this.e(this.m, n2);
        } else if (this.m == n3) {
            this.p.add(n2);
        } else if (this.m <= n3 * 2) {
            this.e(this.m - n3 - 1, n2);
        } else if (this.M == d.L) {
            this.e(this.A, n2);
        } else {
            this.p.add(n2);
        }
        ++this.m;
    }

    private void e(int n2, int n3) {
        while (this.P.size() <= n2) {
            this.P.add(new ArrayList());
        }
        this.P.get(n2).add(n3);
    }

    private int[] I(mt mt2) {
        int[] nArray;
        int n2;
        int n3;
        ArrayList<Integer> arrayList;
        int n4;
        int n5;
        int n6;
        List<Integer> list;
        boolean bl = this.M == d.R;
        List<Integer> list2 = list = bl ? this.p : this.J();
        if (list.isEmpty()) {
            return null;
        }
        int n7 = n6 = bl ? this.V() : ly.v(this.p).v;
        if (bl && n6 < 0) {
            return null;
        }
        if (bl && ly.v(list).v >= 17) {
            return null;
        }
        int n8 = -1;
        int n9 = -1;
        for (n5 = 1; n5 <= 10; ++n5) {
            if (mt2.d(n5) == null || (n4 = ly.k(list, (int)n5).v) > 21 || n4 < 17) continue;
            if (n4 > n6 && n8 < 0) {
                n8 = n5;
                continue;
            }
            if (n4 != n6 || n9 >= 0) continue;
            n9 = n5;
        }
        if (n8 >= 1) {
            return new int[]{n8, -1};
        }
        for (n5 = 1; n5 <= 10; ++n5) {
            if (mt2.d(n5) == null || (n4 = ly.k(list, (int)n5).v) > 21 || bl && n4 >= 17) continue;
            arrayList = new ArrayList<Integer>(list);
            arrayList.add(n5);
            for (n3 = 1; n3 <= 10; ++n3) {
                if (mt2.d(n3) == null || (n2 = ly.k(arrayList, (int)n3).v) > 21 || n2 < 17 || n2 <= n6) continue;
                return new int[]{n5, n3};
            }
        }
        if (n9 >= 1) {
            return new int[]{n9, -1};
        }
        for (n5 = 1; n5 <= 10; ++n5) {
            if (mt2.d(n5) == null || (n4 = ly.k(list, (int)n5).v) > 21 || bl && n4 >= 17) continue;
            arrayList = new ArrayList<Integer>(list);
            arrayList.add(n5);
            for (n3 = 1; n3 <= 10; ++n3) {
                if (mt2.d(n3) == null || (n2 = ly.k(arrayList, (int)n3).v) > 21 || n2 < 17 || n2 != n6) continue;
                return new int[]{n5, n3};
            }
        }
        int n10 = n5 = bl ? this.u(mt2, list, n6) : this.R(mt2, list, n6);
        if (n5 >= 1) {
            int[] nArray2 = new int[2];
            nArray2[0] = n5;
            nArray = nArray2;
            nArray2[1] = -1;
        } else {
            nArray = null;
        }
        return nArray;
    }

    private List<Integer> J() {
        if (this.A < 0 || this.A >= this.P.size()) {
            return new ArrayList<Integer>();
        }
        return this.P.get(this.A);
    }

    private int R(mt mt2, List<Integer> list, int n2) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        for (int i2 = 1; i2 <= 10; ++i2) {
            int n3;
            if (mt2.d(i2) == null || (n3 = ly.k(list, (int)i2).v) > 21) continue;
            if (n3 > n2) {
                arrayList.add(i2);
                continue;
            }
            if (n3 != n2) continue;
            arrayList2.add(i2);
        }
        if (!arrayList.isEmpty()) {
            return (Integer)arrayList.get(ThreadLocalRandom.current().nextInt(arrayList.size()));
        }
        if (!arrayList2.isEmpty()) {
            return (Integer)arrayList2.get(ThreadLocalRandom.current().nextInt(arrayList2.size()));
        }
        return this.p(mt2, list);
    }

    private int a() {
        int n2 = 0;
        for (List<Integer> list : this.P) {
            n2 = Math.max(n2, ly.v(list).v);
        }
        return n2;
    }

    private void u() {
        int n2 = -1;
        for (int i2 = 0; i2 < this.w && n2 < 0; ++i2) {
            if (i2 < this.P.size() && ly.v(this.P.get((int)i2)).v >= 17) continue;
            n2 = i2;
        }
        if (n2 >= 0) {
            this.A = n2;
        }
        this.M = this.G != null ? this.G : (n2 < 0 ? d.R : d.L);
    }

    private int V() {
        int n2 = -1;
        for (List<Integer> list : this.P) {
            int n3 = ly.v(list).v;
            if (n3 > 21) continue;
            n2 = Math.max(n2, n3);
        }
        return n2;
    }

    private int u(mt mt2, List<Integer> list, int n2) {
        int n3;
        int n4;
        int n5 = ly.v(list).v;
        if (n5 >= 17) {
            return -1;
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        for (int i2 = 1; i2 <= 10; ++i2) {
            if (mt2.d(i2) == null || (n4 = ly.k(list, (int)i2).v) > 21 || n4 < 17) continue;
            if (n4 > n2) {
                for (n3 = 0; n3 < 6; ++n3) {
                    arrayList.add(i2);
                }
                continue;
            }
            if (n4 != n2) continue;
            arrayList2.add(i2);
        }
        if (!arrayList.isEmpty()) {
            Iterator iterator = arrayList2.iterator();
            while (iterator.hasNext()) {
                n4 = (Integer)iterator.next();
                arrayList.add(n4);
            }
            return (Integer)arrayList.get(ThreadLocalRandom.current().nextInt(arrayList.size()));
        }
        if (n5 < 17) {
            ArrayList<Integer> arrayList3 = new ArrayList<Integer>();
            for (n4 = 1; n4 <= 10; ++n4) {
                if (mt2.d(n4) == null) continue;
                n3 = ly.k(list, (int)n4).v;
                int n6 = n3 == 16 ? 6 : (n3 == 15 ? 4 : (n3 == 14 ? 2 : 0));
                for (int i3 = 0; i3 < n6; ++i3) {
                    arrayList3.add(n4);
                }
            }
            if (!arrayList3.isEmpty()) {
                return (Integer)arrayList3.get(ThreadLocalRandom.current().nextInt(arrayList3.size()));
            }
        }
        if (!arrayList2.isEmpty()) {
            return (Integer)arrayList2.get(ThreadLocalRandom.current().nextInt(arrayList2.size()));
        }
        return this.p(mt2, list);
    }

    private int p(mt mt2, List<Integer> list) {
        int n2 = -1;
        int n3 = -1;
        for (int i2 = 1; i2 <= 10; ++i2) {
            int n4;
            if (mt2.d(i2) == null || (n4 = ly.k(list, (int)i2).v) > 21 || n4 <= n3) continue;
            n3 = n4;
            n2 = i2;
        }
        return n2;
    }

    private Map<Integer, Integer> a(MinecraftClient minecraftClient) {
        HashMap<Integer, Integer> hashMap = new HashMap<Integer, Integer>();
        mj mj2 = mj.z();
        for (int i2 = 0; i2 < minecraftClient.player.getInventory().size(); ++i2) {
            ItemStack itemStack2 = minecraftClient.player.getInventory().getStack(i2);
            int n2 = mj2.T(i2, itemStack2);
            if (n2 >= itemStack2.getCount()) continue;
            this.e(hashMap, n2 == 0 ? itemStack2 : itemStack2.copyWithCount(itemStack2.getCount() - n2));
        }
        if (minecraftClient.world != null) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                if (entity instanceof ItemFrameEntity) {
                    ItemFrameEntity itemFrameEntity = (ItemFrameEntity)entity;
                    this.e(hashMap, itemFrameEntity.getHeldItemStack());
                    continue;
                }
                if (!(entity instanceof ItemEntity)) continue;
                ItemEntity itemEntity = (ItemEntity)entity;
                this.e(hashMap, itemEntity.getStack());
            }
        }
        return hashMap;
    }

    private void e(Map<Integer, Integer> map, ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204)) {
            return;
        }
        MapIdComponent mapIdComponent = itemStack.getComponents().get(DataComponentTypes.field_49646);
        if (mapIdComponent != null && this.S(mapIdComponent) >= 1) {
            map.merge(mapIdComponent.comp_2315(), itemStack.getCount(), Integer::sum);
        }
    }

    private int S(MapIdComponent mapIdComponent) {
        mj mj2 = mj.z();
        if (this.B && mj2.hasImportedTemplates()) {
            return mj2.x(mapIdComponent.comp_2315());
        }
        return mt.z().y(mapIdComponent);
    }

    private int t(MinecraftClient minecraftClient, mt mt2, int n2) {
        Object object;
        for (int i2 = 0; i2 < minecraftClient.player.getInventory().size(); ++i2) {
            ItemStack itemStack2 = minecraftClient.player.getInventory().getStack(i2);
            if (itemStack2 == null || itemStack2.isEmpty() || !itemStack2.isOf(Items.field_8204) || (object = itemStack2.getComponents().get(DataComponentTypes.field_49646)) == null || ((MapIdComponent)object).comp_2315() != n2) continue;
            if (mp.c().p(RigTable.BLACKJACK_FO)) {
                return this.S((MapIdComponent)object);
            }
            if (mj.z().r()) {
                return mt2.y((MapIdComponent)object);
            }
            return mt2.y("inventory[" + i2 + "]", itemStack2);
        }
        if (minecraftClient.world != null) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                MapIdComponent mapIdComponent;
                ItemStack itemStack;
                if (!(entity instanceof ItemFrameEntity) || (itemStack = ((ItemFrameEntity)(object = (ItemFrameEntity)entity)).getHeldItemStack()) == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204) || (mapIdComponent = itemStack.getComponents().get(DataComponentTypes.field_49646)) == null || mapIdComponent.comp_2315() != n2) continue;
                if (mp.c().p(RigTable.BLACKJACK_FO)) {
                    return this.S(mapIdComponent);
                }
                if (mj.z().r()) {
                    return mt2.y(mapIdComponent);
                }
                return mt2.y("item_frame[" + ((Entity)object).getId() + "]", itemStack);
            }
        }
        return -1;
    }

    private int e(Map<Integer, Integer> map) {
        int n2 = 0;
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            n2 += Math.max(0, entry.getValue() - this.n.getOrDefault(entry.getKey(), 0));
        }
        return n2;
    }

    private void T() {
        mt.z().G();
        this.P.clear();
        this.p.clear();
        this.n = null;
        this.Z.clear();
        this.l.clear();
        this.h = 0;
        this.a = 0;
        this.F = 0;
        this.f = 0;
        this.x = false;
        this.B = false;
        this.m = 0;
        this.L = -1;
        this.U = -1;
    }

    public int n() {
        return this.a();
    }

    public int z() {
        return ly.v(this.p).v;
    }

    public boolean i() {
        return this.M == d.R;
    }

    public int I(boolean[] blArray) {
        if (this.i() || this.m < this.w * 2 + 1 || this.f > 0) {
            return -1;
        }
        List<Integer> list = this.J();
        int n2 = ly.v(list).v;
        return n2 >= 12 && n2 < 17 ? ly.e(list, blArray) : -1;
    }

    public boolean y(int n2, int n3) {
        return ly.C(this.J(), n2, n3);
    }

    public static boolean C(List<Integer> list, int n2, int n3) {
        if (list.isEmpty() || n2 < 1 || n2 > 10 || n3 < 1 || n3 > 10) {
            return false;
        }
        int n4 = ly.k(list, (int)n2).v;
        int n5 = ly.k(list, (int)n3).v;
        return n5 <= 21 && (n4 < 17 || n5 >= 17);
    }

    public static int e(List<Integer> list, boolean[] blArray) {
        if (list.isEmpty() || blArray.length < 11) {
            return -1;
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        for (int i2 = 1; i2 <= 10; ++i2) {
            if (!blArray[i2]) continue;
            int n2 = ly.k(list, (int)i2).v;
            if (n2 >= 17 && n2 <= 21) {
                arrayList.add(i2);
                continue;
            }
            if (n2 >= 17) continue;
            arrayList2.add(i2);
        }
        ArrayList<Integer> arrayList3 = arrayList.isEmpty() ? arrayList2 : arrayList;
        return arrayList3.isEmpty() ? -1 : (Integer)arrayList3.get(ThreadLocalRandom.current().nextInt(arrayList3.size()));
    }

    public int D(boolean[] blArray) {
        if (!this.i() || this.m < this.w * 2 + 1 || this.f > 0) {
            return -1;
        }
        int n2 = 0;
        for (List<Integer> list : this.P) {
            int n3 = ly.v(list).v;
            if (n3 > 21) continue;
            n2 = Math.max(n2, n3);
        }
        return ly.w(n2, this.p, blArray);
    }

    public static int w(int n2, List<Integer> list, boolean[] blArray) {
        int n3;
        int n4;
        int n5 = ly.v(list).v;
        if (n2 < 2 || n2 > 21 || list.isEmpty() || blArray.length < 11 || n5 >= 17) {
            return -1;
        }
        if (n2 >= 18) {
            for (int i2 = 1; i2 <= 10; ++i2) {
                if (!blArray[i2] || ly.k(list, (int)i2).v != 17) continue;
                return i2;
            }
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        int n6 = -1;
        int n7 = 21;
        for (n4 = 1; n4 <= 10; ++n4) {
            if (!blArray[n4]) continue;
            n3 = ly.k(list, (int)n4).v;
            if (n3 > n7) {
                n6 = n4;
                n7 = n3;
            }
            if (n3 < 24) continue;
            arrayList.add(n4);
        }
        int n8 = n4 = arrayList.isEmpty() ? n6 : (Integer)arrayList.get(ThreadLocalRandom.current().nextInt(arrayList.size()));
        if (n4 > 0 && (n5 < 12 || n5 > 15)) {
            return n4;
        }
        n3 = -1;
        int n9 = -1;
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        ArrayList<Integer> arrayList3 = new ArrayList<Integer>();
        boolean[] blArray2 = (boolean[])blArray.clone();
        for (int i3 = 1; i3 <= 10; ++i3) {
            int n10;
            if (!blArray2[i3] || (n10 = ly.k(list, (int)i3).v) >= 17) continue;
            blArray2[i3] = false;
            ArrayList<Integer> arrayList4 = new ArrayList<Integer>(list);
            arrayList4.add(i3);
            if (ly.q(arrayList4, blArray2)) {
                if (n10 >= 12) {
                    arrayList2.add(i3);
                }
                if (n10 > n5) {
                    arrayList3.add(i3);
                }
                if (n10 > n9) {
                    n3 = i3;
                    n9 = n10;
                }
            }
            blArray2[i3] = true;
        }
        if (n4 > 0) {
            if (!arrayList3.isEmpty() && ThreadLocalRandom.current().nextBoolean()) {
                return (Integer)arrayList3.get(ThreadLocalRandom.current().nextInt(arrayList3.size()));
            }
            return n4;
        }
        return arrayList2.isEmpty() ? n3 : (Integer)arrayList2.get(ThreadLocalRandom.current().nextInt(arrayList2.size()));
    }

    private static boolean q(List<Integer> list, boolean[] blArray) {
        for (int i2 = 1; i2 <= 10; ++i2) {
            if (!blArray[i2]) continue;
            int n2 = ly.k(list, (int)i2).v;
            if (n2 > 21) {
                return true;
            }
            if (n2 >= 17) continue;
            blArray[i2] = false;
            ArrayList<Integer> arrayList = new ArrayList<Integer>(list);
            arrayList.add(i2);
            boolean bl = ly.q(arrayList, blArray);
            blArray[i2] = true;
            if (!bl) continue;
            return true;
        }
        return false;
    }

    public boolean E() {
        for (List<Integer> list : this.P) {
            if (!ly.v(list).S) continue;
            return true;
        }
        return false;
    }

    public boolean h() {
        return ly.v(this.p).S;
    }

    public int t() {
        return this.w;
    }

    public int e(int n2) {
        if (n2 < 0 || n2 >= this.P.size()) {
            return 0;
        }
        return ly.v(this.P.get((int)n2)).v;
    }

    public int I(int n2) {
        if (n2 < 0 || n2 >= this.P.size()) {
            return 0;
        }
        return ly.v(this.P.get((int)n2)).S ? 1 : 0;
    }

    public void setHandCount(int n2) {
        int n3 = Math.max(1, Math.min(3, n2));
        if (this.w == n3) {
            return;
        }
        this.w = n3;
        this.T();
        this.A = 0;
    }

    public void b() {
        this.L = -1;
        this.U = -1;
        if (this.M == d.R) {
            this.M = d.L;
            this.A = 0;
        } else {
            int n2 = this.A + 1;
            if (n2 >= this.w) {
                this.M = d.R;
            } else {
                this.A = n2;
            }
        }
    }

    public void L(String string) {
        if ("dealer".equalsIgnoreCase(string)) {
            this.M = d.R;
        } else if ("player".equalsIgnoreCase(string)) {
            this.M = d.L;
            this.A = 0;
        }
    }

    public void selectHand(int n2) {
        int n3;
        d d2 = n2 < 0 ? d.R : d.L;
        int n4 = n3 = n2 < 0 ? this.A : Math.min(n2, this.w - 1);
        if (d2 == this.M && n3 == this.A) {
            return;
        }
        this.M = d2;
        this.A = n3;
        this.L = -1;
        this.U = -1;
    }

    public int selectedHand() {
        return this.M == d.R ? -1 : this.A;
    }

    public void setForceOnlySide(String string) {
        this.G = "player".equalsIgnoreCase(string) ? d.L : ("dealer".equalsIgnoreCase(string) ? d.R : null);
    }

    public boolean p() {
        return this.G == null;
    }

    public String U() {
        if (this.M == d.R) {
            return "Dealer";
        }
        return this.w == 1 ? "Player" : "Hand " + (this.A + 1);
    }

    public String handText(int n2) {
        if (n2 < 0) {
            return this.p.isEmpty() ? "-" : ly.e(this.p);
        }
        if (n2 >= this.P.size() || this.P.get(n2).isEmpty()) {
            return "-";
        }
        return ly.e(this.P.get(n2));
    }

    private static String e(List<Integer> list) {
        n n2 = ly.v(list);
        return n2.v + (n2.v > 21 ? " bust" : (n2.S ? " soft" : ""));
    }

    public String Z() {
        return switch (this.M.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "HAND " + (this.A + 1);
            case 1 -> "DEALER";
        };
    }

    public String l() {
        return switch (this.M.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "hand-" + this.A;
            case 1 -> "dealer";
        };
    }

    public int s() {
        return this.L;
    }

    public int L() {
        return this.U;
    }

    public String X() {
        if (this.L < 1) {
            return "-1";
        }
        return this.g();
    }

    public String B() {
        return this.L < 1 ? "none" : this.g();
    }

    private String g() {
        StringBuilder stringBuilder = new StringBuilder(ly.A(this.L));
        if (this.U >= 1) {
            stringBuilder.append(" -> ").append(ly.A(this.U));
        }
        return stringBuilder.toString();
    }

    private static String A(int n2) {
        return switch (n2) {
            case 1 -> "A";
            case 10 -> "10";
            default -> String.valueOf(n2);
        };
    }

    public int H() {
        return this.m;
    }

    public int F() {
        return this.f;
    }

    public boolean o() {
        return this.R;
    }

    private static n k(List<Integer> list, int n2) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>(list);
        arrayList.add(n2);
        return ly.v(arrayList);
    }

    private static n v(List<Integer> list) {
        int n2 = 0;
        int n3 = 0;
        for (int n4 : list) {
            if (n4 == 1) {
                ++n3;
                n2 += 11;
                continue;
            }
            n2 += Math.min(10, Math.max(2, n4));
        }
        while (n2 > 21 && n3 > 0) {
            n2 -= 10;
            --n3;
        }
        return new n(n2, n3 > 0);
    }

    private static enum d {

        L,
        R;

    }

    private static final class n {
        private final int v;
        private final boolean S;

        private n(int n2, boolean bl) {
            this.v = n2;
            this.S = bl;
        }




        public int e() {
            return this.v;
        }

        public boolean U() {
            return this.S;
        }
    }
}


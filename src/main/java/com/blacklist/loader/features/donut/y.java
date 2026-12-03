/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.e;
import com.blacklist.loader.features.donut.i;
import com.blacklist.loader.features.donut.k;
import com.blacklist.loader.features.donut.mo;
import com.blacklist.loader.features.donut.s;
import com.blacklist.rig.log.CardEventLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

final class y {
    final BlockPos[] r = new BlockPos[2];
    private final ItemStack[][] k = new ItemStack[2][10];
    private final int[][] W = new int[2][9];
    private final int[] X = new int[]{0, 0};
    private final int[] E = new int[]{0, 0};
    private final boolean[] G = new boolean[]{false, false};
    private final boolean[] c = new boolean[]{false, false};
    private final int[] B = new int[]{-1, -1};
    private final int[] u = new int[]{-1, -1};
    private final Set<UUID> j = new HashSet<UUID>();
    private final Set<UUID> I = new HashSet<UUID>();
    private final Set<Integer> L = new HashSet<Integer>();
    private final mo N = new mo();
    private final List<Map<Integer, Integer>> d = List.of(new HashMap(), new HashMap());
    private Generic3x3ContainerScreenHandler K;
    private int l = -1;
    private final Map<Integer, Integer> p = new HashMap<Integer, Integer>();
    private final Map<Integer, Integer> m = new HashMap<Integer, Integer>();
    boolean y = true;
    private boolean f = true;
    private boolean v;
    private final Set<ItemStack> w = Collections.newSetFromMap(new WeakHashMap());
    private ClientWorld e;

    y() {
        for (Object[] objectArray : this.k) {
            Arrays.fill(objectArray, ItemStack.EMPTY);
        }
    }

    void T(MinecraftClient minecraftClient, s s10, BlockPos blockPos, BlockPos blockPos2) {
        boolean bl = this.e != minecraftClient.world || this.f != s10.s || !Objects.equals(this.r[0], blockPos) || !Objects.equals(this.r[1], blockPos2);
        this.f = s10.s;
        this.r[0] = blockPos;
        this.r[1] = blockPos2;
        this.e = minecraftClient.world;
        this.y = s10.k() == s.q.R;
        for (int i2 = 0; i2 < 2; ++i2) {
            for (int i3 = 1; i3 <= 9; ++i3) {
                this.k[i2][i3] = s10.a(i2 == 0, i3 - 1);
                if (this.W[i2][i3 - 1] != 0) continue;
                this.W[i2][i3 - 1] = i3;
            }
        }
        if (bl || !this.v) {
            this.G(minecraftClient);
            this.v = true;
        }
    }

    boolean x() {
        return this.X[0] > 0 || this.X[1] > 0;
    }

    void o(int n2, int n3, int n4) {
        if (this.X[n2] == 0 && n3 >= 0 && n3 < 9 && n4 >= 1 && n4 <= 9) {
            this.W[n2][n3] = n4;
        }
    }

    boolean C(int n2) {
        return this.r[n2] != null;
    }

    boolean R() {
        return this.C(0) && this.C(1);
    }

    private int V(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return -1;
        }
        String string = itemStack.getName().getString();
        int n2 = com.blacklist.loader.features.donut.k.y(string);
        if (n2 < 1) {
            int n3 = -1;
            for (int i2 = 0; i2 < 2; ++i2) {
                for (int i3 = 1; i3 <= 9; ++i3) {
                    ItemStack itemStack2 = this.k[i2][i3];
                    if (!this.C(i2) || itemStack2 == null || itemStack2.isEmpty() || !itemStack.isOf(itemStack2.getItem()) || !string.equals(itemStack2.getName().getString())) continue;
                    if (n3 >= 0) {
                        return -1;
                    }
                    n3 = i2 * 10 + i3;
                }
            }
            return n3;
        }
        int n4 = com.blacklist.loader.features.donut.k.M(string) ? 0 : 1;
        ItemStack itemStack3 = this.k[n4][n2];
        return this.C(n4) && itemStack3 != null && !itemStack3.isEmpty() && itemStack.isOf(itemStack3.getItem()) ? n4 * 10 + n2 : -1;
    }

    private Map<Integer, Integer> k(MinecraftClient minecraftClient) {
        ItemStack itemStack;
        int n2;
        Object object;
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        if (screenHandler instanceof Generic3x3ContainerScreenHandler && (object = (Generic3x3ContainerScreenHandler)screenHandler) == this.K) {
            this.A((Generic3x3ContainerScreenHandler)object, this.l);
        }
        object = new HashMap();
        for (Map object2 : this.d) {
            object2.forEach((arg_0, arg_1) -> y.e((Map)object, arg_0, arg_1));
        }
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack2 = minecraftClient.player.getInventory().getStack(i2);
            int n3 = this.V(itemStack2);
            if (n3 < 0) continue;
            object.merge(n3, itemStack2.getCount(), Integer::sum);
        }
        ItemStack itemStack2 = minecraftClient.player.currentScreenHandler == null ? ItemStack.EMPTY : minecraftClient.player.currentScreenHandler.getCursorStack();
        int n4 = this.V(itemStack2);
        if (n4 >= 0) {
            object.merge(n4, itemStack2.getCount(), Integer::sum);
        }
        if ((n2 = this.V(itemStack = minecraftClient.player.getOffHandStack())) >= 0) {
            object.merge(n2, itemStack.getCount(), Integer::sum);
        }
        if (minecraftClient != null && minecraftClient.world != null) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                int n5;
                ItemEntity itemEntity;
                if (!(entity instanceof ItemEntity) || (itemEntity = (ItemEntity)entity).isRemoved() || !this.I.contains(itemEntity.getUuid()) || (n5 = this.V(itemEntity.getStack())) < 0) continue;
                object.merge(n5, itemEntity.getStack().getCount(), Integer::sum);
            }
        }
        return object;
    }

    private void A(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2) {
        Map<Integer, Integer> map = this.d.get(n2);
        map.clear();
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack = generic3x3ContainerScreenHandler.getSlot(i2).getStack();
            int n3 = this.V(itemStack);
            if (!i.V(n2, n3 < 0 ? -1 : n3 / 10, this.K(n2, i2, itemStack))) continue;
            map.merge(n3, itemStack.getCount(), Integer::sum);
        }
    }

    public void d(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2, boolean bl) {
        if (!bl && this.K != generic3x3ContainerScreenHandler) {
            return;
        }
        this.K = generic3x3ContainerScreenHandler;
        this.l = n2;
        this.A(generic3x3ContainerScreenHandler, n2);
    }

    private void F(MinecraftClient minecraftClient) {
        if (minecraftClient.world == null) {
            return;
        }
        for (Entity entity : minecraftClient.world.getEntities()) {
            BlockState blockState;
            int n2;
            ItemEntity itemEntity;
            if (!(entity instanceof ItemEntity) || (itemEntity = (ItemEntity)entity).isRemoved() || this.j.contains(itemEntity.getUuid()) || (n2 = this.V(itemEntity.getStack())) < 0) continue;
            this.j.add(itemEntity.getUuid());
            BlockPos blockPos = this.r[n2 / 10];
            if (blockPos == null || !(blockState = minecraftClient.world.getBlockState(blockPos)).isOf(Blocks.field_10228) && !blockState.isOf(Blocks.field_10200)) continue;
            Direction direction = blockState.get(DispenserBlock.FACING);
            Vec3d vec3d = Vec3d.ofCenter(blockPos).add((double)direction.getOffsetX() * 0.7, (double)direction.getOffsetY() * 0.7, (double)direction.getOffsetZ() * 0.7);
            if (!(itemEntity.squaredDistanceTo(vec3d) <= 2.25)) continue;
            this.I.add(itemEntity.getUuid());
            this.L.add(n2);
        }
    }

    public ItemStack L(MinecraftClient minecraftClient, ItemEntity itemEntity) {
        this.q(minecraftClient);
        return this.I.contains(itemEntity.getUuid()) ? this.x(itemEntity.getStack()) : itemEntity.getStack();
    }

    public void G(MinecraftClient minecraftClient) {
        Arrays.fill(this.X, 0);
        Arrays.fill(this.E, 0);
        Arrays.fill(this.c, false);
        this.N.reset();
        for (Map<Integer, Integer> object : this.d) {
            object.clear();
        }
        this.K = null;
        this.l = -1;
        Arrays.fill(this.G, false);
        Arrays.fill(this.B, -1);
        Arrays.fill(this.u, -1);
        this.I.clear();
        this.j.clear();
        this.L.clear();
        if (minecraftClient != null && minecraftClient.world != null) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                this.j.add(entity.getUuid());
            }
        }
        this.p.clear();
        if (minecraftClient != null && minecraftClient.player != null) {
            this.p.putAll(this.k(minecraftClient));
        }
        this.m.clear();
        this.m.putAll(this.p);
    }

    public void q(MinecraftClient minecraftClient) {
        if (!this.R() || minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null) {
            return;
        }
        this.F(minecraftClient);
        this.c(minecraftClient, this.k(minecraftClient), minecraftClient.world.getTime());
    }

    void c(MinecraftClient minecraftClient, Map<Integer, Integer> map, long l5) {
        int n2;
        if (this.N.d(this.X[0] > 0 && this.X[1] > 0, !(map.getOrDefault(this.X[0], 0) > this.m.getOrDefault(this.X[0], 0) || map.getOrDefault(10 + this.X[1], 0) > this.m.getOrDefault(10 + this.X[1], 0) || this.G[0] && map.getOrDefault(this.E[0], 0) > this.m.getOrDefault(this.E[0], 0) || this.G[1] && map.getOrDefault(10 + this.E[1], 0) > this.m.getOrDefault(10 + this.E[1], 0)), l5)) {
            this.G(minecraftClient);
            return;
        }
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (!this.L.contains(entry.getKey()) || entry.getValue() <= this.p.getOrDefault(entry.getKey(), 0)) continue;
            int n3 = entry.getKey() / 10;
            n2 = entry.getKey() % 10;
            if (this.X[n3] != 0) continue;
            this.X[n3] = n2;
        }
        if (!this.f) {
            System.arraycopy(this.X, 0, this.E, 0, 2);
        }
        if (this.f && this.E[0] == 0 && (this.X[0] > 0 || this.X[1] > 0)) {
            Map.Entry<Integer, Integer> entry;
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
            entry = com.blacklist.loader.features.donut.k.I(this.X[0] > 0 ? this.X[0] : threadLocalRandom.nextInt(1, 10), this.X[1] > 0 ? this.X[1] : threadLocalRandom.nextInt(1, 10), this.y, threadLocalRandom.nextInt());
            ArrayList<k.c> arrayList = new ArrayList<k.c>();
            for (n2 = 1; n2 <= 9; ++n2) {
                for (int i2 = 1; i2 <= 9; ++i2) {
                    if (!(this.y ? n2 > i2 : i2 > n2) || this.k[0][n2].isEmpty() || this.k[1][i2].isEmpty()) continue;
                    arrayList.add(new k.c(n2, i2));
                }
            }
            if (this.k[0][((k.c)((Object)entry)).L()].isEmpty() || this.k[1][((k.c)((Object)entry)).Y()].isEmpty()) {
                if (arrayList.isEmpty()) {
                    return;
                }
                List<k.c> list = arrayList.stream().filter(c2 -> c2.L() == this.X[0] || c2.Y() == this.X[1]).toList();
                List<Object> list2 = list.isEmpty() ? arrayList : list;
                entry = (k.c)list2.get(threadLocalRandom.nextInt(list2.size()));
            }
            this.E[0] = ((k.c)((Object)entry)).L();
            this.E[1] = ((k.c)((Object)entry)).Y();
        }
        for (int i3 = 0; i3 < 2; ++i3) {
            if (this.c[i3] || this.X[i3] <= 0 || this.E[i3] <= 0) continue;
            this.c[i3] = true;
            CardEventLog.game((String)"Paper", (String)((i3 == 0 ? "Host: " : "Viewer: ") + CardEventLog.outcome((String)Integer.toString(this.X[i3]), (String)Integer.toString(this.E[i3]), (boolean)this.f, (boolean)true)));
        }
        this.p.clear();
        this.p.putAll(map);
    }

    public ItemStack x(ItemStack itemStack) {
        if (this.w.contains(itemStack)) {
            return itemStack;
        }
        int n2 = this.V(itemStack);
        if (n2 < 0) {
            return itemStack;
        }
        int n3 = n2 / 10;
        int n4 = n2 % 10;
        if (this.G[n3] && n4 == this.E[n3]) {
            return this.Z(this.k[n3][this.X[n3]], itemStack.getCount());
        }
        if (this.X[n3] != n4 || this.E[n3] == 0 || this.E[n3] == n4) {
            return itemStack;
        }
        return this.Z(this.k[n3][this.E[n3]], itemStack.getCount());
    }

    private ItemStack Z(ItemStack itemStack, int n2) {
        ItemStack itemStack2 = itemStack.copyWithCount(n2);
        this.w.add(itemStack2);
        return itemStack2;
    }

    public ItemStack H(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2, int n3) {
        ItemStack itemStack = this.y(minecraftClient, generic3x3ContainerScreenHandler, n2, n3);
        return itemStack.isEmpty() ? itemStack : this.Z(itemStack, itemStack.getCount());
    }

    private ItemStack y(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2, int n3) {
        int n4;
        ItemStack itemStack = generic3x3ContainerScreenHandler.getSlot(n3).getStack();
        ItemStack itemStack2 = this.t(itemStack, n2, false);
        int n5 = this.X[n2];
        int n6 = this.E[n2];
        if (n5 == 0 || n6 == 0 || n5 == n6) {
            return itemStack2;
        }
        this.g(minecraftClient, generic3x3ContainerScreenHandler, n2);
        if (this.G[n2]) {
            int n7 = i.X(n3, this.B[n2], this.u[n2], true);
            ItemStack itemStack3 = generic3x3ContainerScreenHandler.getSlot(n7).getStack();
            return this.t(itemStack3, n2, n7 != n3 || this.K(n2, n7, itemStack3));
        }
        boolean bl = this.k(minecraftClient).getOrDefault(n2 * 10 + n5, 0) > this.m.getOrDefault(n2 * 10 + n5, 0);
        int n8 = -1;
        int n9 = -1;
        int n10 = -1;
        int n11 = 0;
        int[] nArray = new int[9];
        for (n4 = 0; n4 < 9; ++n4) {
            ItemStack itemStack4 = generic3x3ContainerScreenHandler.getSlot(n4).getStack();
            nArray[n4] = itemStack4.getCount();
            int n12 = this.V(itemStack4);
            if (n12 == n2 * 10 + n5) {
                n8 = n4;
            }
            if (n12 == n2 * 10 + n6) {
                n9 = n4;
            }
            if (itemStack4.isEmpty()) {
                n10 = n4;
                ++n11;
                continue;
            }
            if (n12 / 10 != n2 || n12 <= 0 || this.W[n2][n4] != 0) continue;
            this.W[n2][n4] = n12 % 10;
        }
        if (n8 < 0) {
            for (n4 = 0; n4 < 9; ++n4) {
                if (this.W[n2][n4] != n5 || !generic3x3ContainerScreenHandler.getSlot(n4).getStack().isEmpty()) continue;
                n8 = n4;
                break;
            }
            if (n8 < 0 && n11 == 1) {
                n8 = n10;
            }
        }
        if (n8 >= 0 && nArray[n8] >= this.k[n2][n5].getMaxCount()) {
            return itemStack2;
        }
        int[] nArray2 = com.blacklist.loader.features.donut.e.I(nArray, n8, n9, bl);
        if (nArray2[n3] == nArray[n3]) {
            return itemStack2;
        }
        if (nArray2[n3] == 0) {
            return ItemStack.EMPTY;
        }
        return (itemStack.isEmpty() ? this.k[n2][n5] : itemStack).copyWithCount(nArray2[n3]);
    }

    private boolean K(int n2, int n3, ItemStack itemStack) {
        if (!this.G[n2]) {
            return false;
        }
        int n4 = this.V(itemStack);
        return n4 == n2 * 10 + this.X[n2] && n3 != this.B[n2] || n4 == n2 * 10 + this.E[n2] && n3 != this.u[n2];
    }

    private ItemStack t(ItemStack itemStack, int n2, boolean bl) {
        int n3 = this.V(itemStack);
        if (n3 >= 0 && this.G[n3 / 10]) {
            return this.x(itemStack);
        }
        return i.V(n2, n3 < 0 ? -1 : n3 / 10, bl) ? this.x(itemStack) : itemStack;
    }

    private void g(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2) {
        if (this.G[n2] || this.X[n2] == 0 || this.E[n2] == 0 || this.X[n2] == this.E[n2]) {
            return;
        }
        int n3 = -1;
        int n4 = -1;
        int n5 = -1;
        int n6 = 0;
        for (int i2 = 0; i2 < 9; ++i2) {
            int n7 = this.V(generic3x3ContainerScreenHandler.getSlot(i2).getStack());
            if (this.W[n2][i2] == 0 && n7 > 0 && n7 / 10 == n2) {
                this.W[n2][i2] = n7 % 10;
            }
            if (this.W[n2][i2] == this.X[n2] && generic3x3ContainerScreenHandler.getSlot(i2).getStack().isEmpty()) {
                n3 = i2;
            }
            if (n7 == n2 * 10 + this.E[n2]) {
                n4 = i2;
            }
            if (!generic3x3ContainerScreenHandler.getSlot(i2).getStack().isEmpty()) continue;
            n5 = i2;
            ++n6;
        }
        if (n3 < 0 && n6 == 1) {
            n3 = n5;
            this.W[n2][n3] = this.X[n2];
        }
        if (n3 < 0 || n4 < 0 || n3 == n4) {
            return;
        }
        if (this.V(generic3x3ContainerScreenHandler.getSlot(n3).getStack()) != n2 * 10 + this.X[n2] && generic3x3ContainerScreenHandler.getSlot(n4).getStack().getCount() == 1 && this.k(minecraftClient).getOrDefault(n2 * 10 + this.X[n2], 0) > this.m.getOrDefault(n2 * 10 + this.X[n2], 0)) {
            this.B[n2] = n3;
            this.u[n2] = n4;
            this.G[n2] = true;
        }
    }

    public int C(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2, int n3) {
        this.g(minecraftClient, generic3x3ContainerScreenHandler, n2);
        return i.X(n3, this.B[n2], this.u[n2], this.G[n2]);
    }

    private static /* synthetic */ void e(Map map, Integer n2, Integer n3) {
        map.merge(n2, n3, Integer::sum);
    }
}


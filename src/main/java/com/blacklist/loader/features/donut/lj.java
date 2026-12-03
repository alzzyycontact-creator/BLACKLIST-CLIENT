/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import java.util.Iterator;

import com.blacklist.loader.features.donut.e;
import com.blacklist.loader.features.donut.i;
import com.blacklist.loader.features.donut.k;
import com.blacklist.loader.features.donut.ls;
import com.blacklist.loader.features.donut.mf;
import com.blacklist.loader.features.donut.mi;
import com.blacklist.loader.features.donut.mo;
import com.blacklist.loader.features.donut.mu;
import com.blacklist.rig.log.CardEventLog;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.state.State;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.AbstractBlock;
import net.minecraft.registry.Registries;
import net.minecraft.component.DataComponentTypes;

final class lj {
    private final Set<ItemStack> l = Collections.newSetFromMap(new WeakHashMap());
    private final ls F = new ls();
    private final Set<UUID> N = new HashSet<UUID>();
    private final Set<String> D = new HashSet<String>();
    private final mf s = new mf();
    private final boolean A;
    private final boolean p;
    private boolean Z;
    private boolean m;
    private boolean z;
    private final mi U = new mi();
    public int G = 1;
    private int E;
    private final BlockPos[] R = new BlockPos[2];
    private final ItemStack[][] J = new ItemStack[2][10];
    private final int[][] o = new int[2][9];
    private final int[] O = new int[]{0, 0};
    private final int[] B = new int[]{0, 0};
    private final boolean[] k = new boolean[]{false, false};
    private final int[] a = new int[]{-1, -1};
    private final int[] C = new int[]{-1, -1};
    private final Map<UUID, Integer> K = new HashMap<UUID, Integer>();
    private final Set<UUID> v = new HashSet<UUID>();
    private final Set<UUID> I = new HashSet<UUID>();
    private final mo u = new mo();
    private final List<Map<Integer, Integer>> i = List.of(new HashMap(), new HashMap());
    private Generic3x3ContainerScreenHandler f;
    private int n = -1;
    private final Map<Integer, Integer> e = new HashMap<Integer, Integer>();
    private final Map<Integer, Integer> q = new HashMap<Integer, Integer>();
    public int T;
    public boolean b = true;

    private ItemStack X(ItemStack itemStack, int n2) {
        ItemStack itemStack2 = itemStack.copyWithCount(n2);
        this.l.add(itemStack2);
        return itemStack2;
    }

    public boolean S() {
        boolean bl = this.Z;
        this.Z = false;
        return bl;
    }

    public static lj X() {
        lj lj2 = new lj(true);
        lj2.z = true;
        return lj2;
    }

    public static lj r() {
        lj lj2 = new lj(true);
        lj2.m = true;
        return lj2;
    }

    public lj() {
        this(false);
    }

    public lj(boolean bl) {
        this(bl, false);
    }

    public lj(boolean bl, boolean bl2) {
        this.A = bl;
        this.p = bl2;
    }

    public ItemStack O(int n2) {
        return this.J[0][n2] == null ? ItemStack.EMPTY : this.J[0][n2].copy();
    }

    public int[] H() {
        return (int[])this.o[0].clone();
    }

    public void p(MinecraftClient minecraftClient, BlockPos blockPos, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        block5: {
            boolean bl;
            boolean bl2 = bl = this.V() && Objects.equals(this.R[0], blockPos);
            if (bl) {
                boolean bl3 = true;
                for (int i2 = 0; i2 < 9; ++i2) {
                    if (!generic3x3ContainerScreenHandler.getSlot(i2).getStack().isEmpty()) continue;
                    bl3 = false;
                }
                if (!bl3 || this.G(minecraftClient) || this.p && this.F.s()) {
                    this.w(generic3x3ContainerScreenHandler, 0, true);
                    return;
                }
            }
            try {
                this.o(minecraftClient, blockPos, generic3x3ContainerScreenHandler);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                if (bl) break block5;
                throw illegalArgumentException;
            }
        }
        this.w(generic3x3ContainerScreenHandler, 0, true);
    }

    public void a(MinecraftClient minecraftClient, BlockPos blockPos, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, Item item, Item item2, Item item3, int[] nArray) {
        int n2;
        int n3;
        if (this.V() && Objects.equals(this.R[0], blockPos) && this.G(minecraftClient)) {
            this.w(generic3x3ContainerScreenHandler, 0, true);
            return;
        }
        ItemStack[] ItemStackArray = new ItemStack[]{ItemStack.EMPTY, new ItemStack(item), new ItemStack(item2), new ItemStack(item3)};
        for (n3 = 0; n3 < 9; ++n3) {
            ItemStack itemStack = generic3x3ContainerScreenHandler.getSlot(n3).getStack();
            int n4 = nArray[n3];
            if (itemStack.isEmpty() || n4 <= 0 || n4 >= 4) continue;
            ItemStackArray[n4] = itemStack.copyWithCount(1);
        }
        n3 = !Objects.equals(this.R[0], blockPos) || !Arrays.equals(this.o[0], nArray) ? 1 : 0;
        for (n2 = 1; n2 <= 3; ++n2) {
            n3 |= this.J[0][n2] == null || !ItemStack.areItemsAndComponentsEqual(this.J[0][n2], ItemStackArray[n2]) ? 1 : 0;
        }
        this.R[0] = blockPos.toImmutable();
        this.o[0] = (int[])nArray.clone();
        for (n2 = 1; n2 <= 3; ++n2) {
            this.J[0][n2] = ItemStackArray[n2];
        }
        if (n3 != 0) {
            this.w(minecraftClient);
        }
        this.w(generic3x3ContainerScreenHandler, 0, true);
    }

    public void y() {
        this.G = this.G % this.R() + 1;
    }

    public String choiceName(int n2) {
        return this.J[0][n2] == null ? "" : this.J[0][n2].getName().getString().replace('\n', ' ').replace('\r', ' ');
    }

    private int R() {
        return this.z ? 4 : (this.p ? 2 : (this.A ? 3 : 9));
    }

    public boolean G(MinecraftClient minecraftClient) {
        if (minecraftClient == null || !this.V() || minecraftClient.player == null) {
            return false;
        }
        if (this.p || this.m || this.z) {
            this.h(minecraftClient);
            return this.F.L();
        }
        if (this.C(minecraftClient)) {
            return true;
        }
        Map<Integer, Integer> map = this.E(minecraftClient);
        for (int i2 = 0; i2 < 2; ++i2) {
            if (this.O[i2] <= 0 || this.B[i2] <= 0 || this.O[i2] == this.B[i2]) continue;
            int n2 = i2 * 10 + this.O[i2];
            int n3 = i2 * 10 + this.B[i2];
            if (map.getOrDefault(n2, 0) <= this.q.getOrDefault(n2, 0) && (!this.k[i2] || map.getOrDefault(n3, 0) <= this.q.getOrDefault(n3, 0))) continue;
            return true;
        }
        return false;
    }

    public boolean e(int n2) {
        return this.R[n2] != null;
    }

    public boolean V() {
        return this.e(0) && (this.A || this.e(1));
    }

    public BlockPos Z(int n2) {
        return this.R[n2];
    }

    public String y(int n2) {
        return this.O[n2] == 0 ? "" : Integer.toString(this.B[n2]);
    }

    public void o(MinecraftClient minecraftClient, BlockPos blockPos, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        if (blockPos.equals(this.R[1 - this.T])) {
            throw new IllegalArgumentException("Host and Viewer need different droppers.");
        }
        ItemStack[] ItemStackArray = new ItemStack[10];
        int[] nArray = new int[9];
        if (this.z) {
            this.T = 0;
            int n2 = 0;
            for (int i2 = 0; i2 < 9; ++i2) {
                ItemStack itemStack = generic3x3ContainerScreenHandler.getSlot(i2).getStack();
                if (itemStack.isEmpty()) continue;
                int n3 = lj.l(itemStack);
                if (n3 < 1 || itemStack.getCount() != 1 || ItemStackArray[n3] != null) {
                    throw new IllegalArgumentException("Use one helmet, chestplate, leggings and boots, with the other slots empty.");
                }
                ItemStackArray[n3] = itemStack.copyWithCount(1);
                nArray[i2] = n3;
                ++n2;
            }
            if (n2 != 4) {
                throw new IllegalArgumentException("Armor Game requires four armor pieces, one for each equipment slot.");
            }
        } else if (this.A) {
            int n4;
            this.T = 0;
            ItemStack[] ItemStackArray2 = new ItemStack[9];
            int[] nArray2 = new int[9];
            int n5 = 0;
            for (n4 = 0; n4 < 9; ++n4) {
                int n6;
                ItemStack itemStack2 = generic3x3ContainerScreenHandler.getSlot(n4).getStack();
                if (this.m && (itemStack2.getCount() != 1 || !Registries.ITEM.getId(itemStack2.getItem()).getPath().endsWith("_horse_armor"))) {
                    throw new IllegalArgumentException("Use one horse armor per slot, three of each type.");
                }
                if (itemStack2.isEmpty()) {
                    throw new IllegalArgumentException("This game requires nine occupied slots.");
                }
                for (n6 = 0; n6 < n5 && !this.q(ItemStackArray2[n6], itemStack2); ++n6) {
                }
                if (n6 == n5) {
                    ItemStackArray2[n5++] = itemStack2.copyWithCount(1);
                }
                nArray2[n4] = n6;
            }
            int[] nArray3 = this.m ? mi.P(nArray2) : (nArray = this.p ? mu.Q(nArray2) : mu.E(nArray2));
            if (this.p) {
                for (n4 = 0; n4 < 9; ++n4) {
                    if (nArray[n4] != 1 || generic3x3ContainerScreenHandler.getSlot(n4).getStack().getMaxCount() == 1) continue;
                    throw new IllegalArgumentException("Russian Roulette safe items must be unstackable.");
                }
            }
            for (n4 = 0; n4 < 9; ++n4) {
                ItemStackArray[nArray[n4]] = generic3x3ContainerScreenHandler.getSlot(n4).getStack().copyWithCount(1);
            }
        } else {
            for (int i3 = 0; i3 < 9; ++i3) {
                ItemStack itemStack3 = generic3x3ContainerScreenHandler.getSlot(i3).getStack();
                int n7 = com.blacklist.loader.features.donut.k.y(itemStack3.getName().getString());
                String string = itemStack3.getName().getString();
                if (itemStack3.isEmpty()) {
                    throw new IllegalArgumentException("Paper Game slot " + (i3 + 1) + " is empty.");
                }
                if (n7 < 1) {
                    throw new IllegalArgumentException("Paper Game slot " + (i3 + 1) + ": cannot read rank from [" + string + "].");
                }
                if (com.blacklist.loader.features.donut.k.M(string) != (this.T == 0)) {
                    throw new IllegalArgumentException("Paper Game slot " + (i3 + 1) + ": [" + string + "] belongs to the " + (this.T == 0 ? "Viewer" : "Host") + " side; change the setup side.");
                }
                if (ItemStackArray[n7] != null) {
                    throw new IllegalArgumentException("Paper Game slot " + (i3 + 1) + ": duplicate rank " + n7 + " in [" + string + "].");
                }
                ItemStackArray[n7] = itemStack3.copyWithCount(1);
                nArray[i3] = n7;
            }
        }
        this.J[this.T] = ItemStackArray;
        this.R[this.T] = blockPos.toImmutable();
        this.o[this.T] = nArray;
        this.w(minecraftClient);
    }

    private boolean q(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack.isOf(itemStack2.getItem()) && (!this.p && !this.m && !this.z || Objects.equals(itemStack.get(DataComponentTypes.CUSTOM_NAME), itemStack2.get(DataComponentTypes.CUSTOM_NAME)));
    }

    private int P(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return -1;
        }
        if (this.A) {
            for (int i2 = 1; i2 <= this.R(); ++i2) {
                if (!this.e(0) || this.J[0][i2] == null || !this.q(itemStack, this.J[0][i2])) continue;
                return i2;
            }
            return -1;
        }
        String string = itemStack.getName().getString();
        int n2 = com.blacklist.loader.features.donut.k.y(string);
        if (n2 < 1) {
            return -1;
        }
        int n3 = com.blacklist.loader.features.donut.k.M(string) ? 0 : 1;
        ItemStack itemStack2 = this.J[n3][n2];
        return this.e(n3) && itemStack2 != null && itemStack.isOf(itemStack2.getItem()) ? n3 * 10 + n2 : -1;
    }

    private Map<Integer, Integer> E(MinecraftClient minecraftClient) {
        ItemStack itemStack;
        int n2;
        Object object;
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        if (screenHandler instanceof Generic3x3ContainerScreenHandler && (object = (Generic3x3ContainerScreenHandler)screenHandler) == this.f) {
            this.V((Generic3x3ContainerScreenHandler)object, this.n);
        }
        object = new HashMap();
        for (Map object2 : this.i) {
            object2.forEach((arg_0, arg_1) -> lj.z((Map)object, arg_0, arg_1));
        }
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack2 = minecraftClient.player.getInventory().getStack(i2);
            int n3 = this.P(itemStack2);
            if (n3 < 0) continue;
            object.merge(n3, itemStack2.getCount(), Integer::sum);
        }
        ItemStack itemStack2 = minecraftClient.player.currentScreenHandler.getCursorStack();
        int n4 = this.P(itemStack2);
        if (n4 >= 0) {
            object.merge(n4, itemStack2.getCount(), Integer::sum);
        }
        if ((n2 = this.P(itemStack = minecraftClient.player.getOffHandStack())) >= 0) {
            object.merge(n2, itemStack.getCount(), Integer::sum);
        }
        if (minecraftClient.world != null) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                int n5;
                ItemEntity itemEntity;
                if (!(entity instanceof ItemEntity) || (itemEntity = (ItemEntity)entity).isRemoved() || !this.I.contains(itemEntity.getUuid()) || (n5 = this.P(itemEntity.getStack())) < 0) continue;
                object.merge(n5, itemEntity.getStack().getCount(), Integer::sum);
            }
        }
        return object;
    }

    private void V(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2) {
        Map<Integer, Integer> map = this.i.get(n2);
        map.clear();
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack = generic3x3ContainerScreenHandler.getSlot(i2).getStack();
            int n3 = this.P(itemStack);
            if (!com.blacklist.loader.features.donut.i.V(n2, n3 < 0 ? -1 : n3 / 10, false)) continue;
            map.merge(n3, itemStack.getCount(), Integer::sum);
        }
    }

    public void w(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2, boolean bl) {
        if (!bl && this.f != generic3x3ContainerScreenHandler) {
            return;
        }
        this.f = generic3x3ContainerScreenHandler;
        this.n = n2;
        this.V(generic3x3ContainerScreenHandler, n2);
        if (this.p || this.m || this.z) {
            this.h(MinecraftClient.getInstance());
        }
    }

    private void F(MinecraftClient minecraftClient) {
        if (minecraftClient.world == null) {
            return;
        }
        if (this.A && this.s.d()) {
            this.E(minecraftClient, this.W(minecraftClient));
        }
        for (Entity entity : minecraftClient.world.getEntities()) {
            BlockState blockState;
            int n2;
            int n3;
            ItemEntity itemEntity;
            if (!(entity instanceof ItemEntity) || (itemEntity = (ItemEntity)entity).isRemoved() || this.v.contains(itemEntity.getUuid()) || (n3 = this.P(itemEntity.getStack())) < 0) continue;
            if (this.A && this.B[0] > 0 && minecraftClient.player != null && itemEntity.squaredDistanceTo(minecraftClient.player) <= 9.0 && ((n2 = this.s.I(n3, -1)) > 0 || n3 == this.O[0])) {
                this.K.put(itemEntity.getUuid(), n2 > 0 ? n2 : this.B[0]);
                this.I.add(itemEntity.getUuid());
                this.v.add(itemEntity.getUuid());
                continue;
            }
            BlockPos blockPos = this.R[n3 / 10];
            if (blockPos == null || !(blockState = minecraftClient.world.getBlockState(blockPos)).isOf(Blocks.DROPPER) && !blockState.isOf(Blocks.DISPENSER)) continue;
            Direction direction = blockState.get(DispenserBlock.FACING);
            Vec3d vec3d = Vec3d.ofCenter(blockPos).add((double)direction.getOffsetX() * 0.7, (double)direction.getOffsetY() * 0.7, (double)direction.getOffsetZ() * 0.7);
            if (!(itemEntity.squaredDistanceTo(vec3d) <= 2.25)) continue;
            this.I.add(itemEntity.getUuid());
            this.v.add(itemEntity.getUuid());
        }
    }

    public ItemStack x(MinecraftClient minecraftClient, ItemEntity itemEntity) {
        this.i(minecraftClient);
        if (this.p || this.m || this.z) {
            return this.N.contains(itemEntity.getUuid()) ? this.P(itemEntity.getStack(), this.F.Z("world:" + String.valueOf(itemEntity.getUuid()), 1)) : itemEntity.getStack();
        }
        if (this.A && this.K.containsKey(itemEntity.getUuid())) {
            return this.P(itemEntity.getStack(), this.K.get(itemEntity.getUuid()));
        }
        return this.I.contains(itemEntity.getUuid()) ? this.i(itemEntity.getStack()) : itemEntity.getStack();
    }

    public void w(MinecraftClient minecraftClient) {
        this.U.reset();
        this.Z = false;
        this.F.f(this.o[0]);
        this.N.clear();
        this.D.clear();
        if ((this.p || this.m || this.z) && minecraftClient.player != null) {
            for (int i2 = 0; i2 < 38; ++i2) {
                ItemStack object = null;
                ItemStack itemStack = i2 < 36 ? minecraftClient.player.getInventory().getStack(i2) : (object = i2 == 36 ? minecraftClient.player.currentScreenHandler.getCursorStack() : minecraftClient.player.getOffHandStack());
                if (this.P(object) <= 0) continue;
                this.D.add("player:" + i2);
            }
        }
        if (this.z && minecraftClient.world != null) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                if (!(entity instanceof ArmorStandEntity)) continue;
                ArmorStandEntity armorStandEntity = (ArmorStandEntity)entity;
                for (int i2 = 1; i2 <= 4; ++i2) {
                    if (armorStandEntity.getEquippedStack(lj.a(i2)).isEmpty()) continue;
                    this.D.add("stand:" + String.valueOf(armorStandEntity.getUuid()) + ":" + i2);
                }
            }
        }
        this.s.reset();
        this.K.clear();
        this.E = ThreadLocalRandom.current().nextInt(2520);
        Arrays.fill(this.O, 0);
        Arrays.fill(this.B, 0);
        this.u.reset();
        for (Map<Integer, Integer> map : this.i) {
            map.clear();
        }
        this.f = null;
        this.n = -1;
        Arrays.fill(this.k, false);
        Arrays.fill(this.a, -1);
        Arrays.fill(this.C, -1);
        this.I.clear();
        this.v.clear();
        if (minecraftClient.world != null) {
            for (Entity entity2 : minecraftClient.world.getEntities()) {
                this.v.add(entity2.getUuid());
            }
        }
        this.e.clear();
        if (minecraftClient.player != null) {
            this.e.putAll(this.E(minecraftClient));
        }
        this.q.clear();
        this.q.putAll(this.e);
    }

    public void i(MinecraftClient minecraftClient) {
        if (minecraftClient == null || !this.V() || minecraftClient.player == null || minecraftClient.world == null) {
            return;
        }
        if (this.p || this.m || this.z) {
            this.h(minecraftClient);
            return;
        }
        this.F(minecraftClient);
        int[] nArray = (int[])this.O.clone();
        Map<Integer, Integer> map = this.E(minecraftClient);
        if (this.u.d(this.O[0] > 0 && (this.A || this.O[1] > 0), !(this.C(minecraftClient) || map.getOrDefault(this.O[0], 0) > this.q.getOrDefault(this.O[0], 0) || map.getOrDefault(10 + this.O[1], 0) > this.q.getOrDefault(10 + this.O[1], 0) || this.k[0] && map.getOrDefault(this.B[0], 0) > this.q.getOrDefault(this.B[0], 0) || this.k[1] && map.getOrDefault(10 + this.B[1], 0) > this.q.getOrDefault(10 + this.B[1], 0)), minecraftClient.world.getTime())) {
            this.w(minecraftClient);
            return;
        }
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (entry.getValue() <= this.e.getOrDefault(entry.getKey(), 0)) continue;
            int n2 = entry.getKey() / 10;
            int n3 = entry.getKey() % 10;
            if (this.p || this.m || this.z) {
                int n4 = mu.Z(this.O[n2], this.B[n2] == 0 ? this.G : this.B[n2], n3);
                if (n4 == this.O[n2]) continue;
                this.s.reset();
                this.O[n2] = n4;
                continue;
            }
            if (this.O[n2] != 0) continue;
            this.O[n2] = n3;
        }
        if (this.B[0] == 0 && (this.O[0] > 0 || this.O[1] > 0)) {
            if (this.A) {
                this.B[0] = this.G;
            } else {
                Map.Entry<Integer, Integer> entry;
                ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
                entry = com.blacklist.loader.features.donut.k.I(this.O[0] > 0 ? this.O[0] : threadLocalRandom.nextInt(1, 10), this.O[1] > 0 ? this.O[1] : threadLocalRandom.nextInt(1, 10), this.b, threadLocalRandom.nextInt());
                this.B[0] = ((k.c)((Object)entry)).L();
                this.B[1] = ((k.c)((Object)entry)).Y();
            }
        }
        for (int i2 = 0; i2 < 2; ++i2) {
            if (this.O[i2] <= 0 || nArray[i2] != 0) continue;
            this.B(i2, this.O[i2], this.B[i2]);
        }
        this.e.clear();
        this.e.putAll(map);
    }

    private void B(int n2, int n3, int n4) {
        if (n3 < 1 || n4 < 1) {
            return;
        }
        String string = this.J[n2][n3].getName().getString();
        String string2 = this.J[n2][n4].getName().getString();
        CardEventLog.game((String)(this.p ? "Russian Roulette" : "45/45/10"), (String)((this.A ? "" : (n2 == 0 ? "Host: " : "Viewer: ")) + "Drew " + string + (String)(n3 == n4 ? "; unchanged." : "; spoofed as " + string2 + " (visual only).")));
    }

    private void h(MinecraftClient minecraftClient) {
        String string;
        int n2;
        Object object;
        Object object2;
        int n3;
        if (!this.V() || minecraftClient.player == null || minecraftClient.world == null) {
            return;
        }
        LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<String, Integer>();
        HashSet<String> hashSet = new HashSet<String>();
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = this.W(minecraftClient);
        if (generic3x3ContainerScreenHandler != null) {
            for (n3 = 0; n3 < 9; ++n3) {
                linkedHashMap.put("stock:" + n3, this.P(generic3x3ContainerScreenHandler.getSlot(n3).getStack()));
            }
        }
        for (n3 = 0; n3 < 38; ++n3) {
            object2 = n3 < 36 ? minecraftClient.player.getInventory().getStack(n3) : (n3 == 36 ? minecraftClient.player.currentScreenHandler.getCursorStack() : minecraftClient.player.getOffHandStack());
            object = "player:" + n3;
            int n4 = this.P((ItemStack)object2);
            if (n4 < 0) {
                this.D.remove(object);
            }
            if (this.D.contains(object)) continue;
            linkedHashMap.put((String)object, n4);
            if (generic3x3ContainerScreenHandler != null) continue;
            hashSet.add((String)object);
        }
        BlockPos blockPos = this.R[0];
        object2 = minecraftClient.world.getBlockState(blockPos);
        object = Vec3d.ofCenter(blockPos);
        if (((AbstractBlock.AbstractBlockState)object2).isOf(Blocks.DROPPER) || ((AbstractBlock.AbstractBlockState)object2).isOf(Blocks.DISPENSER)) {
            Direction direction = ((State)object2).get(DispenserBlock.FACING);
            object = ((Vec3d)object).add((double)direction.getOffsetX() * 0.7, (double)direction.getOffsetY() * 0.7, (double)direction.getOffsetZ() * 0.7);
        }
        Iterator object3 = minecraftClient.world.getEntities().iterator();
        while (object3.hasNext()) {
            Entity entity;
            Entity object4 = object3.next();
            if (!(object4 instanceof ItemEntity) || (entity = (ItemEntity)object4).isRemoved() || this.P(((ItemEntity)entity).getStack()) <= 0) continue;
            int n4 = n2 = entity.squaredDistanceTo((Vec3d)object) <= 2.25 ? 1 : 0;
            if (!this.v.contains(entity.getUuid()) && (n2 != 0 || entity.squaredDistanceTo(minecraftClient.player) <= 9.0)) {
                this.N.add(entity.getUuid());
            }
            if (!this.N.contains(entity.getUuid())) continue;
            string = "world:" + String.valueOf(entity.getUuid());
            linkedHashMap.put(string, this.P(((ItemEntity)entity).getStack()));
            if (n2 == 0) continue;
            hashSet.add(string);
        }
        if (this.z) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                if (!(entity instanceof ArmorStandEntity) || !(((Entity)(object3 = (ArmorStandEntity)entity)).squaredDistanceTo((Vec3d)object) < 9.0)) continue;
                for (n2 = 1; n2 <= 4; ++n2) {
                    string = "stand:" + String.valueOf(((Entity)object3).getUuid()) + ":" + n2;
                    int n5 = this.P(((LivingEntity)object3).getEquippedStack(lj.a(n2)));
                    if (n5 < 1) {
                        this.D.remove(string);
                    }
                    if (this.D.contains(string)) continue;
                    linkedHashMap.put(string, n5);
                    hashSet.add(string);
                }
            }
        }
        if (this.p && generic3x3ContainerScreenHandler != null) {
            this.F.A(linkedHashMap);
        }
        if (this.m) {
            this.F.C(linkedHashMap, hashSet, () -> this.U.t(this.G), this.E, generic3x3ContainerScreenHandler != null);
        } else {
            this.F.q(linkedHashMap, hashSet, this.G, this.E, generic3x3ContainerScreenHandler != null);
        }
        if (this.p) {
            for (int i2 = 0; i2 < 9; ++i2) {
                if (this.o[0][i2] != 2) continue;
                this.F.u(2, i2);
            }
        }
        if (this.m && generic3x3ContainerScreenHandler != null && this.F.t()) {
            this.U.reset();
        }
        for (ls.k k2 : this.F.G()) {
            if (this.p && k2.q() == 2) {
                this.Z = true;
                this.G = 1;
            }
            this.B(0, k2.K(), k2.q());
        }
    }

    private static EquipmentSlot a(int n2) {
        return switch (n2) {
            case 1 -> EquipmentSlot.HEAD;
            case 2 -> EquipmentSlot.CHEST;
            case 3 -> EquipmentSlot.LEGS;
            default -> EquipmentSlot.FEET;
        };
    }

    private static int l(ItemStack itemStack) {
        EquippableComponent equippableComponent = itemStack.get(DataComponentTypes.EQUIPPABLE);
        if (equippableComponent == null) {
            return -1;
        }
        for (int i2 = 1; i2 <= 4; ++i2) {
            if (equippableComponent.slot() != lj.a(i2)) continue;
            return i2;
        }
        return -1;
    }

    public ItemStack[] s(ArmorStandEntity armorStandEntity) {
        if (!this.z || !this.V() || armorStandEntity.squaredDistanceTo(Vec3d.ofCenter(this.R[0])) > 16.0) {
            return null;
        }
        this.h(MinecraftClient.getInstance());
        Object[] objectArray = new ItemStack[5];
        Arrays.fill(objectArray, ItemStack.EMPTY);
        for (int i2 = 1; i2 <= 4; ++i2) {
            ItemStack itemStack = armorStandEntity.getEquippedStack(lj.a(i2));
            int n2 = this.F.Z("stand:" + String.valueOf(armorStandEntity.getUuid()) + ":" + i2, i2);
            if (itemStack.isEmpty()) continue;
            objectArray[n2] = this.P(itemStack) > 0 ? this.P(itemStack, n2) : itemStack;
        }
        return objectArray;
    }

    private ItemStack y(ItemStack itemStack) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.h(minecraftClient);
        if (minecraftClient.player == null) {
            return itemStack;
        }
        for (int i2 = 0; i2 < 38; ++i2) {
            ItemStack itemStack2 = null;
            ItemStack itemStack3 = i2 < 36 ? minecraftClient.player.getInventory().getStack(i2) : (itemStack2 = i2 == 36 ? minecraftClient.player.currentScreenHandler.getCursorStack() : minecraftClient.player.getOffHandStack());
            if (itemStack != itemStack2) continue;
            return this.P(itemStack, this.F.Z("player:" + i2, this.D.contains("player:" + i2) ? this.P(itemStack) : (this.P(itemStack) > 0 ? 1 : -1)));
        }
        return itemStack;
    }

    private void E(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        int n2;
        if (!this.A || minecraftClient.player == null || this.B[0] == 0) {
            return;
        }
        int[] nArray = new int[47];
        int[] nArray2 = new int[47];
        Arrays.fill(nArray, -2);
        Arrays.fill(nArray2, -1);
        for (n2 = 0; n2 < 38; ++n2) {
            int n3;
            ItemStack itemStack = n2 < 36 ? minecraftClient.player.getInventory().getStack(n2) : (n2 == 36 ? minecraftClient.player.currentScreenHandler.getCursorStack() : minecraftClient.player.getOffHandStack());
            nArray[n2] = n3 = this.P(itemStack);
            nArray2[n2] = n3 == this.O[0] ? this.B[0] : n3;
        }
        if (generic3x3ContainerScreenHandler != null) {
            for (n2 = 0; n2 < 9; ++n2) {
                int n4;
                nArray[38 + n2] = n4 = this.P(generic3x3ContainerScreenHandler.getSlot(n2).getStack());
                nArray2[38 + n2] = n4;
                if (!this.k[0] || n2 != this.a[0] && n2 != this.C[0]) continue;
                nArray2[38 + n2] = n4 == this.O[0] ? this.B[0] : (n4 == this.B[0] ? this.O[0] : n4);
            }
        }
        this.s.v(nArray, nArray2);
    }

    private boolean C(MinecraftClient minecraftClient) {
        if (!this.A || this.p || this.m || this.z || !this.k[0] || !this.s.d()) {
            return false;
        }
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = this.W(minecraftClient);
        if (generic3x3ContainerScreenHandler != null) {
            this.E(minecraftClient, generic3x3ContainerScreenHandler);
        }
        for (int i2 = 0; i2 < 9; ++i2) {
            int n2 = com.blacklist.loader.features.donut.i.X(i2, this.a[0], this.C[0], true);
            if (this.s.b(38 + n2) == this.o[0][i2]) continue;
            return true;
        }
        return false;
    }

    private Generic3x3ContainerScreenHandler W(MinecraftClient minecraftClient) {
        return minecraftClient.player != null && minecraftClient.player.currentScreenHandler == this.f && this.n == 0 ? this.f : null;
    }

    private ItemStack P(ItemStack itemStack, int n2) {
        return n2 > 0 && n2 <= this.R() && this.J[0][n2] != null ? this.X(this.J[0][n2], itemStack.getCount()) : itemStack;
    }

    public ItemStack i(ItemStack itemStack) {
        int n2;
        int n3;
        if (this.l.contains(itemStack)) {
            return itemStack;
        }
        if (this.p || this.m || this.z) {
            return this.y(itemStack);
        }
        if (this.A && this.s.d()) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            this.E(minecraftClient, this.W(minecraftClient));
            if (minecraftClient.player != null) {
                for (n3 = 0; n3 < 36; ++n3) {
                    if (itemStack != minecraftClient.player.getInventory().getStack(n3)) continue;
                    return this.P(itemStack, this.s.b(n3));
                }
                if (itemStack == minecraftClient.player.currentScreenHandler.getCursorStack()) {
                    return this.P(itemStack, this.s.b(36));
                }
                if (itemStack == minecraftClient.player.getOffHandStack()) {
                    return this.P(itemStack, this.s.b(37));
                }
            }
        }
        if ((n2 = this.P(itemStack)) < 0) {
            return itemStack;
        }
        n3 = n2 / 10;
        int n4 = n2 % 10;
        if (!this.A && this.k[n3] && n4 == this.B[n3]) {
            return this.X(this.J[n3][this.O[n3]], itemStack.getCount());
        }
        if (this.O[n3] != n4 || this.B[n3] == 0 || this.B[n3] == n4) {
            return itemStack;
        }
        return this.X(this.J[n3][this.B[n3]], itemStack.getCount());
    }

    public ItemStack H(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2, int n3) {
        ItemStack itemStack = this.r(minecraftClient, generic3x3ContainerScreenHandler, n2, n3);
        return itemStack.isEmpty() ? itemStack : this.X(itemStack, itemStack.getCount());
    }

    private ItemStack r(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2, int n3) {
        int n4;
        ItemStack itemStack = generic3x3ContainerScreenHandler.getSlot(n3).getStack();
        if (this.p || this.m || this.z) {
            this.h(minecraftClient);
            int n5 = this.F.y(n3);
            ItemStack itemStack2 = generic3x3ContainerScreenHandler.getSlot(n5).getStack();
            return this.P(itemStack2, this.F.Z("stock:" + n5, this.P(itemStack2) > 0 ? 1 : -1));
        }
        ItemStack itemStack3 = this.q(itemStack, n2, false);
        int n6 = this.O[n2];
        int n7 = this.B[n2];
        if (n6 == 0 || n7 == 0 || n6 == n7) {
            return itemStack3;
        }
        this.v(minecraftClient, generic3x3ContainerScreenHandler, n2);
        if (this.A && this.k[n2]) {
            this.E(minecraftClient, generic3x3ContainerScreenHandler);
            int n8 = com.blacklist.loader.features.donut.i.X(n3, this.a[n2], this.C[n2], true);
            return this.P(generic3x3ContainerScreenHandler.getSlot(n8).getStack(), this.s.b(38 + n8));
        }
        if (this.k[n2]) {
            int n9 = com.blacklist.loader.features.donut.i.X(n3, this.a[n2], this.C[n2], true);
            ItemStack itemStack4 = generic3x3ContainerScreenHandler.getSlot(n9).getStack();
            return this.q(itemStack4, n2, n9 != n3);
        }
        boolean bl = this.E(minecraftClient).getOrDefault(n2 * 10 + n6, 0) > this.q.getOrDefault(n2 * 10 + n6, 0);
        int n10 = -1;
        int n11 = -1;
        int n12 = -1;
        int n13 = 0;
        int[] nArray = new int[9];
        for (n4 = 0; n4 < 9; ++n4) {
            ItemStack itemStack5 = generic3x3ContainerScreenHandler.getSlot(n4).getStack();
            nArray[n4] = itemStack5.getCount();
            int n14 = this.P(itemStack5);
            if (n14 == n2 * 10 + n6) {
                n10 = n4;
            }
            if (n14 == n2 * 10 + n7) {
                n11 = n4;
            }
            if (itemStack5.isEmpty()) {
                n12 = n4;
                ++n13;
                continue;
            }
            if (n14 / 10 != n2 || n14 <= 0 || this.o[n2][n4] != 0) continue;
            this.o[n2][n4] = n14 % 10;
        }
        if (n10 < 0) {
            for (n4 = 0; n4 < 9; ++n4) {
                if (this.o[n2][n4] != n6 || !generic3x3ContainerScreenHandler.getSlot(n4).getStack().isEmpty()) continue;
                n10 = n4;
                break;
            }
            if (n10 < 0 && n13 == 1) {
                n10 = n12;
            }
        }
        if (this.A) {
            n11 = this.N(generic3x3ContainerScreenHandler, n7);
        }
        if (n10 >= 0 && nArray[n10] >= this.J[n2][n6].getMaxCount()) {
            return itemStack3;
        }
        int[] nArray2 = com.blacklist.loader.features.donut.e.I(nArray, n10, n11, bl);
        if (nArray2[n3] == nArray[n3]) {
            return itemStack3;
        }
        if (nArray2[n3] == 0) {
            return ItemStack.EMPTY;
        }
        return (itemStack.isEmpty() ? this.J[n2][n6] : itemStack).copyWithCount(nArray2[n3]);
    }

    private ItemStack q(ItemStack itemStack, int n2, boolean bl) {
        int n3 = this.P(itemStack);
        if (!this.A && n3 >= 0 && this.k[n3 / 10]) {
            return this.i(itemStack);
        }
        return com.blacklist.loader.features.donut.i.V(n2, n3 < 0 ? -1 : n3 / 10, bl) ? this.i(itemStack) : itemStack;
    }

    private int N(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2) {
        int[] nArray = new int[9];
        for (int i2 = 0; i2 < 9; ++i2) {
            nArray[i2] = this.P(generic3x3ContainerScreenHandler.getSlot(i2).getStack());
        }
        return mu.x(nArray, n2, this.E);
    }

    private void v(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2) {
        if (this.k[n2] || this.O[n2] == 0 || this.B[n2] == 0 || this.O[n2] == this.B[n2]) {
            return;
        }
        int n3 = -1;
        int n4 = -1;
        int n5 = -1;
        int n6 = 0;
        for (int i2 = 0; i2 < 9; ++i2) {
            int n7 = this.P(generic3x3ContainerScreenHandler.getSlot(i2).getStack());
            if (this.o[n2][i2] == 0 && n7 > 0 && n7 / 10 == n2) {
                this.o[n2][i2] = n7 % 10;
            }
            if (this.o[n2][i2] == this.O[n2] && (n3 < 0 || generic3x3ContainerScreenHandler.getSlot(i2).getStack().isEmpty())) {
                n3 = i2;
            }
            if (n7 == n2 * 10 + this.B[n2]) {
                n4 = i2;
            }
            if (!generic3x3ContainerScreenHandler.getSlot(i2).getStack().isEmpty()) continue;
            n5 = i2;
            ++n6;
        }
        if (this.A) {
            n4 = this.N(generic3x3ContainerScreenHandler, this.B[n2]);
        }
        if (n3 < 0 && n6 == 1) {
            n3 = n5;
            this.o[n2][n3] = this.O[n2];
        }
        if (n3 < 0 || n4 < 0 || n3 == n4) {
            return;
        }
        if (this.P(generic3x3ContainerScreenHandler.getSlot(n3).getStack()) != n2 * 10 + this.O[n2] && generic3x3ContainerScreenHandler.getSlot(n4).getStack().getCount() == 1 && this.E(minecraftClient).getOrDefault(n2 * 10 + this.O[n2], 0) > this.q.getOrDefault(n2 * 10 + this.O[n2], 0)) {
            this.a[n2] = n3;
            this.C[n2] = n4;
            this.k[n2] = true;
        }
    }

    public int k(MinecraftClient minecraftClient, int n2) {
        this.h(minecraftClient);
        return this.F.C("player:" + n2);
    }

    public void C(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2) {
        int n3 = this.F.Z("player:" + n2, -1);
        for (int i2 = 0; i2 < 9; ++i2) {
            if (this.p && this.o[0][i2] == 2 != (n3 == 2) || !generic3x3ContainerScreenHandler.getSlot(this.F.y(i2)).getStack().isEmpty()) continue;
            this.F.w("player:" + n2, i2);
            return;
        }
    }

    public boolean x(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2, int n3) {
        if (!this.A || this.p || this.m || this.z || !this.k[0]) {
            return false;
        }
        ItemStack itemStack = n3 == 36 ? generic3x3ContainerScreenHandler.getCursorStack() : minecraftClient.player.getInventory().getStack(n3);
        ItemStack itemStack2 = generic3x3ContainerScreenHandler.getSlot(n2).getStack();
        if (itemStack2.getCount() != 1 || itemStack2.getMaxCount() != 1 || !ItemStack.areEqual(itemStack2, itemStack)) {
            return false;
        }
        this.E(minecraftClient, generic3x3ContainerScreenHandler);
        return this.s.f(38 + n2, n3);
    }

    public int N(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2, int n3) {
        if (this.p || this.m || this.z) {
            this.h(minecraftClient);
            return this.F.y(n3);
        }
        this.v(minecraftClient, generic3x3ContainerScreenHandler, n2);
        if (this.A && this.k[n2]) {
            this.E(minecraftClient, generic3x3ContainerScreenHandler);
        }
        return com.blacklist.loader.features.donut.i.X(n3, this.a[n2], this.C[n2], this.k[n2]);
    }

    private static /* synthetic */ void z(Map map, Integer n2, Integer n3) {
        map.merge(n2, n3, Integer::sum);
    }
}


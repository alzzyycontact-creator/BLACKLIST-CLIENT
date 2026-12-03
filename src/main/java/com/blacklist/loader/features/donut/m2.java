/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.RigTable
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.mp;
import com.blacklist.rig.RigTable;
import com.blacklist.rig.log.CardEventLog;
import java.util.List;
import net.minecraft.util.Hand;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.HitResult;
import net.minecraft.block.LeverBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.ingame.Generic3x3ContainerScreen;

public final class m2 {
    private static final m2 f = new m2();
    private boolean j;
    private boolean N;
    private boolean b;
    private boolean A;
    private boolean l;
    private boolean x;
    private boolean C;
    public Item Q = Items.field_8279;
    public Item o = Items.field_8477;
    public boolean P = true;
    private int p = -1;
    private int D = -1;
    private int d = -1;
    private Generic3x3ContainerScreenHandler k;
    private BlockPos I;
    private final ItemStack[] K = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY};
    private final int[] s = new int[]{-1, -1};
    private ItemStack t = ItemStack.EMPTY;
    private ItemStack O = ItemStack.EMPTY;
    private int W;
    private w L = w.D;
    private long X;
    private long h;

    public static m2 S() {
        return f;
    }

    public boolean l() {
        return this.j;
    }

    public boolean U() {
        return this.L != w.D;
    }

    public int F() {
        return this.P ? 1 : 2;
    }

    public ItemStack Y(ItemStack itemStack) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return this.p >= 0 && this.U() && minecraftClient.player != null && itemStack == minecraftClient.player.getInventory().getStack(this.p) ? ItemStack.EMPTY : itemStack;
    }

    public ItemStack N(MinecraftClient minecraftClient, ScreenHandler screenHandler, Slot slot) {
        if (this.L == w.T || !this.U() || screenHandler != this.k || !this.connected()) {
            return null;
        }
        if (slot.inventory == minecraftClient.player.getInventory()) {
            return slot.getIndex() == this.p ? ItemStack.EMPTY : null;
        }
        return slot.id == this.D && this.k.getSlot(this.D) == slot ? this.t : null;
    }

    public String F(int n2) {
        return this.K[n2].isEmpty() ? "ITEM " + (n2 + 1) : this.K[n2].getName().getString();
    }

    public boolean connected() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return this.A && this.k != null && minecraftClient.player != null && minecraftClient.player.currentScreenHandler == this.k;
    }

    public void choose(int n2) {
        if (!(this.U() && this.L != w.r || n2 < 1 || n2 > 2)) {
            this.P = n2 == 1;
        }
    }

    public void f(boolean bl) {
        this.j = bl;
    }

    private BlockPos q() {
        return mp.c().j(RigTable.FIFTY_FIFTY);
    }

    public void t(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, BlockPos blockPos) {
        if (this.U() || blockPos == null) {
            return;
        }
        this.k = generic3x3ContainerScreenHandler;
        this.I = blockPos.toImmutable();
        this.A = false;
    }

    public boolean P(ScreenHandlerType<?> screenHandlerType, int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.N || screenHandlerType != ScreenHandlerType.field_17328 || minecraftClient.player == null) {
            return false;
        }
        this.k = new Generic3x3ContainerScreenHandler(n2, minecraftClient.player.getInventory());
        minecraftClient.player.currentScreenHandler = this.k;
        this.N = false;
        this.A = false;
        return true;
    }

    static int[] B(List<ItemStack> list) {
        int[] nArray;
        int n2 = -1;
        int n3 = -1;
        for (int i2 = 0; i2 < 9; ++i2) {
            if (list.get(i2).isEmpty()) continue;
            if (list.get(i2).getCount() != 1) {
                return null;
            }
            if (n2 < 0) {
                n2 = i2;
                continue;
            }
            if (n3 < 0) {
                n3 = i2;
                continue;
            }
            return null;
        }
        if (n3 < 0 || list.get(n2).isOf(list.get(n3).getItem())) {
            nArray = null;
        } else {
            int[] nArray2 = new int[2];
            nArray2[0] = n2;
            nArray = nArray2;
            nArray2[1] = n3;
        }
        return nArray;
    }

    public void w(int n2, List<ItemStack> list, ItemStack itemStack) {
        int[] nArray;
        if (this.k == null || n2 != this.k.syncId || list.size() != this.k.slots.size()) {
            return;
        }
        this.A = true;
        if (this.L == w.D && (nArray = m2.B(list)) != null) {
            for (int i2 = 0; i2 < 2; ++i2) {
                this.s[i2] = nArray[i2];
                this.K[i2] = list.get(nArray[i2]).copy();
            }
            this.Q = this.K[0].getItem();
            this.o = this.K[1].getItem();
        }
        this.n(list, itemStack);
    }

    public void a(int n2, int n3, ItemStack itemStack) {
        if (this.k == null || !this.U() || this.L == w.T) {
            return;
        }
        if (n2 != this.k.syncId && (n2 != 0 || n3 != 36 + this.p)) {
            return;
        }
        if (this.L == w.Q || this.L == w.t) {
            if (n3 == this.D) {
                boolean bl = this.x = this.L == w.Q ? itemStack.isEmpty() : ItemStack.areEqual(itemStack, this.t);
            }
            if (n3 == 36 + this.p) {
                boolean bl = this.C = this.L == w.Q ? ItemStack.areEqual(itemStack, this.t) : itemStack.isEmpty();
            }
            if (this.x && this.C && this.k.getCursorStack().isEmpty()) {
                if (this.L == w.Q) {
                    this.Z(!ItemStack.areEqual(this.k.getSlot(this.d).getStack(), this.O));
                } else {
                    this.k();
                }
            }
        }
        if (this.L == w.r && n3 == this.d && !ItemStack.areEqual(itemStack, this.O)) {
            this.H();
        }
    }

    public void q(int n2, ItemStack itemStack) {
        if (this.k != null && n2 == this.p) {
            this.a(this.k.syncId, 36 + n2, itemStack);
        }
    }

    private void Z(boolean bl) {
        this.L = w.r;
        this.X = System.nanoTime() + 15000000000L;
        CardEventLog.game((String)"50/50", (String)("Trigger swap confirmed: " + this.O.getName().getString()));
        if (!this.j || this.F() != this.W || bl) {
            this.H();
        }
    }

    private void k() {
        this.L = w.D;
        this.t = ItemStack.EMPTY;
        this.p = -1;
        this.O = ItemStack.EMPTY;
        CardEventLog.game((String)"50/50", (String)"Returned held item; dispenser ready");
    }

    private void n(List<ItemStack> list, ItemStack itemStack) {
        if (!this.U() || this.L == w.T || this.p < 0 || !itemStack.isEmpty()) {
            return;
        }
        int n2 = 36 + this.p;
        if (this.L == w.Q && list.get(this.D).isEmpty() && ItemStack.areEqual(list.get(n2), this.t)) {
            this.Z(!ItemStack.areEqual(list.get(this.d), this.O));
        } else if (this.L == w.Q && list.get(n2).isEmpty()) {
            this.L = w.D;
            this.p = -1;
            this.t = ItemStack.EMPTY;
            this.O = ItemStack.EMPTY;
            CardEventLog.game((String)"50/50", (String)"Missed trigger: removal not accepted; no replay");
        } else if (this.L == w.r && !ItemStack.areEqual(list.get(this.d), this.O)) {
            this.H();
        } else if (this.L == w.t && ItemStack.areEqual(list.get(this.D), this.t) && list.get(n2).isEmpty()) {
            this.k();
        }
    }

    private void H() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!(this.connected() && this.k.getSlot(this.D).getStack().isEmpty() && ItemStack.areEqual(minecraftClient.player.getInventory().getStack(this.p), this.t))) {
            this.C("return state changed");
            return;
        }
        this.L = w.t;
        this.X = System.nanoTime() + 15000000000L;
        this.S(this.D, this.p);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void S(int n2, int n3) {
        this.C = false;
        this.x = false;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.b = true;
        try {
            minecraftClient.interactionManager.clickSlot(this.k.syncId, n2, n3, SlotActionType.SWAP, minecraftClient.player);
        }
        finally {
            this.b = false;
        }
    }

    public int t(ScreenHandler screenHandler, int n2) {
        return this.b && screenHandler == this.k ? 32768 : n2;
    }

    public boolean o() {
        return this.U() && !this.b && this.L != w.T;
    }

    public boolean armed() {
        return this.L == w.r;
    }

    public boolean W() {
        BlockHitResult blockHitResult;
        HitResult hitResult;
        if (!this.o()) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return !this.armed() || !((hitResult = minecraftClient.crosshairTarget) instanceof BlockHitResult) || !minecraftClient.world.getBlockState((blockHitResult = (BlockHitResult)hitResult).getBlockPos()).isOf(Blocks.field_10363) || this.I == null || blockHitResult.getBlockPos().getSquaredDistance(this.I) > 9.0;
    }

    public boolean O(MinecraftClient minecraftClient, Hand hand, BlockHitResult blockHitResult) {
        if (this.b) {
            return false;
        }
        if (this.U()) {
            return this.L != w.T;
        }
        if (this.j && this.connected() && hand == Hand.field_5808 && minecraftClient.world != null && minecraftClient.world.getBlockState(blockHitResult.getBlockPos()).isOf(Blocks.field_10363) && !minecraftClient.world.getBlockState(blockHitResult.getBlockPos()).get(LeverBlock.POWERED).booleanValue() && this.I != null && blockHitResult.getBlockPos().getSquaredDistance(this.I) <= 9.0) {
            this.R(minecraftClient);
        }
        return false;
    }

    public void blockUpdate(BlockPos blockPos, BlockState blockState) {
        if (this.I == null || !this.I.equals(blockPos)) {
            return;
        }
        boolean bl = blockState.contains(DispenserBlock.TRIGGERED) && blockState.get(DispenserBlock.TRIGGERED) != false;
        boolean bl2 = bl && !this.l;
        this.l = bl;
        if (bl2 && this.j && this.connected() && !this.U()) {
            this.R(MinecraftClient.getInstance());
        }
    }

    private void R(MinecraftClient minecraftClient) {
        DefaultedList<ItemStack> defaultedList = this.k.getStacks();
        if (!(m2.B(defaultedList) != null && this.s[0] >= 0 && ItemStack.areEqual(defaultedList.get(this.s[0]), this.K[0]) && ItemStack.areEqual(defaultedList.get(this.s[1]), this.K[1]) && this.k.getCursorStack().isEmpty())) {
            return;
        }
        this.p = -1;
        for (int i2 = 0; i2 < 9; ++i2) {
            if (!minecraftClient.player.getInventory().getStack(i2).isEmpty() || i2 == minecraftClient.player.getInventory().getSelectedSlot()) continue;
            this.p = i2;
            break;
        }
        if (this.p < 0) {
            return;
        }
        this.W = this.F();
        this.d = this.s[this.W - 1];
        this.D = this.s[2 - this.W];
        this.O = defaultedList.get(this.d).copy();
        this.t = defaultedList.get(this.D).copy();
        this.L = w.Q;
        this.X = System.nanoTime() + 15000000000L;
        this.S(this.D, this.p);
    }

    private void C(String string) {
        this.L = w.T;
        this.j = false;
        this.p = -1;
        CardEventLog.game((String)"50/50", (String)("Stopped: " + string + "; held item remains real, no replay"));
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player != null && minecraftClient.player.currentScreenHandler == this.k) {
            minecraftClient.setScreen(new Generic3x3ContainerScreen(this.k, minecraftClient.player.getInventory(), (Text)Text.literal("50/50 recovery")));
        }
    }

    public void tick(MinecraftClient minecraftClient) {
        if (minecraftClient.player == null || minecraftClient.world == null) {
            this.k = null;
            this.L = w.D;
            this.l = false;
            this.A = false;
            this.N = false;
            this.p = -1;
            return;
        }
        if (this.L == w.T) {
            if (minecraftClient.player.currentScreenHandler != this.k) {
                this.L = w.D;
                this.k = null;
                this.A = false;
            }
            return;
        }
        if (this.U()) {
            if (minecraftClient.player.currentScreenHandler != this.k) {
                this.C("container closed during transfer");
                return;
            }
            if (this.armed()) {
                if (!this.j || this.F() != this.W || System.nanoTime() > this.X) {
                    this.H();
                }
            } else if (System.nanoTime() > this.X) {
                this.C("server confirmation timed out");
            }
            return;
        }
        if (this.k != null && minecraftClient.player.currentScreenHandler != this.k) {
            this.k = null;
            this.A = false;
        }
        if (!this.j) {
            if (this.connected() && minecraftClient.currentScreen == null) {
                minecraftClient.player.closeHandledScreen();
            }
            this.N = false;
            return;
        }
        if (this.connected()) {
            return;
        }
        if (this.N && System.nanoTime() < this.X || minecraftClient.currentScreen != null || minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler) {
            return;
        }
        if (System.nanoTime() < this.h) {
            return;
        }
        this.I = this.q();
        if (this.I == null || minecraftClient.player.squaredDistanceTo(Vec3d.ofCenter(this.I)) > 16.0) {
            return;
        }
        this.N = true;
        this.A = false;
        this.X = System.nanoTime() + 5000000000L;
        this.h = System.nanoTime() + 5000000000L;
        this.b = true;
        try {
            minecraftClient.interactionManager.interactBlock(minecraftClient.player, Hand.field_5808, new BlockHitResult(Vec3d.ofCenter(this.I), Direction.field_11036, this.I, false));
        }
        finally {
            this.b = false;
        }
    }

    private static enum w {

        D,
        Q,
        r,
        t,
        T;

    }
}


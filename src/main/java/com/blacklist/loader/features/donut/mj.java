/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.RigTable
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.ly;
import com.blacklist.loader.features.donut.mp;
import com.blacklist.rig.RigTable;
import com.blacklist.rig.log.CardEventLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import net.minecraft.util.Hand;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.hit.HitResult;
import net.minecraft.block.LeverBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.Generic3x3ContainerScreen;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

public final class mj {
    private static final int[] I = new int[]{1, 3, 4, 5, 6, 7, 8, 9, 10};
    private static final long t = 15000000000L;
    private static final double L = 64.0;
    private static final mj C = new mj();
    private z Y = z.F;
    private boolean f;
    private boolean r;
    private boolean b;
    private boolean l;
    private boolean m;
    private boolean y;
    private boolean F;
    private boolean V;
    private boolean X;
    private final int[] A = new int[9];
    private final boolean[] n = new boolean[9];
    private final ItemStack[] P = new ItemStack[9];
    private final List<ItemStack> S = new ArrayList<ItemStack>();
    private Generic3x3ContainerScreenHandler g;
    private BlockPos p;
    private BlockPos j;
    private long c;
    private long B;
    private int o;
    private int e;
    private int M = -1;
    private int R = -1;
    private n s;
    private boolean x;
    private int q = -1;
    private String w;
    private long h;
    private final int[] O = new int[11];

    public static mj z() {
        return C;
    }

    private mj() {
        Arrays.fill(this.A, -1);
        Arrays.fill(this.O, -1);
    }

    public String a(MinecraftClient minecraftClient) {
        if (minecraftClient == null || minecraftClient.player == null) {
            return "Join a world before importing the hotbar.";
        }
        int[] nArray = new int[11];
        Arrays.fill(nArray, -1);
        HashSet<Integer> hashSet = new HashSet<Integer>();
        for (int i2 = 0; i2 < I.length; ++i2) {
            MapIdComponent mapIdComponent;
            int n2 = I.length - 1 - i2;
            ItemStack itemStack = minecraftClient.player.getInventory().getStack(n2);
            MapIdComponent mapIdComponent2 = mapIdComponent = itemStack != null && itemStack.isOf(Items.field_8204) ? itemStack.get(DataComponentTypes.field_49646) : null;
            if (mapIdComponent == null) {
                return "Visible hotbar slot " + (i2 + 1) + " must hold a filled card map.";
            }
            if (!hashSet.add(mapIdComponent.comp_2315())) {
                return "Each hotbar slot needs a different card map.";
            }
            nArray[mj.I[i2]] = mapIdComponent.comp_2315();
        }
        System.arraycopy(nArray, 0, this.O, 0, nArray.length);
        StringBuilder stringBuilder = new StringBuilder("Imported hotbar map mapping:");
        for (int n3 : I) {
            stringBuilder.append(' ').append(n3 == 1 ? "A" : Integer.valueOf(n3)).append("=map#").append(nArray[n3]);
        }
        CardEventLog.game((String)"Blackjack FO", (String)stringBuilder.toString());
        return null;
    }

    public int[] W() {
        return (int[])this.O.clone();
    }

    public void k(int[] nArray) {
        Arrays.fill(this.O, -1);
        if (nArray != null) {
            System.arraycopy(nArray, 0, this.O, 0, Math.min(nArray.length, this.O.length));
        }
    }

    public boolean hasImportedTemplates() {
        for (int n2 : I) {
            if (this.O[n2] >= 0) continue;
            return false;
        }
        return true;
    }

    public int w(int n2) {
        return n2 < 1 || n2 > 10 ? -1 : this.O[n2];
    }

    public int x(int n2) {
        return mj.M(this.O, n2);
    }

    static int M(int[] nArray, int n2) {
        if (n2 < 0 || nArray == null) {
            return -1;
        }
        for (int n3 : I) {
            if (n3 >= nArray.length || nArray[n3] != n2) continue;
            return n3;
        }
        return -1;
    }

    public void j(boolean bl) {
        if (bl && !this.f) {
            this.B = 0L;
            this.x = false;
        }
        this.f = bl;
    }

    public boolean r() {
        return this.f;
    }

    public boolean G() {
        return this.Y != z.F;
    }

    public int K() {
        if (!this.f || this.Y == z.w) {
            return -1;
        }
        return this.Y == z.F ? this.i() : this.M;
    }

    public int T(int n2, ItemStack itemStack) {
        if (this.Y == z.F || this.Y == z.w || itemStack == null || itemStack.isEmpty()) {
            return 0;
        }
        for (int i2 = 0; i2 < this.A.length; ++i2) {
            if (this.A[i2] != n2 || this.P[i2] == null || !ItemStack.areItemsAndComponentsEqual(itemStack, this.P[i2])) continue;
            return Math.min(itemStack.getCount(), this.P[i2].getCount());
        }
        return 0;
    }

    public boolean B() {
        return this.Y != z.F && this.Y != z.w && !this.l;
    }

    public boolean H() {
        return this.l;
    }

    public boolean C() {
        return this.B();
    }

    public boolean C(MinecraftClient minecraftClient) {
        Generic3x3ContainerScreen generic3x3ContainerScreen;
        Screen screen = minecraftClient.currentScreen;
        return screen instanceof Generic3x3ContainerScreen && (generic3x3ContainerScreen = (Generic3x3ContainerScreen)screen).getScreenHandler() == this.g;
    }

    public boolean y(MinecraftClient minecraftClient) {
        BlockHitResult blockHitResult;
        HitResult hitResult;
        if (!(this.f && this.g != null && minecraftClient.player != null && minecraftClient.player.currentScreenHandler == this.g && this.g.getCursorStack().isEmpty() && minecraftClient.currentScreen == null && (hitResult = minecraftClient.crosshairTarget) instanceof BlockHitResult && (blockHitResult = (BlockHitResult)hitResult).getBlockPos().equals(this.Z()))) {
            return false;
        }
        minecraftClient.setScreen(new Generic3x3ContainerScreen(this.g, minecraftClient.player.getInventory(), (Text)Text.translatable("container.dropper")));
        return true;
    }

    public int B(ScreenHandler screenHandler, int n2) {
        return this.l && screenHandler == this.g ? 32768 : n2;
    }

    public ItemStack F(ItemStack itemStack) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.Y == z.F || this.Y == z.w || minecraftClient.player == null) {
            return itemStack;
        }
        for (int n2 : this.A) {
            if (n2 < 0 || itemStack != minecraftClient.player.getInventory().getStack(n2)) continue;
            return ItemStack.EMPTY;
        }
        return itemStack;
    }

    public ItemStack U(MinecraftClient minecraftClient, ScreenHandler screenHandler, Slot slot2) {
        if (this.Y == z.F || this.Y == z.w || screenHandler != this.g || minecraftClient.player == null) {
            return null;
        }
        if (slot2.inventory == minecraftClient.player.getInventory()) {
            for (int n2 : this.A) {
                if (n2 != slot2.getIndex()) continue;
                return ItemStack.EMPTY;
            }
            return null;
        }
        return slot2.id >= 0 && slot2.id < 9 && this.P[slot2.id] != null ? this.P[slot2.id] : null;
    }

    private BlockPos Z() {
        return mp.c().j(RigTable.BLACKJACK_FO);
    }

    public void N(BlockPos blockPos) {
        if (this.l || !this.f || this.Y != z.F || !blockPos.equals(this.Z())) {
            return;
        }
        this.p = blockPos;
        this.b = true;
        this.r = false;
        this.c = System.nanoTime() + 3000000000L;
    }

    public void F(ScreenHandler screenHandler) {
        if (!(screenHandler instanceof Generic3x3ContainerScreenHandler)) {
            return;
        }
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
        mp mp2 = mp.c();
        if (!(this.b || mp2.t() == RigTable.BLACKJACK_FO && mp2.A() == generic3x3ContainerScreenHandler.syncId)) {
            return;
        }
        this.g = generic3x3ContainerScreenHandler;
        this.S.clear();
        this.m = false;
        this.r = false;
        this.b = false;
    }

    public boolean V(ScreenHandler screenHandler) {
        return this.f && this.Y != z.w && screenHandler == this.g && this.g.getCursorStack().isEmpty();
    }

    public boolean o(ScreenHandlerType<?> screenHandlerType, int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.b || !this.r || screenHandlerType != ScreenHandlerType.field_17328 || minecraftClient.player == null) {
            return false;
        }
        this.g = new Generic3x3ContainerScreenHandler(n2, minecraftClient.player.getInventory());
        minecraftClient.player.currentScreenHandler = this.g;
        this.m = false;
        this.r = false;
        return true;
    }

    public void z(int n2, List<ItemStack> list, ItemStack itemStack) {
        if (this.g == null || n2 != this.g.syncId || list.size() != this.g.slots.size()) {
            return;
        }
        this.S.clear();
        for (ItemStack itemStack2 : list) {
            this.S.add(itemStack2.copy());
        }
        this.m = true;
        this.k(itemStack);
    }

    public void d(int n2, int n3, ItemStack itemStack) {
        if (this.g == null || this.S.isEmpty() || this.Y == z.w) {
            return;
        }
        if (n2 == this.g.syncId && n3 >= 0 && n3 < this.S.size()) {
            this.S.set(n3, itemStack.copy());
        } else if (n2 == 0 && mj.Q(n3) >= 0 && n3 < this.S.size()) {
            this.S.set(n3, itemStack.copy());
        } else {
            return;
        }
        this.k(this.g.getCursorStack());
    }

    public void F(int n2, ItemStack itemStack) {
        if (this.g == null || this.S.isEmpty() || this.Y == z.w || n2 < 0 || n2 >= 36) {
            return;
        }
        this.S.set(mj.W(n2), itemStack.copy());
        this.k(this.g.getCursorStack());
    }

    private static int W(int n2) {
        return n2 < 9 ? 36 + n2 : n2;
    }

    static int N(int n2) {
        for (int i2 = 0; i2 < I.length; ++i2) {
            if (I[i2] != n2) continue;
            return i2;
        }
        return -1;
    }

    static boolean A(int n2, boolean bl, int n3, int n4) {
        return !bl && n2 + n3 > 21 && n2 + n4 > 21;
    }

    static int Q(int n2) {
        return n2 >= 9 && n2 < 45 ? n2 : -1;
    }

    private boolean G(boolean bl) {
        if (this.S.size() < 45) {
            return false;
        }
        for (int i2 = 0; i2 < 9; ++i2) {
            if (this.A[i2] < 0) continue;
            if (!ItemStack.areEqual(this.S.get(i2), bl ? ItemStack.EMPTY : this.P[i2])) {
                return false;
            }
            ItemStack itemStack = this.S.get(mj.W(this.A[i2]));
            if (!(bl ? !ItemStack.areEqual(itemStack, this.P[i2]) : !itemStack.isEmpty())) continue;
            return false;
        }
        return true;
    }

    private boolean p() {
        if (this.S.size() < 9) {
            return false;
        }
        for (int i2 = 0; i2 < 9; ++i2) {
            if (this.A[i2] >= 0 || this.P[i2] == null || this.P[i2].isEmpty() || ItemStack.areEqual(this.S.get(i2), this.P[i2])) continue;
            return true;
        }
        return false;
    }

    private void k(ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            return;
        }
        if (this.Y == z.A && this.G(true)) {
            this.Y = z.m;
            if (this.p() || this.V || !this.f || ly.P().i() != this.X) {
                this.T();
            } else {
                CardEventLog.game((String)"Blackjack FO", (String)((this.X ? "Dealer" : "Player") + " draw ready"));
            }
        } else if (this.Y == z.m && (this.p() || this.V || !this.G(true))) {
            this.T();
        } else if (this.Y == z.H) {
            this.d(false);
            if (this.Y == z.H && this.G(false)) {
                this.Y = z.F;
                this.V = false;
                Arrays.fill(this.A, -1);
                CardEventLog.game((String)"Blackjack FO", (String)"Other cards returned after dispenser draw");
            }
        }
    }

    static int k(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (bl && bl4) {
            return 0;
        }
        if (bl2 && bl3) {
            return 1;
        }
        return -1;
    }

    static boolean B(int n2, boolean bl) {
        return n2 == 1 && !bl;
    }

    static boolean X(boolean bl, boolean bl2, long l5, long l9) {
        return !bl && !bl2 && l5 >= l9;
    }

    private int n(int n2) {
        if (this.S.size() < 45) {
            return -1;
        }
        ItemStack itemStack = this.S.get(n2);
        ItemStack itemStack2 = this.S.get(mj.W(this.A[n2]));
        return mj.k(ItemStack.areEqual(itemStack, this.P[n2]), itemStack.isEmpty(), ItemStack.areEqual(itemStack2, this.P[n2]), itemStack2.isEmpty());
    }

    public void blockUpdate(BlockPos blockPos, BlockState blockState) {
        if (this.p == null) {
            return;
        }
        if (blockState.getBlock() instanceof LeverBlock && blockPos.getSquaredDistance(this.p) <= 9.0) {
            boolean bl = blockState.get(LeverBlock.POWERED);
            boolean bl2 = bl && (!blockPos.equals(this.j) || !this.F);
            this.j = blockPos.toImmutable();
            this.F = bl;
            if (bl2) {
                this.y("lever");
            }
            return;
        }
        if (!this.p.equals(blockPos)) {
            return;
        }
        boolean bl = blockState.getBlock() instanceof DispenserBlock && blockState.get(DispenserBlock.TRIGGERED) != false;
        boolean bl3 = bl && !this.y;
        this.y = bl;
        if (bl3) {
            this.y("dispenser");
        }
    }

    private void y(String string) {
        if (this.f && System.nanoTime() >= this.h) {
            int n2;
            int n3 = n2 = this.Y == z.F ? this.i() : -1;
            if (n2 > 0 && this.E(n2)) {
                this.x = true;
                ly ly2 = ly.P();
                this.q = ly2.H();
                this.w = ly2.l();
                CardEventLog.game((String)"Blackjack FO", (String)("Started rigging " + n2 + " for " + (ly2.i() ? "dealer" : "player") + " on " + string + ": player=" + ly2.n() + " dealer=" + ly2.z()));
            } else if (this.Y == z.F && (ly.P().i() || ly.P().n() >= 12)) {
                ly ly3 = ly.P();
                CardEventLog.game((String)"Blackjack FO", (String)((ly3.i() ? "Dealer" : "Player") + " draw unforced on " + string + ": transfer=" + String.valueOf((Object)this.Y) + " connected=" + this.m + " slots=" + this.S.size() + " cards=" + ly3.H() + " pending=" + ly3.F() + " player=" + ly3.n() + " dealer=" + ly3.z()));
            }
        }
    }

    private int i() {
        Object object;
        if (!this.m || this.S.size() < 45) {
            this.s = null;
            this.R = -1;
            return -1;
        }
        boolean[] blArray = new boolean[11];
        int n2 = 0;
        for (int i2 = 0; i2 < I.length; ++i2) {
            int n3;
            MapIdComponent mapIdComponent;
            object = this.S.get(i2);
            MapIdComponent mapIdComponent2 = mapIdComponent = ((ItemStack)object).isOf(Items.field_8204) ? object.get(DataComponentTypes.field_49646) : null;
            int n4 = this.hasImportedTemplates() ? (mapIdComponent == null ? -1 : this.x(mapIdComponent.comp_2315())) : (n3 = I[i2]);
            if (n3 < 1 || n3 > 10) continue;
            boolean bl = blArray[n3] = mapIdComponent != null;
            if (!blArray[n3]) continue;
            n2 |= 1 << n3;
        }
        ly ly2 = ly.P();
        if (this.x && (ly2.H() != this.q || !ly2.l().equals(this.w))) {
            this.x = false;
        }
        if (!((n)(object = new n(ly2.l(), ly2.n(), ly2.z(), ly2.E(), ly2.h(), ly2.H(), ly2.F(), n2))).equals(this.s)) {
            this.s = object;
            this.R = ly2.i() ? ly2.D(blArray) : ly2.I(blArray);
        }
        return this.x ? -1 : this.R;
    }

    public void w(BlockPos blockPos) {
        if (this.p == null || !this.p.equals(blockPos) || this.Y != z.A && this.Y != z.m) {
            return;
        }
        this.V = true;
        if (this.Y == z.m) {
            this.T();
        }
    }

    public void z(BlockPos blockPos) {
        if (this.f && this.p != null && blockPos.getSquaredDistance(this.p) <= 9.0) {
            this.h = System.nanoTime() + 2000000000L;
        }
    }

    static int[] I(int[] nArray, boolean[] blArray, boolean[] blArray2, int n2, int n3) {
        if (nArray.length != 9 || blArray.length != 9 || blArray2.length != 36 || n2 < 0 || n2 >= 9) {
            return null;
        }
        int n4 = -1;
        for (int i2 = 0; i2 < 9; ++i2) {
            if (!blArray[i2] || nArray[i2] != n3) continue;
            if (n4 >= 0) {
                return null;
            }
            n4 = i2;
        }
        if (n4 < 0) {
            return null;
        }
        int[] nArray2 = new int[9];
        Arrays.fill(nArray2, -1);
        nArray2[n4] = -2;
        boolean[] blArray3 = (boolean[])blArray2.clone();
        blArray3[n2] = true;
        for (int i3 = 0; i3 < 9; ++i3) {
            int n5;
            if (!blArray[i3] || i3 == n4) continue;
            int n6 = -1;
            for (n5 = 0; n5 < 9; ++n5) {
                if (blArray3[n5]) continue;
                n6 = n5;
                break;
            }
            if (n6 < 0) {
                for (n5 = 35; n5 >= 9; --n5) {
                    if (blArray3[n5]) continue;
                    n6 = n5;
                    break;
                }
            }
            if (n6 < 0) {
                return null;
            }
            nArray2[i3] = n6;
            blArray3[n6] = true;
        }
        return nArray2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean E(int n2) {
        int n3;
        int n4;
        int n5;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.m || this.g == null || minecraftClient.player == null || minecraftClient.player.currentScreenHandler != this.g || !this.g.getCursorStack().isEmpty() || this.S.size() < 45) {
            CardEventLog.game((String)"Blackjack FO", (String)"Skipped draw: dispenser not ready");
            return false;
        }
        int n6 = this.u(n2);
        MapIdComponent mapIdComponent = n6 < 0 ? null : this.S.get(n6).get(DataComponentTypes.field_49646);
        int n7 = n5 = mapIdComponent == null ? -1 : mapIdComponent.comp_2315();
        if (n5 < 0) {
            CardEventLog.game((String)"Blackjack FO", (String)("Skipped draw: no card template for rank " + n2));
            return false;
        }
        int[] nArray = new int[9];
        boolean[] blArray = new boolean[9];
        boolean[] blArray2 = new boolean[36];
        ly ly2 = ly.P();
        this.X = ly2.i();
        int n8 = ly2.z();
        boolean bl = ly2.h();
        for (n4 = 0; n4 < 9; ++n4) {
            int n9;
            ItemStack itemStack = this.S.get(n4);
            MapIdComponent mapIdComponent2 = itemStack.isOf(Items.field_8204) ? itemStack.get(DataComponentTypes.field_49646) : null;
            int n10 = nArray[n4] = mapIdComponent2 == null ? -1 : mapIdComponent2.comp_2315();
            int n11 = this.hasImportedTemplates() ? (mapIdComponent2 == null ? -1 : this.x(mapIdComponent2.comp_2315())) : (n9 = I[n4]);
            blArray[n4] = !(itemStack.isEmpty() || n4 != n6 && mapIdComponent2 != null && n9 >= 1 && (!this.X ? ly2.y(n2, n9) : mj.A(n8, bl, n2, n9)));
        }
        for (n4 = 0; n4 < 36; ++n4) {
            blArray2[n4] = !this.S.get(mj.W(n4)).isEmpty() || !minecraftClient.player.getInventory().getStack(n4).isEmpty();
        }
        int[] nArray2 = mj.I(nArray, blArray, blArray2, minecraftClient.player.getInventory().getSelectedSlot(), n5);
        if (nArray2 == null) {
            CardEventLog.game((String)"Blackjack FO", (String)"Skipped draw: card missing/duplicated or not enough empty inventory slots");
            return false;
        }
        Arrays.fill(this.A, -1);
        Arrays.fill(this.n, false);
        for (n3 = 0; n3 < 9; ++n3) {
            this.P[n3] = this.S.get(n3).copy();
            this.A[n3] = nArray2[n3] >= 0 ? nArray2[n3] : -1;
        }
        this.Y = z.A;
        this.M = n2;
        this.V = false;
        this.o = 0;
        this.e = 0;
        this.c = System.nanoTime() + 15000000000L;
        this.l = true;
        try {
            for (n3 = 0; n3 < 9; ++n3) {
                if (this.A[n3] < 0) continue;
                this.U(n3, this.A[n3], false, minecraftClient);
            }
        }
        catch (RuntimeException runtimeException) {
            this.O("removal click failed");
            boolean bl2 = false;
            return bl2;
        }
        finally {
            this.l = false;
        }
        return true;
    }

    private int u(int n2) {
        if (!this.hasImportedTemplates()) {
            return mj.N(n2);
        }
        int n3 = this.w(n2);
        if (n3 < 0 || this.S.size() < 9) {
            return -1;
        }
        int n4 = -1;
        for (int i2 = 0; i2 < 9; ++i2) {
            MapIdComponent mapIdComponent;
            MapIdComponent mapIdComponent2 = mapIdComponent = this.S.get(i2).isOf(Items.field_8204) ? this.S.get(i2).get(DataComponentTypes.field_49646) : null;
            if (mapIdComponent == null || mapIdComponent.comp_2315() != n3) continue;
            if (n4 >= 0) {
                return -1;
            }
            n4 = i2;
        }
        return n4;
    }

    private void T() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.Y == z.w) {
            return;
        }
        if (minecraftClient.player == null || minecraftClient.player.currentScreenHandler != this.g || !this.g.getCursorStack().isEmpty() || this.S.size() < 45) {
            this.O("return state changed");
            return;
        }
        this.Y = z.H;
        this.c = System.nanoTime() + 15000000000L;
        Arrays.fill(this.n, false);
        this.d(true);
        this.k(this.g.getCursorStack());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void d(boolean bl) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.player.currentScreenHandler != this.g || this.S.size() < 45) {
            return;
        }
        StringBuilder stringBuilder = new StringBuilder();
        this.l = true;
        try {
            int n2 = 0;
            for (int i2 = 0; i2 < 9; ++i2) {
                if (this.A[i2] < 0) continue;
                int n3 = this.n(i2);
                if (n3 == 0) {
                    ++n2;
                    continue;
                }
                if (n2 > this.e) {
                    this.e = n2;
                    this.o = 0;
                    this.c = System.nanoTime() + 15000000000L;
                }
                if (n3 < 0) {
                    if (!bl) continue;
                    stringBuilder.append(' ').append(i2 + 1).append('[').append(this.S.get(i2)).append(" / ").append(this.S.get(mj.W(this.A[i2]))).append(']');
                    continue;
                }
                if (!mj.B(n3, this.n[i2])) continue;
                this.U(i2, this.A[i2], true, minecraftClient);
                this.n[i2] = true;
            }
        }
        catch (RuntimeException runtimeException) {
            this.O("return click failed");
        }
        finally {
            this.l = false;
        }
        if (!stringBuilder.isEmpty()) {
            CardEventLog.game((String)"Blackjack FO", (String)("Waiting for changed slots:" + String.valueOf(stringBuilder)));
        }
    }

    private void U(int n2, int n3, boolean bl, MinecraftClient minecraftClient) {
        if (n3 < 9) {
            minecraftClient.interactionManager.clickSlot(this.g.syncId, n2, n3, SlotActionType.SWAP, minecraftClient.player);
        } else {
            int n4 = bl ? mj.W(n3) : n2;
            int n5 = bl ? n2 : mj.W(n3);
            minecraftClient.interactionManager.clickSlot(this.g.syncId, n4, 0, SlotActionType.PICKUP, minecraftClient.player);
            minecraftClient.interactionManager.clickSlot(this.g.syncId, n5, 0, SlotActionType.PICKUP, minecraftClient.player);
        }
    }

    private void O(String string) {
        this.Y = z.w;
        this.f = false;
        CardEventLog.game((String)"Blackjack FO", (String)("Stopped: " + string + "; inspect real slots, no automatic replay"));
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player != null && minecraftClient.player.currentScreenHandler == this.g) {
            minecraftClient.setScreen(new Generic3x3ContainerScreen(this.g, minecraftClient.player.getInventory(), (Text)Text.literal("Blackjack FO recovery")));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void tick(MinecraftClient minecraftClient) {
        if (minecraftClient.player == null || minecraftClient.world == null) {
            this.g = null;
            this.Y = z.F;
            this.V = false;
            this.y = false;
            this.m = false;
            this.b = false;
            this.r = false;
            this.F = false;
            this.j = null;
            Arrays.fill(this.A, -1);
            return;
        }
        if (this.Y == z.w) {
            if (minecraftClient.player.currentScreenHandler != this.g) {
                this.Y = z.F;
                this.g = null;
                this.m = false;
            }
            return;
        }
        if (this.Y != z.F) {
            if (minecraftClient.player.currentScreenHandler != this.g) {
                this.O("container closed during transfer");
                return;
            }
            if (this.Y == z.m && (!this.f || ly.P().i() != this.X || this.p != null && minecraftClient.player.squaredDistanceTo(Vec3d.ofCenter(this.p)) > 64.0)) {
                this.T();
            } else if (this.Y != z.m && System.nanoTime() > this.c) {
                if (this.Y == z.A || this.Y == z.H && this.o++ == 0) {
                    CardEventLog.game((String)"Blackjack FO", (String)("Returning parked cards after " + String.valueOf((Object)this.Y) + " confirmation timeout"));
                    if (this.Y == z.A && this.V && this.S.size() >= 45) {
                        for (int i2 = 0; i2 < 9; ++i2) {
                            if (this.A[i2] < 0 || !this.S.get(i2).isEmpty() || !this.S.get(mj.W(this.A[i2])).isEmpty()) continue;
                            this.A[i2] = -1;
                        }
                    }
                    this.T();
                } else {
                    this.O("server confirmation timed out in " + String.valueOf((Object)this.Y));
                }
            }
            return;
        }
        if (this.g != null && minecraftClient.player.currentScreenHandler != this.g) {
            this.g = null;
            this.m = false;
            this.S.clear();
            this.B = 0L;
        }
        if (!this.f) {
            if (this.m && this.g != null && minecraftClient.currentScreen == null) {
                minecraftClient.player.closeHandledScreen();
            }
            this.r = false;
            return;
        }
        long l5 = System.nanoTime();
        if (this.b && l5 < this.c) {
            return;
        }
        this.b = false;
        if (this.g != null && mj.X(this.m, minecraftClient.currentScreen != null, l5, this.c)) {
            minecraftClient.player.closeHandledScreen();
            this.g = null;
            this.S.clear();
            this.r = false;
            this.B = 0L;
            CardEventLog.game((String)"Blackjack FO", (String)"Dispenser opening timed out; reconnecting");
        }
        if (this.m) {
            return;
        }
        if (minecraftClient.currentScreen != null || minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler || l5 < this.B) {
            return;
        }
        this.p = this.Z();
        if (this.p == null || minecraftClient.player.squaredDistanceTo(Vec3d.ofCenter(this.p)) > 64.0) {
            return;
        }
        this.r = true;
        this.c = System.nanoTime() + 3000000000L;
        this.B = System.nanoTime() + 3000000000L;
        this.l = true;
        try {
            minecraftClient.interactionManager.interactBlock(minecraftClient.player, Hand.field_5808, new BlockHitResult(Vec3d.ofCenter(this.p), Direction.field_11036, this.p, false));
        }
        finally {
            this.l = false;
        }
    }

    private static enum z {

        F,
        A,
        m,
        H,
        w;

    }

    private static final class n {
        private final String V;
        private final int c;
        private final int g;
        private final boolean t;
        private final boolean P;
        private final int C;
        private final int F;
        private final int s;

        private n(String string, int n2, int n3, boolean bl, boolean bl2, int n4, int n5, int n6) {
            this.V = string;
            this.c = n2;
            this.g = n3;
            this.t = bl;
            this.P = bl2;
            this.C = n4;
            this.F = n5;
            this.s = n6;
        }




        public String X() {
            return this.V;
        }

        public int playerTotal() {
            return this.c;
        }

        public int t() {
            return this.g;
        }

        public boolean Q() {
            return this.t;
        }

        public boolean O() {
            return this.P;
        }

        public int dealtCards() {
            return this.C;
        }

        public int w() {
            return this.F;
        }

        public int F() {
            return this.s;
        }
    }
}


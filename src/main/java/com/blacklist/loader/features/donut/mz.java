/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.HeldMapRendererAccess
 *  com.blacklist.rig.RigTable
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.g;
import com.blacklist.loader.features.donut.li;
import com.blacklist.loader.features.donut.lm;
import com.blacklist.loader.features.donut.m_;
import com.blacklist.loader.features.donut.mk;
import com.blacklist.loader.features.donut.mp;
import com.blacklist.loader.features.donut.mt;
import com.blacklist.loader.features.donut.mx;
import com.blacklist.loader.features.donut.n;
import com.blacklist.rig.HeldMapRendererAccess;
import com.blacklist.rig.RigTable;
import com.blacklist.rig.log.CardEventLog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.Generic3x3ContainerScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

@Environment(value=EnvType.CLIENT)
public final class mz
extends mt {
    private static final mz LI = new mz();
    private final Map<Integer, Integer> LJ = new HashMap<Integer, Integer>();
    private final Map<Integer, ItemStack> L5 = new HashMap<Integer, ItemStack>();
    private ItemStack[] Lm;
    private Map<Integer, Integer> Lt;
    private d Lx = d.r;
    private d LC = d.r;
    private int Lo = -1;
    private int Lr = -1;
    private int Lh = -1;
    private ItemStack Lb = ItemStack.EMPTY;
    private int LH = -1;
    private int Lv;
    private int LF;
    private boolean Le;
    private String LA;
    private BlockPos LN;
    private int LV = -1;
    private ClientWorld LL;
    private long LO = -1L;
    private c L4;
    private int L0 = -1;
    private ItemStack L7;
    private boolean L2;
    private long L1;
    private boolean LK;
    private boolean Ld;
    private long Lu;
    private String LU = "no map change";

    private mz() {
    }

    public static mz Us() {
        return LI;
    }

    public d c() {
        return this.Lx;
    }

    public String g() {
        return this.Lx.k();
    }

    public int W() {
        return this.Lo;
    }

    public int Ub() {
        return this.LH;
    }

    public boolean U9() {
        return this.Le;
    }

    public int S(int n2) {
        return this.LJ.getOrDefault(this.w(n2), 0);
    }

    public void setTarget(String string) {
        d d2 = "higher".equalsIgnoreCase(string) ? d.t : (this.Lx = "lower".equalsIgnoreCase(string) ? d.y : d.r);
        if (this.Lx == d.r) {
            this.UK();
        }
    }

    public void D() {
        this.setTarget(switch (this.Lx.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "higher";
            case 1 -> "lower";
            case 2 -> "off";
        });
    }

    public void UK() {
        this.U();
        this.Lh = -1;
        this.Lr = -1;
        this.Lo = -1;
        this.Lb = ItemStack.EMPTY;
        this.Lt = null;
        this.LF = 0;
    }

    @Override
    public void U() {
        this.Le = false;
        this.LH = -1;
        if (this.L4 != null) {
            this.O();
        } else {
            this.LJ.clear();
        }
    }

    @Override
    protected boolean r() {
        return false;
    }

    @Override
    protected BlockPos K(MinecraftClient minecraftClient) {
        mp mp2 = mp.c();
        return mp2.i(RigTable.HIGHER_LOWER).contains(this.h()) ? mp2.Q(this.h()) : null;
    }

    @Override
    public boolean P() {
        return this.Le && this.LH > 0;
    }

    @Override
    public int t() {
        return this.P() ? this.LH : -1;
    }

    @Override
    public int q(int n2) {
        return n2 == 0 ? this.t() : -1;
    }

    @Override
    public String pendingLabel() {
        return this.t() < 1 ? "none" : String.valueOf(this.t());
    }

    @Override
    public int J(int n2) {
        return n2 >= 1 && n2 <= 9 ? n2 - 1 : -1;
    }

    @Override
    public void l(String string) {
        if (Objects.equals(string, this.h())) {
            return;
        }
        if (this.h() != null) {
            this.UK();
        }
        super.l(string);
    }

    @Override
    public boolean h(MinecraftClient minecraftClient) {
        ScreenHandler screenHandler;
        boolean bl = super.h(minecraftClient);
        if (minecraftClient != null && minecraftClient.player != null && (screenHandler = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler) {
            Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
            for (int i2 = 0; i2 < 9; ++i2) {
                ItemStack itemStack = generic3x3ContainerScreenHandler.getSlot(i2).getStack();
                int n2 = this.O(itemStack);
                if (n2 <= 0) continue;
                this.L5.put(n2, itemStack.copyWithCount(1));
            }
        }
        return bl;
    }

    public void C(MinecraftClient minecraftClient) {
        this.f(minecraftClient);
        if (minecraftClient == null || minecraftClient.player == null || !lm.o().G || this.Lx == d.r || this.Le || this.v()) {
            return;
        }
        mt mt2 = mt.j();
        if (mt2 != this && mt2.v()) {
            return;
        }
        this.Lm = mz.Z(minecraftClient);
        if (this.Lo > 0) {
            int n2;
            int n3 = n2 = this.Lr >= 0 && this.Lr < this.Lm.length && !this.Lb.isEmpty() && mz.m(this.Lb, this.Lm[this.Lr]) ? this.Lr : -1;
            if (n2 < 0) {
                for (int i2 = 0; i2 < this.Lm.length; ++i2) {
                    if (this.Lb.isEmpty() || !mz.m(this.Lb, this.Lm[i2])) continue;
                    if (n2 >= 0) {
                        this.U();
                        CardEventLog.game((String)"HigherLower", (String)"Activation disarmed: moved reference stack is ambiguous");
                        return;
                    }
                    n2 = i2;
                }
            }
            if (n2 < 0) {
                this.UK();
                CardEventLog.game((String)"HigherLower", (String)"Previous reference removed; waiting for first card of new round");
            } else {
                this.Lr = n2;
            }
        }
        this.LJ.clear();
        this.LJ.putAll(mz.y(this.Lm));
        if (this.Lo < 1 && this.Lt == null) {
            this.Lt = mz.U(minecraftClient);
        }
        this.Lh = this.Lo;
        this.LC = this.Lx;
        this.LA = this.h();
        BlockPos blockPos = this.K(minecraftClient);
        this.LN = blockPos == null ? null : blockPos.toImmutable();
        this.LH = this.UD();
        this.LV = this.K(this.LH);
        this.Le = true;
        this.Lv = 0;
        this.LU = "no map change";
        CardEventLog.debug((String)("HigherLower Activation target=" + this.LC.k() + " reference=" + this.Lh + " recommendation=" + this.LH));
    }

    @Override
    public void v(int n2, int n3, int n4) {
        this.f(MinecraftClient.getInstance());
    }

    private void f(MinecraftClient minecraftClient) {
        boolean bl;
        int n2;
        int n3;
        if (!this.Le || this.L4 != null || minecraftClient == null || minecraftClient.player == null) {
            return;
        }
        ItemStack[] ItemStackArray = mz.Z(minecraftClient);
        Map<Integer, Integer> map = mz.y(ItemStackArray);
        int n4 = -1;
        int n5 = -1;
        for (n3 = 0; n3 < ItemStackArray.length; ++n3) {
            if (mz.Y(ItemStackArray[n3], this.Lm[n3])) continue;
            ItemStack itemStack = this.Lm[n3];
            ItemStack itemStack2 = ItemStackArray[n3];
            n2 = this.O(itemStack2);
            if (n4 >= 0 || n2 < 1 || !itemStack.isEmpty() && !mz.m(itemStack, itemStack2) || itemStack2.getCount() != itemStack.getCount() + 1) {
                this.LU = "slot=" + n3 + " reason=" + (n4 >= 0 ? "multiple map changes" : (n2 < 1 ? "unrecognized or removed map" : (!itemStack.isEmpty() && !mz.m(itemStack, itemStack2) ? "origin/components changed" : "not +1"))) + " before=" + mz.r(itemStack) + " after=" + mz.r(itemStack2);
                return;
            }
            n4 = n3;
            n5 = n2;
        }
        if (n4 < 0 || map.getOrDefault(mz.A(ItemStackArray[n4]), 0) != this.LJ.getOrDefault(mz.A(ItemStackArray[n4]), 0) + 1) {
            this.LU = "reason=no +1 map total arrival=" + n4;
            return;
        }
        int n6 = this.LC == d.t ? (n5 > this.Lh ? 1 : 0) : (n3 = n5 < this.Lh ? 1 : 0);
        if (this.Lh < 1 || this.LH < 1 || n3 != 0 || n5 == this.LH) {
            this.g(n5, n4);
            return;
        }
        if (mk.Y(minecraftClient) && mk.h(this, n4, this.LH)) {
            int n7 = this.LH;
            this.H(n7, n4, n5, true);
            return;
        }
        int n8 = -1;
        boolean bl2 = bl = this.LH == this.Lh;
        if (bl && this.Lr >= 0 && this.O(this.Lm[this.Lr]) == this.LH) {
            n8 = this.Lr;
        } else if (!bl) {
            n2 = this.Lr >= 0 && this.Lr < 9 ? this.Lr : minecraftClient.player.getInventory().getSelectedSlot();
            for (int i2 = 1; i2 <= 9; ++i2) {
                int n9 = (n2 + i2) % 9;
                if (!this.Lm[n9].isEmpty() || !ItemStackArray[n9].isEmpty() && n9 != n4) continue;
                n8 = n9;
                break;
            }
        }
        ItemStack itemStack3 = this.L5.get(this.LH);
        if (bl && n8 >= 0) {
            itemStack3 = this.Lm[n8].copyWithCount(1);
        }
        if (itemStack3 == null || mz.A(itemStack3) != this.w(this.LH) || n8 < 0 || this.LN == null || bl && (!mz.m(this.Lm[n8], itemStack3) || this.Lm[n8].getCount() >= itemStack3.getMaxCount())) {
            CardEventLog.game((String)"HigherLower", (String)"Exchange unavailable: destination, components, capacity or assignment");
            this.g(n5, n4);
            return;
        }
        c c2 = new c(this.LA, this.LN, this.LC, this.Lh, this.LH, n5, n4, n8, this.Lm, ItemStackArray[n4], this.LJ);
        c2.C = this.LV;
        c2.y.merge(this.w(c2.D), 1, Integer::sum);
        c2.R.put(n4, c2.U[n4].copy());
        c2.R.put(n8, itemStack3.copyWithCount(c2.U[n8].getCount() + 1));
        this.L4 = c2;
        c2.h = 1;
        this.Le = false;
        this.e(minecraftClient);
        CardEventLog.game((String)"HigherLower", (String)("One-card exchange real=" + n5 + " ->" + c2.D + " target=" + c2.j.k() + " reference=" + c2.q + " arrival=" + n4 + " destination=" + n8));
        this.U0();
    }

    private void g(int n2, int n3) {
        this.H(n2, n3, n2, false);
    }

    private void H(int n2, int n3, int n4, boolean bl) {
        if (this.L4 == null) {
            CardEventLog.game((String)"HigherLower", (String)CardEventLog.outcome((String)Integer.toString(n4), (String)Integer.toString(n2), (this.Lh > 0 && this.LH > 0 ? 1 : 0) != 0, (boolean)bl));
        }
        this.Lo = n2;
        this.Lr = n3;
        this.Lb = MinecraftClient.getInstance().player.getInventory().getStack(n3).copyWithCount(1);
        this.Le = false;
        this.LH = -1;
        this.LJ.clear();
    }

    @Override
    public void tick(MinecraftClient minecraftClient) {
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null) {
            this.L4 = null;
            this.L0 = -1;
            this.UK();
            this.LL = null;
            return;
        }
        if (this.LL != null && this.LL != minecraftClient.world) {
            this.L4 = null;
            this.L0 = -1;
            this.UK();
        }
        if (this.LL == minecraftClient.world && this.LO == minecraftClient.world.getTime()) {
            return;
        }
        this.LL = minecraftClient.world;
        this.LO = minecraftClient.world.getTime();
        if (this.L4 != null) {
            ++this.L4.h;
            this.o(minecraftClient);
            return;
        }
        if (!lm.o().G) {
            return;
        }
        this.f(minecraftClient);
        if (this.Le && ++this.Lv > 100) {
            CardEventLog.game((String)"HigherLower", (String)("Draw timed out: " + this.LU + " baselineMapCounts=" + String.valueOf(this.LJ) + " receivedMapCounts=" + String.valueOf(mz.y(mz.Z(minecraftClient)))));
            this.U();
        }
        if (this.L4 == null && !this.Le && this.Lo > 0 && this.Lt != null) {
            Map<Integer, Integer> map = mz.U(minecraftClient);
            int n2 = 0;
            for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
                n2 += Math.max(0, entry.getValue() - this.Lt.getOrDefault(entry.getKey(), 0));
            }
            int n3 = this.LF = n2 == 0 ? this.LF + 1 : 0;
            if (this.LF >= 6) {
                this.UK();
            }
        }
    }

    private void o(MinecraftClient minecraftClient) {
        c c2 = this.L4;
        if (!c2.I && c2.o.S(c2.s) || !Objects.equals(c2.a, this.h()) || !c2.w.equals(this.K(minecraftClient))) {
            this.V("timeout or assignment changed step=" + c2.F + " sync=" + c2.z + " ready=" + c2.c + " " + c2.e.t());
        }
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        if (c2.z < 0) {
            if (c2.h >= 100) {
                this.V("dispenser did not open; no cards moved");
            }
            if (c2.Y) {
                if (!screenHandler.getCursorStack().isEmpty()) {
                    c2.R.clear();
                    this.L0 = -1;
                }
                this.w(minecraftClient, false);
                return;
            }
            if (minecraftClient.currentScreen == null && screenHandler == minecraftClient.player.playerScreenHandler && screenHandler.getCursorStack().isEmpty() && c2.e.L(c2.h)) {
                this.N(minecraftClient, c2);
            }
            return;
        }
        if (!(screenHandler instanceof Generic3x3ContainerScreenHandler) || screenHandler != c2.H || screenHandler.syncId != c2.z) {
            this.V("handler replaced");
            c2.R.clear();
            this.L0 = -1;
            this.w(minecraftClient, false);
            return;
        }
        if (c2.B) {
            return;
        }
        if (!c2.c || minecraftClient.interactionManager == null) {
            if (c2.Y) {
                this.g(minecraftClient, screenHandler, c2);
            }
            return;
        }
        if (!c2.Y && !c2.e.S()) {
            return;
        }
        if (c2.I) {
            if (c2.o.s(c2.J < 0 || li.N(c2.d.get(c2.J), c2.G), li.N(c2.d.get(c2.l), c2.W), li.N(c2.Q, c2.V))) {
                CardEventLog.debug((String)("HigherLower Click confirmed " + mz.m(c2)));
                c2.I = false;
                if (!c2.Y && c2.F == 3) {
                    c2.R.put(c2.A, c2.d.get(c2.l).copy());
                }
                c2.m = 0;
                if (!c2.Y) {
                    c2.F += 3;
                }
            } else {
                if (c2.o.O()) {
                    this.V("click not confirmed; no replay " + mz.m(c2));
                    this.g(minecraftClient, screenHandler, c2);
                }
                return;
            }
        }
        if (c2.Y) {
            this.f(minecraftClient, screenHandler, c2);
            return;
        }
        int n2 = mz.D(screenHandler, minecraftClient, c2.x);
        int n3 = mz.D(screenHandler, minecraftClient, c2.A);
        if (n2 < 0 || n3 < 0) {
            this.V("player slots missing");
            return;
        }
        if (c2.F == 0) {
            int n4;
            if (!screenHandler.getCursorStack().isEmpty()) {
                this.V("occupied cursor");
                return;
            }
            for (n4 = 0; n4 < c2.U.length; ++n4) {
                ItemStack itemStack = n4 == c2.x ? c2.t.copyWithCount(c2.U[n4].getCount() + 1) : c2.U[n4];
                ItemStack itemStack2 = minecraftClient.player.getInventory().getStack(n4);
                if (n4 != c2.x && n4 != c2.A ? mz.Y(itemStack2, itemStack) : li.N(itemStack2, itemStack)) continue;
                this.V("inventory changed before extraction slot=" + n4 + " expected=" + mz.r(itemStack) + " received=" + mz.r(itemStack2));
                return;
            }
            if (c2.S < 0) {
                for (n4 = 0; n4 < 9; ++n4) {
                    if (n4 == c2.C || !ItemStack.areItemsAndComponentsEqual(screenHandler.getSlot(n4).getStack(), screenHandler.getSlot(n2).getStack()) || !ItemStack.areItemsAndComponentsEqual(c2.d.get(n4), c2.d.get(n2)) || !mz.m(screenHandler.getSlot(n4), c2.t, 1)) continue;
                    c2.S = n4;
                    break;
                }
                for (n4 = 0; n4 < 9; ++n4) {
                    if (c2.S >= 0 || n4 == c2.C || !screenHandler.getSlot(n4).getStack().isEmpty() || !c2.d.get(n4).isEmpty() || !mz.m(screenHandler.getSlot(n4), c2.t, 1)) continue;
                    c2.S = n4;
                    break;
                }
            }
            if (!(c2.C >= 0 && c2.C < 9 && c2.S >= 0 && this.O(screenHandler.getSlot(c2.C).getStack()) == c2.D && screenHandler.getSlot(c2.C).canTakeItems(minecraftClient.player) && screenHandler.getSlot(n3).canInsert(screenHandler.getSlot(c2.C).getStack()) && (c2.U[c2.A].isEmpty() || mz.m(c2.U[c2.A], screenHandler.getSlot(c2.C).getStack())) && c2.U[c2.A].getCount() + 1 <= screenHandler.getSlot(n3).getMaxItemCount(screenHandler.getSlot(c2.C).getStack()) && screenHandler.getSlot(n2).canTakeItems(minecraftClient.player))) {
                this.V("source, return space, or destination unavailable");
                return;
            }
            ItemStack itemStack3 = screenHandler.getSlot(c2.C).getStack();
            if (!(c2.U[c2.A].isEmpty() || ItemStack.areItemsAndComponentsEqual(itemStack3, screenHandler.getSlot(n3).getStack()) && ItemStack.areItemsAndComponentsEqual(c2.d.get(c2.C), c2.d.get(n3)))) {
                this.V("replacement destination has incompatible vanilla components");
                return;
            }
            c2.f = itemStack3.copy();
            c2.i = screenHandler.getSlot(c2.S).getStack().copy();
            c2.R.put(c2.A, itemStack3.copyWithCount(c2.U[c2.A].getCount() + 1));
            this.e(minecraftClient, screenHandler, n2, c2.S);
        } else if (c2.F == 3) {
            if (!(screenHandler.getCursorStack().isEmpty() && li.N(screenHandler.getSlot(c2.C).getStack(), c2.f) && li.N(screenHandler.getSlot(n2).getStack(), c2.U[c2.x]) && li.N(screenHandler.getSlot(n3).getStack(), c2.U[c2.A]) && mz.m(screenHandler.getSlot(n3), screenHandler.getSlot(c2.C).getStack(), 1))) {
                this.V("replacement source changed");
                return;
            }
            this.e(minecraftClient, screenHandler, c2.C, n3);
        } else {
            boolean bl = c2.Q.isEmpty() && screenHandler.getCursorStack().isEmpty() && c2.y.equals(mz.y(mz.Z(minecraftClient))) && li.N(c2.d.get(c2.C), c2.f.copyWithCount(c2.f.getCount() - 1)) && li.N(c2.d.get(c2.S), c2.t.copyWithCount(c2.i.getCount() + 1));
            for (int i2 = 0; i2 < c2.U.length && bl; ++i2) {
                boolean bl2;
                int n5 = mz.D(screenHandler, minecraftClient, i2);
                ItemStack itemStack4 = i2 == c2.A ? c2.R.get(i2) : c2.U[i2];
                boolean bl3 = bl2 = i2 == c2.x || i2 == c2.A;
                boolean bl4 = n5 >= 0 && (bl2 ? li.N(c2.d.get(n5), itemStack4) && li.N(minecraftClient.player.getInventory().getStack(i2), itemStack4) : mz.Y(c2.d.get(n5), itemStack4) && mz.Y(minecraftClient.player.getInventory().getStack(i2), itemStack4)) ? true : (bl = false);
                if (bl) continue;
                this.V("final slot=" + i2 + " expected=" + mz.r(itemStack4) + " server=" + (n5 < 0 ? "missing" : mz.r(c2.d.get(n5))) + " local=" + mz.r(minecraftClient.player.getInventory().getStack(i2)));
            }
            if (!bl) {
                this.V("final quantity ledger mismatch expectedCounts=" + String.valueOf(c2.y) + " receivedCounts=" + String.valueOf(mz.y(mz.Z(minecraftClient))) + " source=" + mz.r(c2.d.get(c2.C)) + " expectedSource=" + mz.r(c2.f.copyWithCount(c2.f.getCount() - 1)) + " deposit=" + mz.r(c2.d.get(c2.S)) + " expectedDeposit=" + mz.r(c2.t.copyWithCount(c2.i.getCount() + 1)));
                return;
            }
            this.w(minecraftClient, true);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void e(MinecraftClient minecraftClient, ScreenHandler screenHandler, int n2, int n3) {
        c c2 = this.L4;
        if (c2.I || c2.Y || c2.B) {
            return;
        }
        if (!(c2.c && screenHandler == c2.H && c2.d.size() == screenHandler.slots.size() && c2.Q.isEmpty() && screenHandler.getCursorStack().isEmpty())) {
            this.V("batch requires known handler and empty authoritative cursor");
            return;
        }
        for (int i2 = 0; i2 < c2.d.size(); ++i2) {
            if (li.N(screenHandler.getSlot(i2).getStack(), c2.d.get(i2))) continue;
            this.V("pre-batch local/server mismatch slot=" + i2);
            this.g(minecraftClient, screenHandler, c2);
            return;
        }
        Slot slot2 = screenHandler.getSlot(n2);
        Slot slot3 = screenHandler.getSlot(n3);
        ItemStack itemStack = slot2.getStack().copy();
        ItemStack itemStack2 = slot3.getStack().copy();
        ItemStack itemStack3 = c2.d.get(n2);
        ItemStack itemStack4 = c2.d.get(n3);
        boolean bl = !(!itemStack2.isEmpty() && !ItemStack.areItemsAndComponentsEqual(itemStack, itemStack2) || !itemStack4.isEmpty() && !ItemStack.areItemsAndComponentsEqual(itemStack3, itemStack4));
        n.i i3 = n.W(n2, n3, itemStack3.getCount(), itemStack4.getCount(), bl, Math.min(slot2.getMaxItemCount(itemStack3), itemStack3.getMaxCount()), Math.min(slot3.getMaxItemCount(itemStack3), itemStack3.getMaxCount()));
        n.i i4 = n.W(n2, n3, itemStack.getCount(), itemStack2.getCount(), bl, Math.min(slot2.getMaxItemCount(itemStack), itemStack.getMaxCount()), Math.min(slot3.getMaxItemCount(itemStack), itemStack.getMaxCount()));
        if (!(i3 != null && i3.equals(i4) && slot2.canTakeItems(minecraftClient.player) && slot3.canInsert(itemStack) && slot3.canInsert(itemStack3) && (i3.u() != 3 || slot2.canInsert(itemStack) && slot2.canInsert(itemStack3)))) {
            this.V("unsafe batch: source, capacity or vanilla component merge mismatch");
            return;
        }
        c2.J = n2;
        c2.G = itemStack3.copyWithCount(i3.f().K());
        c2.l = n3;
        c2.W = (itemStack4.isEmpty() ? itemStack3 : itemStack4).copyWithCount(i3.i().K());
        c2.V = ItemStack.EMPTY;
        c2.I = true;
        c2.m = 0;
        ClientPlayNetworkHandler clientPlayNetworkHandler = minecraftClient.getNetworkHandler();
        PlayerListEntry playerListEntry = clientPlayNetworkHandler == null ? null : clientPlayNetworkHandler.getPlayerListEntry(minecraftClient.player.getUuid());
        c2.o.u(playerListEntry == null ? 0 : playerListEntry.getLatency());
        c2.o.u(screenHandler, n3, n2, this.Lu);
        c2.n = "none";
        c2.M = "none";
        c2.O = "none";
        for (int i5 = 0; i5 < i3.u(); ++i5) {
            int n4;
            int n5;
            int n6;
            int n7 = n6 = i5 == 1 ? n3 : n2;
            c2.L = n5 = i5 == 0 ? i3.J() : (i5 == 1 ? 1 : 0);
            this.LK = i5 == i3.u() - 1;
            try {
                minecraftClient.interactionManager.clickSlot(screenHandler.syncId, n6, n5, SlotActionType.PICKUP, minecraftClient.player);
            }
            finally {
                this.LK = false;
            }
            int n8 = i5 == 2 ? i3.f().K() : i3.S().K();
            int n9 = n4 = i5 == 0 ? itemStack2.getCount() : i3.i().K();
            int n10 = i5 == 0 ? i3.S().q() : (i5 == 1 ? i3.i().q() : 0);
            ItemStack itemStack5 = (itemStack2.isEmpty() ? itemStack : itemStack2).copyWithCount(n4);
            if (ItemStack.areEqual(slot2.getStack(), itemStack.copyWithCount(n8)) && ItemStack.areEqual(slot3.getStack(), itemStack5) && ItemStack.areEqual(screenHandler.getCursorStack(), itemStack.copyWithCount(n10))) continue;
            this.V("batch prediction diverged after click=" + i5 + "; no replay");
            this.g(minecraftClient, screenHandler, c2);
            return;
        }
        CardEventLog.debug((String)("HigherLower Batch issued clicks=" + i3.u() + " source=" + n2 + " " + mz.m(c2)));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void X(MinecraftClient minecraftClient, ScreenHandler screenHandler, int n2, int n3) {
        c c2 = this.L4;
        c2.J = -1;
        if (!li.N(screenHandler.getSlot(n2).getStack(), c2.d.get(n2)) || !li.N(screenHandler.getCursorStack(), c2.Q)) {
            this.V("pre-click local/server mismatch step=" + c2.F + " slot=" + n2 + " localSlot=" + mz.r(screenHandler.getSlot(n2).getStack()) + " serverSlot=" + mz.r(c2.d.get(n2)) + " localCursor=" + mz.r(screenHandler.getCursorStack()) + " serverCursor=" + mz.r(c2.Q));
            this.g(minecraftClient, screenHandler, c2);
            return;
        }
        ItemStack itemStack = c2.d.get(n2);
        ItemStack itemStack2 = c2.Q;
        n n4 = n.B(itemStack.getCount(), itemStack2.getCount(), n3, itemStack2.isEmpty() || mz.m(screenHandler.getSlot(n2), itemStack2, n3 == 1 ? 1 : itemStack2.getCount()), itemStack2.isEmpty() ? 0 : Math.min(screenHandler.getSlot(n2).getMaxItemCount(itemStack2), itemStack2.getMaxCount()));
        if (n4 == null) {
            this.V("transfer unavailable before click slot=" + n2);
            return;
        }
        c2.W = (itemStack.isEmpty() ? itemStack2 : itemStack).copyWithCount(n4.K());
        c2.V = (itemStack2.isEmpty() ? itemStack : itemStack2).copyWithCount(n4.q());
        c2.I = true;
        c2.l = n2;
        c2.L = n3;
        c2.m = 0;
        c2.o.S(screenHandler, n2, this.Lu);
        c2.n = "none";
        c2.M = "none";
        c2.O = "none";
        this.LK = true;
        try {
            minecraftClient.interactionManager.clickSlot(screenHandler.syncId, n2, n3, SlotActionType.PICKUP, minecraftClient.player);
        }
        finally {
            this.LK = false;
        }
        CardEventLog.debug((String)("HigherLower Click issued " + mz.m(c2)));
        if (li.N(c2.W, c2.d.get(n2)) || li.N(c2.V, c2.Q)) {
            this.V("issued pickup did not change both slot and cursor; no replay");
            this.g(minecraftClient, screenHandler, c2);
        }
    }

    @Override
    public void W(int n2, List<ItemStack> list, ItemStack itemStack) {
        long l5 = ++this.Lu;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        c c2 = this.L4;
        if (c2 != null) {
            c2.O = "full seq=" + l5 + " sync=" + n2 + " size=" + list.size();
        }
        if (c2 != null && minecraftClient.player != null && n2 == c2.z && minecraftClient.player.currentScreenHandler == c2.H && list.size() == c2.H.slots.size()) {
            c2.d.clear();
            for (ItemStack itemStack2 : list) {
                c2.d.add(itemStack2.copy());
            }
            c2.Q = itemStack.copy();
            c2.n = "full";
            c2.M = "full";
            c2.c = true;
            c2.e.e();
            if (c2.I) {
                c2.o.f(c2.H, l5, true, -1, true);
            }
        }
        this.f(minecraftClient);
        this.U0();
    }

    @Override
    public void l(int n2, int n3, ItemStack itemStack) {
        long l5 = ++this.Lu;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        c c2 = this.L4;
        if (c2 != null) {
            c2.O = "slot seq=" + l5 + " sync=" + n2 + " slot=" + n3 + " " + mz.r(itemStack);
        }
        if (c2 != null && c2.c && minecraftClient.player != null && minecraftClient.player.currentScreenHandler == c2.H) {
            if (n2 == -1 && n3 == -1) {
                c2.Q = itemStack.copy();
                c2.n = "cursor-packet";
                if (c2.I) {
                    c2.o.f(c2.H, l5, false, -1, true);
                }
            } else if (n2 == c2.z && n3 >= 0 && n3 < c2.d.size()) {
                c2.d.set(n3, itemStack.copy());
                if (n3 == c2.l) {
                    c2.M = "handler-slot";
                }
                if (c2.I) {
                    c2.o.f(c2.H, l5, false, n3, false);
                }
            } else if (n2 == 0 && n3 >= 0 && n3 < minecraftClient.player.playerScreenHandler.slots.size()) {
                int n4;
                Slot slot2 = minecraftClient.player.playerScreenHandler.getSlot(n3);
                int n5 = n4 = slot2.inventory == minecraftClient.player.getInventory() ? mz.D(c2.H, minecraftClient, slot2.getIndex()) : -1;
                if (n4 >= 0 && n4 < c2.d.size()) {
                    c2.d.set(n4, itemStack.copy());
                    if (n4 == c2.l) {
                        c2.M = "sync0-slot";
                    }
                    if (c2.I) {
                        c2.o.f(c2.H, l5, false, n4, false);
                    }
                }
            }
        }
        this.f(MinecraftClient.getInstance());
        this.U0();
    }

    @Override
    public void i(int n2, ItemStack itemStack) {
        int n3;
        long l5 = ++this.Lu;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        c c2 = this.L4;
        if (c2 != null) {
            c2.O = "player-inventory seq=" + l5 + " index=" + n2 + " " + mz.r(itemStack);
        }
        if (c2 != null && c2.c && minecraftClient.player != null && minecraftClient.player.currentScreenHandler == c2.H && (n3 = mz.D(minecraftClient.player.currentScreenHandler, minecraftClient, n2)) >= 0 && n3 < c2.d.size()) {
            c2.d.set(n3, itemStack.copy());
            if (n3 == c2.l) {
                c2.M = "player-inventory";
            }
            if (c2.I) {
                c2.o.f(c2.H, l5, false, n3, false);
            }
        }
        this.f(minecraftClient);
        this.U0();
    }

    @Override
    public boolean hidesCursor(ScreenHandler screenHandler) {
        return this.L4 != null && screenHandler.syncId == this.L4.z && !this.L4.R.isEmpty();
    }

    @Override
    public boolean k() {
        return this.L4 != null && !this.L4.R.isEmpty();
    }

    @Override
    public int clickRevision(ScreenHandler screenHandler) {
        int n2 = screenHandler.getRevision();
        c c2 = this.L4;
        if (c2 == null || screenHandler != c2.H || !this.LK && !c2.B) {
            return n2;
        }
        int n3 = 32768;
        if (this.LK) {
            c2.v = n2;
            c2.p = n3;
        }
        return n3;
    }

    @Override
    public boolean T() {
        c c2 = this.L4;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (c2 == null || minecraftClient.player == null) {
            return false;
        }
        if (c2.B) {
            return false;
        }
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        return screenHandler.syncId == c2.z && (c2.I || !c2.c || !screenHandler.getCursorStack().isEmpty() || !c2.Q.isEmpty());
    }

    @Override
    public boolean h(BlockPos blockPos) {
        return this.L4 != null && this.L4.z < 0 && this.L4.w.equals(blockPos);
    }

    public boolean u(BlockPos blockPos) {
        return this.L4 == null || this.L4.z < 0 && this.L4.w.equals(blockPos);
    }

    private void f(MinecraftClient minecraftClient, ScreenHandler screenHandler, c c2) {
        int n2;
        if (c2.B) {
            return;
        }
        ItemStack itemStack = screenHandler.getCursorStack();
        if (itemStack.isEmpty() && c2.Q.isEmpty()) {
            ItemStack itemStack2;
            if (!(c2.f.isEmpty() || ((itemStack2 = screenHandler.getSlot(c2.C).getStack()).isEmpty() || mz.m(itemStack2, c2.f)) && c2.f.getCount() - itemStack2.getCount() <= 1)) {
                this.g(minecraftClient, screenHandler, c2);
                return;
            }
            for (int i2 = 0; i2 < c2.U.length; ++i2) {
                ItemStack itemStack3 = c2.U[i2];
                ItemStack itemStack4 = minecraftClient.player.getInventory().getStack(i2);
                if (itemStack3.isEmpty() || mz.m(itemStack3, itemStack4) && itemStack4.getCount() >= itemStack3.getCount()) continue;
                this.g(minecraftClient, screenHandler, c2);
                return;
            }
            this.w(minecraftClient, false);
            return;
        }
        if (!li.N(itemStack, c2.Q)) {
            return;
        }
        int n3 = n2 = this.O(itemStack) == c2.D ? c2.C : mz.D(screenHandler, minecraftClient, c2.x);
        if (n2 >= 0 && mz.m(screenHandler.getSlot(n2), itemStack, itemStack.getCount())) {
            this.X(minecraftClient, screenHandler, n2, 0);
            return;
        }
        for (Slot slot2 : screenHandler.slots) {
            if (!mz.m(slot2, itemStack, itemStack.getCount())) continue;
            this.X(minecraftClient, screenHandler, slot2.id, 0);
            return;
        }
        this.g(minecraftClient, screenHandler, c2);
    }

    private void g(MinecraftClient minecraftClient, ScreenHandler screenHandler, c c2) {
        HandledScreen handledScreen;
        Screen screen;
        c2.R.clear();
        c2.I = false;
        this.L0 = -1;
        if (!c2.B) {
            c2.B = true;
            CardEventLog.game((String)"HigherLower", (String)"Manual recovery required: clear cursor, restore baseline slots and return any source surplus");
        }
        if (screenHandler instanceof Generic3x3ContainerScreenHandler && (minecraftClient.currentScreen == null || (screen = minecraftClient.currentScreen) instanceof HandledScreen && (handledScreen = (HandledScreen)screen).getScreenHandler() != screenHandler)) {
            minecraftClient.setScreen(new Generic3x3ContainerScreen((Generic3x3ContainerScreenHandler)screenHandler, minecraftClient.player.getInventory(), (Text)Text.literal("HigherLower recovery: " + c2.Z)));
        }
    }

    private void V(String string) {
        if (this.L4 == null || this.L4.Y) {
            return;
        }
        this.L4.Y = true;
        this.L4.Z = string;
        CardEventLog.game((String)"HigherLower", (String)("Exchange failed: " + string + "; parking cursor without replay"));
    }

    @Override
    public void O() {
        this.V("cancelled");
    }

    private void w(MinecraftClient minecraftClient, boolean bl) {
        c c2 = this.L4;
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        if (!screenHandler.getCursorStack().isEmpty()) {
            return;
        }
        if (screenHandler == c2.H) {
            minecraftClient.player.closeHandledScreen();
        }
        if (bl) {
            CardEventLog.record((String)"HigherLower", (int)c2.K, (int)c2.D, (int)this.w(c2.D));
            this.g(c2.D, c2.A);
            this.L2 = true;
            HeldItemRenderer heldItemRenderer = minecraftClient.gameRenderer.firstPersonRenderer;
            if (heldItemRenderer instanceof HeldMapRendererAccess) {
                HeldMapRendererAccess heldMapRendererAccess = (HeldMapRendererAccess)heldItemRenderer;
                m_.F(heldMapRendererAccess, this, minecraftClient.player.getMainHandStack());
            }
        } else {
            this.Lr = -1;
            this.Lo = -1;
            this.Lb = ItemStack.EMPTY;
            this.Lt = null;
            this.L0 = -1;
            this.LH = -1;
        }
        this.L4 = null;
        this.LJ.clear();
        CardEventLog.game((String)"HigherLower", (String)(bl ? "One-card exchange confirmed (open=" + (c2.E - c2.s) / 1000000L + "ms, transfer=" + (System.nanoTime() - c2.E) / 1000000L + "ms)" : "Exchange stopped: " + c2.Z));
    }

    private void N(MinecraftClient minecraftClient, c c2) {
        if (minecraftClient.interactionManager == null || minecraftClient.getNetworkHandler() == null || minecraftClient.player.isSneaking() || minecraftClient.options.useKey.isPressed()) {
            return;
        }
        BlockHitResult blockHitResult = mz.E(minecraftClient, c2.w);
        if (blockHitResult == null) {
            return;
        }
        c2.P = true;
        this.c(minecraftClient, blockHitResult, n2 -> c2.e.T(n2, c2.h));
    }

    @Override
    public void n(int n2) {
        c c2 = this.L4;
        if (c2 == null || !c2.e.u()) {
            return;
        }
        boolean bl = c2.e.S();
        c2.e.m(n2);
        if (!bl && c2.e.S()) {
            CardEventLog.debug((String)("HigherLower Dispenser interaction processed sync=" + c2.z + " " + c2.e.t()));
        }
        this.U0();
    }

    private void U0() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.Ld || this.LK || this.L4 == null || minecraftClient.player == null || minecraftClient.world == null) {
            return;
        }
        this.Ld = true;
        try {
            this.o(minecraftClient);
        }
        finally {
            this.Ld = false;
        }
    }

    @Override
    public boolean e() {
        return this.L4 != null;
    }

    @Override
    public boolean v() {
        return this.L4 != null;
    }

    @Override
    public boolean E() {
        return this.L4 != null && this.L4.P;
    }

    @Override
    public boolean I(ScreenHandlerType<?> screenHandlerType) {
        return screenHandlerType == ScreenHandlerType.GENERIC_3X3 && this.E();
    }

    @Override
    public void V(ScreenHandlerType<?> screenHandlerType, int n2) {
        c c2 = this.L4;
        if (c2 == null || screenHandlerType != ScreenHandlerType.GENERIC_3X3) {
            return;
        }
        boolean bl = !c2.e.u() || c2.I || c2.F > 0;
        CardEventLog.debug((String)("HigherLower Dispenser opened sync=" + n2 + " " + c2.e.t()));
        if (bl) {
            this.V("unsolicited or mid-transfer container replacement");
            c2.I = false;
        }
        c2.z = n2;
        c2.E = System.nanoTime();
        c2.c = false;
        c2.H = MinecraftClient.getInstance().player.currentScreenHandler;
        c2.o.S(c2.H, -1, this.Lu);
        c2.m = 0;
        c2.d.clear();
        c2.Q = ItemStack.EMPTY;
        if (bl) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            this.g(minecraftClient, minecraftClient.player.currentScreenHandler, c2);
        }
    }

    @Override
    public int Z() {
        return this.L4 == null ? -1 : this.L4.z;
    }

    @Override
    public int u() {
        return this.L4 == null ? this.Lo : this.L4.D;
    }

    @Override
    public int b() {
        return this.L4 == null ? -1 : mz.A(this.L4.t);
    }

    @Override
    public boolean K() {
        return this.L4 != null;
    }

    @Override
    public boolean l() {
        return this.L4 != null;
    }

    @Override
    public boolean R() {
        return false;
    }

    @Override
    public boolean j(ItemStack itemStack) {
        return this.L4 == null;
    }

    @Override
    public boolean Z(ItemStack itemStack) {
        return this.L4 == null;
    }

    @Override
    public ItemStack M(ItemStack itemStack) {
        return null;
    }

    @Override
    public ItemStack b(int n2) {
        ItemStack itemStack = mk.U(n2);
        if (itemStack != null) {
            return itemStack;
        }
        return this.L4 == null ? null : this.L4.R.get(n2);
    }

    @Override
    public ItemStack h(int n2, ItemStack itemStack) {
        ItemStack itemStack2 = this.b(n2);
        return itemStack2 == null ? itemStack : itemStack2;
    }

    private void e(MinecraftClient minecraftClient) {
        int n2 = minecraftClient.player.getInventory().getSelectedSlot();
        if (n2 != this.L0) {
            ++this.L1;
        }
        this.L0 = n2;
        this.L2 = false;
        this.L7 = this.h(n2, minecraftClient.player.getMainHandStack()).copy();
    }

    @Override
    public boolean H() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.player.getInventory().getSelectedSlot() != this.L0 || this.L2 && !mz.m(minecraftClient.player.getMainHandStack(), this.L7)) {
            this.L0 = -1;
        }
        return this.L0 >= 0;
    }

    @Override
    public ItemStack B(ItemStack itemStack) {
        if (!this.H()) {
            return itemStack;
        }
        return this.L2 ? itemStack : this.h(this.L0, itemStack);
    }

    @Override
    public long I() {
        return this.L1;
    }

    @Override
    public boolean B() {
        return this.L2;
    }

    @Override
    public void S(ItemFrameEntity itemFrameEntity) {
        this.L0 = -1;
        HeldItemRenderer heldItemRenderer = MinecraftClient.getInstance().gameRenderer.firstPersonRenderer;
        if (heldItemRenderer instanceof HeldMapRendererAccess) {
            HeldMapRendererAccess heldMapRendererAccess = (HeldMapRendererAccess)heldItemRenderer;
            m_.F(heldMapRendererAccess, this, MinecraftClient.getInstance().player.getMainHandStack());
        }
    }

    private int UD() {
        if (this.Lo < 1 || this.Lx == d.r) {
            return -1;
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int i2 = 1; i2 <= 9; ++i2) {
            boolean bl;
            bl = this.Lx == d.t ? i2 > this.Lo : i2 < this.Lo;
            if (!bl || this.d(i2) == null || this.K(i2) < 0) continue;
            arrayList.add(i2);
        }
        if (!arrayList.isEmpty()) {
            return (Integer)arrayList.get(ThreadLocalRandom.current().nextInt(arrayList.size()));
        }
        return (this.Lx == d.y && this.Lo == 1 || this.Lx == d.t && this.Lo == 9) && this.K(this.Lo) >= 0 ? this.Lo : -1;
    }

    private int O(ItemStack itemStack) {
        int n2 = mz.A(itemStack);
        if (n2 < 0) {
            return -1;
        }
        for (int i2 = 1; i2 <= 9; ++i2) {
            if (this.w(i2) != n2) continue;
            return i2;
        }
        return -1;
    }

    private static int A(ItemStack itemStack) {
        MapIdComponent mapIdComponent = itemStack.isOf(Items.FILLED_MAP) ? itemStack.get(DataComponentTypes.MAP_ID) : null;
        return mapIdComponent == null ? -1 : mapIdComponent.id();
    }

    private static boolean m(ItemStack itemStack, ItemStack itemStack2) {
        return li.X(itemStack, itemStack2);
    }

    private static boolean Y(ItemStack itemStack, ItemStack itemStack2) {
        return !itemStack.isOf(Items.FILLED_MAP) && !itemStack2.isOf(Items.FILLED_MAP) || li.N(itemStack, itemStack2);
    }

    private static String r(ItemStack itemStack) {
        return "map=" + mz.A(itemStack) + "/count=" + itemStack.getCount() + "/filled=" + itemStack.isOf(Items.FILLED_MAP);
    }

    private static String m(c c2) {
        return "step=" + c2.F + " slot=" + c2.l + " button=" + c2.L + " sync=" + c2.z + " revision=" + c2.v + " probe=" + c2.p + " ack[" + c2.o.z() + "] slotSource=" + c2.M + " cursorSource=" + c2.n + " lastPacket=[" + c2.O + "] expectedSlot=" + mz.r(c2.W) + " receivedSlot=" + mz.r(c2.d.get(c2.l)) + " expectedCursor=" + mz.r(c2.V) + " receivedCursor=" + mz.r(c2.Q) + (String)(c2.J < 0 ? "" : " batchSource=" + c2.J + " expectedSource=" + mz.r(c2.G) + " receivedSource=" + mz.r(c2.d.get(c2.J))) + " slotIdentity=" + li.N(c2.d.get(c2.l), c2.W) + " cursorIdentity=" + li.N(c2.Q, c2.V) + " slotComponentsExact=" + ItemStack.areItemsAndComponentsEqual(c2.d.get(c2.l), c2.W) + " cursorComponentsExact=" + ItemStack.areItemsAndComponentsEqual(c2.Q, c2.V);
    }

    private static ItemStack[] Z(MinecraftClient minecraftClient) {
        ItemStack[] ItemStackArray = new ItemStack[36];
        for (int i2 = 0; i2 < ItemStackArray.length; ++i2) {
            ItemStackArray[i2] = minecraftClient.player.getInventory().getStack(i2).copy();
        }
        return ItemStackArray;
    }

    private static Map<Integer, Integer> y(ItemStack[] ItemStackArray) {
        HashMap<Integer, Integer> hashMap = new HashMap<Integer, Integer>();
        for (ItemStack itemStack : ItemStackArray) {
            if (mz.A(itemStack) < 0) continue;
            hashMap.merge(mz.A(itemStack), itemStack.getCount(), Integer::sum);
        }
        return hashMap;
    }

    private static Map<Integer, Integer> U(MinecraftClient minecraftClient) {
        Map<Integer, Integer> map = mz.y(mz.Z(minecraftClient));
        ItemStack itemStack = minecraftClient.player.currentScreenHandler.getCursorStack();
        if (mz.A(itemStack) >= 0) {
            map.merge(mz.A(itemStack), itemStack.getCount(), Integer::sum);
        }
        if (minecraftClient.world != null) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                ItemFrameEntity itemFrameEntity;
                ItemStack itemStack2;
                if (!(entity instanceof ItemFrameEntity) || mz.A(itemStack2 = (itemFrameEntity = (ItemFrameEntity)entity).getHeldItemStack()) < 0) continue;
                map.merge(mz.A(itemStack2), itemStack2.getCount(), Integer::sum);
            }
        }
        return map;
    }

    private static int D(ScreenHandler screenHandler, MinecraftClient minecraftClient, int n2) {
        for (Slot slot2 : screenHandler.slots) {
            if (slot2.inventory != minecraftClient.player.getInventory() || slot2.getIndex() != n2) continue;
            return slot2.id;
        }
        return -1;
    }

    private static boolean m(Slot slot2, ItemStack itemStack, int n2) {
        ItemStack itemStack2 = slot2.getStack();
        return !itemStack.isEmpty() && slot2.canInsert(itemStack) && (itemStack2.isEmpty() || mz.m(itemStack2, itemStack)) && itemStack2.getCount() + n2 <= Math.min(slot2.getMaxItemCount(itemStack), itemStack.getMaxCount());
    }

    public static enum d {

        r("off"),
        t("higher"),
        y("lower");
        private final String p;

        private d(String string2) {
            this.p = string2;
        }

        public String k() {
            return this.p;
        }

    }

    private static final class c {
        final long s = System.nanoTime();
        long E;
        final String a;
        final BlockPos w;
        final d j;
        final int q;
        final int D;
        final int K;
        final int x;
        final int A;
        final ItemStack[] U;
        final ItemStack t;
        final Map<Integer, Integer> y;
        final Map<Integer, ItemStack> R = new HashMap<Integer, ItemStack>();
        int z = -1;
        int C = -1;
        int S = -1;
        int F;
        int h;
        int m;
        int l = -1;
        final com.blacklist.loader.features.donut.g e = new com.blacklist.loader.features.donut.g();
        boolean P;
        boolean c;
        boolean I;
        boolean Y;
        boolean B;
        String Z;
        List<ItemStack> d = new ArrayList<ItemStack>();
        ItemStack Q = ItemStack.EMPTY;
        ItemStack W = ItemStack.EMPTY;
        ItemStack V = ItemStack.EMPTY;
        int J = -1;
        ItemStack G = ItemStack.EMPTY;
        ItemStack f = ItemStack.EMPTY;
        ItemStack i = ItemStack.EMPTY;
        final mx o = new mx();
        ScreenHandler H;
        int L;
        int v;
        int p;
        String O = "none";
        String M = "none";
        String n = "none";

        c(String string, BlockPos blockPos, d d2, int n2, int n3, int n4, int n5, int n6, ItemStack[] ItemStackArray, ItemStack itemStack, Map<Integer, Integer> map) {
            this.a = string;
            this.w = blockPos;
            this.j = d2;
            this.q = n2;
            this.D = n3;
            this.K = n4;
            this.x = n5;
            this.A = n6;
            this.U = ItemStackArray;
            this.t = itemStack.copyWithCount(1);
            this.y = new HashMap<Integer, Integer>(map);
        }
    }
}


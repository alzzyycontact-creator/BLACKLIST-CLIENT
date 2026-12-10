/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.rig.RigMode
 *  com.blacklist.rig.RigTable
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.c;
import com.blacklist.loader.features.donut.d;
import com.blacklist.loader.features.donut.lh;
import com.blacklist.loader.features.donut.lm;
import com.blacklist.loader.features.donut.lo;
import com.blacklist.loader.features.donut.lw;
import com.blacklist.loader.features.donut.ly;
import com.blacklist.loader.features.donut.m2;
import com.blacklist.loader.features.donut.m3;
import com.blacklist.loader.features.donut.m8;
import com.blacklist.loader.features.donut.mb;
import com.blacklist.loader.features.donut.md;
import com.blacklist.loader.features.donut.me;
import com.blacklist.loader.features.donut.mh;
import com.blacklist.loader.features.donut.mj;
import com.blacklist.loader.features.donut.mk;
import com.blacklist.loader.features.donut.ml;
import com.blacklist.loader.features.donut.mn;
import com.blacklist.loader.features.donut.mp;
import com.blacklist.loader.features.donut.ms;
import com.blacklist.loader.features.donut.mt;
import com.blacklist.loader.features.donut.mz;
import com.blacklist.loader.features.donut.s;
import com.blacklist.loader.features.donut.t;
import com.blacklist.render.BlacklistLog;
import com.blacklist.rig.RigMode;
import com.blacklist.rig.RigTable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;

@Environment(value=EnvType.CLIENT)
public final class m7 {
    private static final m7 o = new m7();
    private final List<Consumer<RigMode>> y = new ArrayList<Consumer<RigMode>>();
    private RigMode Z = RigMode.OFF;
    private boolean v;
    private boolean f;
    private long u = Long.MIN_VALUE;
    private int[] Y = ms.Q();
    private boolean l;
    private boolean k;
    private boolean O;

    private m7() {
    }

    public static m7 t() {
        return o;
    }

    public void addListener(Consumer<RigMode> consumer) {
        if (!this.y.contains(consumer)) {
            this.y.add(consumer);
        }
    }

    public synchronized void init() {
        if (this.f) {
            return;
        }
        this.f = true;
        ms.x(this);
        BlacklistLog.info((String)"Rig", (String)"Casino game support ready", (Object[])new Object[0]);
    }

    public void endTick(MinecraftClient minecraftClient) {
        if (minecraftClient.world == null) {
            return;
        }
        m8.X().tick(minecraftClient);
        mk.tick(minecraftClient);
        mk.H(minecraftClient);
    }

    public boolean N() {
        return this.f;
    }

    public RigMode active() {
        return this.v ? this.Z : RigMode.OFF;
    }

    public boolean i() {
        return this.v && !mp.c().x();
    }

    public int[] T() {
        return (int[])this.Y.clone();
    }

    public void I(int[] nArray) {
        this.Y = ms.Q(nArray);
    }

    public void select(RigMode rigMode) {
        if (rigMode == null || rigMode == RigMode.OFF) {
            this.release();
            return;
        }
        if (this.Z == rigMode && this.v) {
            return;
        }
        RigMode rigMode2 = this.active();
        this.Z = rigMode;
        this.v = true;
        this.o();
        BlacklistLog.info((String)"Rig", (String)"Active game: {} (was {})", (Object[])new Object[]{rigMode.label, rigMode2.label});
        this.H();
    }

    public void release() {
        boolean bl = this.v;
        this.v = false;
        this.o();
        this.G();
        if (bl) {
            BlacklistLog.info((String)"Rig", (String)"Active game released: {}", (Object[])new Object[]{this.Z.label});
        }
        this.Z = RigMode.OFF;
    }

    public void panic() {
        mk.s();
        this.release();
        mt.z().U();
        mz.Us().U();
        me.z().setRigOn(false);
        BlacklistLog.info((String)"Rig", (String)"All games stopped", (Object[])new Object[0]);
        this.H();
    }

    private void H() {
        for (Consumer<RigMode> consumer : List.copyOf(this.y)) {
            consumer.accept(this.active());
        }
    }

    private void G() {
        this.k = false;
        this.O = false;
        mk.s();
        mt.z().U();
        mz.Us().U();
        md.XL().U();
        mn.g().U();
        m3.c().U();
        lw.n().S = false;
    }

    private void g(RigMode rigMode) {
        m2.S().f(rigMode == RigMode.FIFTY_FIFTY);
        mj.z().j(rigMode == RigMode.BLACKJACK_FO);
        mb.R.i(rigMode == RigMode.HORSE_RACING);
        mb.e.i(rigMode == RigMode.ARMOR_GAME);
        s.R().s = rigMode == RigMode.PAPER;
        c.q().k = rigMode == RigMode.FORTY_FIVE_TEN;
        mh.Y().k = rigMode == RigMode.BLACKJACK;
        d.K().V = rigMode == RigMode.ODD_EVEN;
        lm.o().G = rigMode == RigMode.HIGHER_LOWER;
        lo.F().q = rigMode == RigMode.BACCARAT;
        t.e().X = rigMode == RigMode.MEXICAN_JACK;
        m8.X().W = rigMode == RigMode.ARROW;
        lw lw2 = lw.n();
        boolean bl = lw2.a = rigMode == RigMode.RUSSIAN;
        if (!lw2.a) {
            lw2.S = false;
        }
    }

    private void o() {
        this.g(this.v && !this.k ? this.Z : RigMode.OFF);
    }

    public static boolean inventoryOwned() {
        m7 m72 = o;
        if (!m72.f) {
            return false;
        }
        return mt.j().v() || m2.S().U() || mj.z().G() || me.z().v();
    }

    public static void drain() {
        m7 m72 = o;
        if (!m72.f || !m7.inventoryOwned()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && minecraftClient.player != null && minecraftClient.world != null) {
            m72.tick(minecraftClient);
        }
    }

    public boolean R() {
        return this.k;
    }

    public void tick(MinecraftClient minecraftClient) {
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null) {
            this.v();
            return;
        }
        long l5 = minecraftClient.world.getTime() * 31L + (long)System.identityHashCode(minecraftClient.world);
        if (l5 == this.u) {
            return;
        }
        this.u = l5;
        this.l = true;
        mp.c().tick(minecraftClient);
        this.V();
        me.z().tick(minecraftClient);
        this.J(minecraftClient);
    }

    public void v() {
        if (!this.l) {
            return;
        }
        this.l = false;
        this.u = Long.MIN_VALUE;
        this.G();
        mk.s();
        mt.z().U();
        s.R().tick(null);
        BlacklistLog.info((String)"Rig", (String)"Game context lost; pending actions cleared", (Object[])new Object[0]);
    }

    private void V() {
        boolean bl = mp.c().x();
        if (bl && this.v && !this.k) {
            this.k = true;
            this.O = me.z().a;
            me.z().setRigOn(false);
            mk.s();
            mt.z().U();
            mz.Us().U();
            this.o();
            BlacklistLog.info((String)"Rig", (String)"Looking at an unassigned dispenser; games paused", (Object[])new Object[0]);
        } else if (!bl && this.k) {
            this.k = false;
            this.o();
            if (this.O) {
                me.z().setRigOn(true);
            }
            this.O = false;
            BlacklistLog.info((String)"Rig", (String)"Games resumed", (Object[])new Object[0]);
        }
    }

    private void J(MinecraftClient minecraftClient) {
        mb.R.tick(minecraftClient);
        mb.e.tick(minecraftClient);
        s.R().tick(minecraftClient);
        c.q().tick(minecraftClient);
        lw.n().tick(minecraftClient);
        mp mp2 = mp.c();
        boolean bl = this.i() && mh.Y().k;
        boolean bl2 = this.i() && mj.z().r();
        mt mt2 = mt.z();
        ly.P().K(bl);
        if (bl) {
            mt2.tick(minecraftClient);
        } else if (mt2.e()) {
            mt2.U();
            mt2.tick(minecraftClient);
        } else {
            mt2.U();
        }
        ly.P().f(minecraftClient, mt2, bl || mp2.p(RigTable.BLACKJACK) || bl2 && mp2.p(RigTable.BLACKJACK_FO));
        d.K().tick(minecraftClient);
        lm.o().tick(minecraftClient);
        m2.S().tick(minecraftClient);
        mj.z().tick(minecraftClient);
        lo.F().tick(minecraftClient);
        ml.W().t(minecraftClient, mn.g(), lo.F().q || mp2.p(RigTable.BACCARAT_PLAYER) || mp2.p(RigTable.BACCARAT_BANKER));
        t.e().tick(minecraftClient);
        lh.S().j(minecraftClient, m3.c(), t.e().X || mp2.p(RigTable.MEXICAN_JACK));
    }

    public String l(RigMode rigMode) {
        switch (rigMode) {
            case FIFTY_FIFTY: {
                m2 m22 = m2.S();
                if (!m22.l()) {
                    m22.choose(1);
                    this.select(RigMode.FIFTY_FIFTY);
                    break;
                }
                if (m22.F() == 1) {
                    m22.choose(2);
                    break;
                }
                this.release();
                break;
            }
            case HORSE_RACING: 
            case ARMOR_GAME: {
                boolean bl = rigMode == RigMode.HORSE_RACING;
                this.h(bl, (bl ? mb.R : mb.e).a());
                break;
            }
            case PAPER: {
                s s10 = s.R();
                this.select(RigMode.PAPER);
                s10.B();
                break;
            }
            case FORTY_FIVE_TEN: {
                c c2 = c.q();
                if (!c2.k) {
                    c2.Q = c.e.q;
                    this.select(RigMode.FORTY_FIVE_TEN);
                    break;
                }
                if (c2.Q == c.e.q) {
                    c2.Q = c.e.A;
                    break;
                }
                if (c2.Q == c.e.A) {
                    c2.Q = c.e.t;
                    break;
                }
                c2.Q = c.e.q;
                break;
            }
            case BLACKJACK: {
                this.select(RigMode.BLACKJACK);
                ly.P().b();
                break;
            }
            case BLACKJACK_FO: {
                this.select(RigMode.BLACKJACK_FO);
                break;
            }
            case ODD_EVEN: {
                md md2 = md.XL();
                if (!d.K().V) {
                    md2.X(0);
                    this.select(RigMode.ODD_EVEN);
                    break;
                }
                md2.Xg();
                md2.U();
                break;
            }
            case HIGHER_LOWER: {
                mz mz2 = mz.Us();
                if (!lm.o().G || mz2.c() == mz.d.r) {
                    mz2.setTarget("higher");
                    this.select(RigMode.HIGHER_LOWER);
                    break;
                }
                mz2.setTarget(mz2.c() == mz.d.t ? "lower" : "higher");
                break;
            }
            case BACCARAT: {
                this.select(RigMode.BACCARAT);
                ml ml2 = ml.W();
                ml2.j("player".equals(ml2.c()) ? "banker" : "player", mn.g());
                break;
            }
            case MEXICAN_JACK: {
                this.select(RigMode.MEXICAN_JACK);
                lh.S().e(m3.c());
                break;
            }
            case RUSSIAN: {
                lw lw2 = lw.n();
                this.select(RigMode.RUSSIAN);
                if (lw2.S) {
                    lw2.S = false;
                    break;
                }
                lw2.h();
                break;
            }
            case ARROW: {
                m8 m82 = m8.X();
                if (!m82.W || "off".equals(m82.M())) {
                    m82.setTarget("win");
                    this.select(RigMode.ARROW);
                    break;
                }
                m82.setTarget("win".equals(m82.M()) ? "lose" : "win");
                break;
            }
        }
        return this.targetLabel(rigMode);
    }

    public void h(boolean bl, String string) {
        mb mb2;
        mb mb3 = mb2 = bl ? mb.R : mb.e;
        if ("off".equalsIgnoreCase(string)) {
            this.release();
            return;
        }
        try {
            int n2 = Integer.parseInt(string);
            if (n2 < 1 || n2 > mb2.k()) {
                return;
            }
            this.select(bl ? RigMode.HORSE_RACING : RigMode.ARMOR_GAME);
            mb2.choose(n2);
            mb2.i(true);
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
    }

    public String targetLabel(RigMode rigMode) {
        return switch (rigMode) {
            case PAPER -> s.R().F();
            case FORTY_FIVE_TEN -> c.q().Q.M;
            case FIFTY_FIFTY -> {
                if (m2.S().F() == 1) {
                    yield "First";
                }
                yield "Second";
            }
            case BLACKJACK -> ly.P().U();
            case BLACKJACK_FO -> (ly.P().p() ? "Auto: " : "") + ly.P().U();
            case ODD_EVEN -> md.XL().D();
            case HIGHER_LOWER -> m7.A(mz.Us().g());
            case BACCARAT -> m7.A(ml.W().c());
            case MEXICAN_JACK -> m7.A(lh.S().X()) + " draws";
            case RUSSIAN -> {
                if (lw.n().S) {
                    yield "Armed";
                }
                yield "Normal";
            }
            case ARROW -> m8.X().Y();
            case HORSE_RACING -> mb.R.choiceName(mb.R.Z());
            case ARMOR_GAME -> mb.e.U(mb.e.Z());
            default -> "";
        };
    }

    private static String A(String string) {
        if (string == null || string.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(string.charAt(0)) + string.substring(1);
    }

    public boolean z() {
        return mh.Y().k || d.K().V || lm.o().G || lo.F().q || t.e().X;
    }

    public mt y() {
        if (lm.o().G) {
            return mz.Us();
        }
        if (d.K().V) {
            return md.XL();
        }
        if (lo.F().q) {
            return mn.g();
        }
        if (t.e().X) {
            return m3.c();
        }
        return mt.z();
    }

    public boolean u(int n2, int[] nArray) {
        if (!lo.F().q || nArray == null || nArray.length == 0) {
            return false;
        }
        return ml.W().c(mn.g(), nArray);
    }

    public ItemStack H(ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty()) {
            return itemStack;
        }
        itemStack = mb.active().P(itemStack);
        ItemStack itemStack2 = mt.j().M(itemStack);
        if (itemStack2 != null) {
            itemStack = itemStack2;
        }
        itemStack = c.q().X(itemStack);
        itemStack = lw.n().c(itemStack);
        return itemStack;
    }

    public m w(RigMode rigMode) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.player == null) {
            return new m(false, "From Hand failed: no player");
        }
        ItemStack itemStack = minecraftClient.player.getMainHandStack();
        if (itemStack == null || itemStack.isEmpty()) {
            return new m(false, "From Hand failed: main hand is empty");
        }
        Item item2 = itemStack.getItem();
        switch (rigMode) {
            case FORTY_FIVE_TEN: {
                c c2 = c.q();
                switch (c2.Q) {
                    case q: {
                        c2.B = item2;
                        break;
                    }
                    case A: {
                        c2.v = item2;
                        break;
                    }
                    case t: {
                        c2.J = item2;
                    }
                }
                this.save();
                return new m(true, "45/45/10: " + c2.Q.M + " item set to " + itemStack.getName().getString());
            }
            case RUSSIAN: {
                lw lw2 = lw.n();
                if (lw2.S) {
                    lw2.k = item2;
                    this.save();
                    return new m(true, "Russian Roulette: trigger item set to " + itemStack.getName().getString());
                }
                lw2.N = item2;
                this.save();
                return new m(true, "Russian Roulette: normal item set to " + itemStack.getName().getString() + " (arm first to set the trigger item)");
            }
            case PAPER: {
                return new m(false, "Paper learns items from its assigned dispensers");
            }
            case BLACKJACK: 
            case BLACKJACK_FO: {
                return new m(false, "Blackjack imports from its dispenser or hotbar maps");
            }
            case ODD_EVEN: 
            case BACCARAT: {
                return new m(false, rigMode.label + " imports from its dispenser maps");
            }
            case HIGHER_LOWER: 
            case MEXICAN_JACK: {
                return new m(false, rigMode.label + " imports from its assigned dispenser");
            }
            case ARROW: {
                return new m(false, "Arrow Game uses detected item frames and a held map");
            }
        }
        return new m(false, "From Hand is unavailable for " + rigMode.label);
    }

    public void save() {
        ms.I(this);
    }

    public static final class m {
        public final boolean w;
        public final String d;

        public m(boolean bl, String string) {
            this.w = bl;
            this.d = string;
        }
    }
}


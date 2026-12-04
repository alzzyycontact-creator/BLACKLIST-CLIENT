/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CombatPortSupport
 *  com.blacklist.gui.ClientInterfaceScreen
 *  com.blacklist.loader.TotemGuard
 *  com.blacklist.loader.TotemGuard$Host
 *  com.blacklist.mixin.CombatKeyAccessor
 *  com.blacklist.mixin.CombatLocalPlayerAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.module.setting.BooleanSetting
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.gui.ClientInterfaceScreen;
import com.blacklist.loader.TotemGuard;
import com.blacklist.loader.features.combat.sf;
import com.blacklist.mixin.CombatKeyAccessor;
import com.blacklist.mixin.CombatLocalPlayerAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.Entity;
import net.minecraft.util.Util;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ClientPlayerEntity;

public final class sd
implements TotemGuard {
    private TotemGuard.Host m;
    private Module h;
    private MinecraftClient C;
    private ModeSetting S;
    private ModeSetting X;
    private ModeSetting J;
    private NumberSetting p;
    private NumberSetting o;
    private NumberSetting l;
    private NumberSetting g;
    private NumberSetting c;
    private NumberSetting t;
    private BooleanSetting V;
    private BooleanSetting d;
    private BooleanSetting r;
    private BooleanSetting f;
    private BooleanSetting E;
    private Object A;
    private Object v;
    private long M = Long.MIN_VALUE;
    private final sf.t Z = new sf.t();
    private final sf.k w = new sf.k();
    private final sf.z q = new sf.z();
    private final sf.h R = new sf.h();
    private final sf.h.g K = new sf.h.g(){

        @Override
        public boolean g() {
            return sd.this.C.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
        }

        @Override
        public boolean S(int n2) {
            return sd.this.C.player.getInventory().getStack(n2).isOf(Items.TOTEM_OF_UNDYING);
        }
    };
    private Object j;
    private Object y;
    private long N = -1L;
    private boolean Q;
    private ClientPlayerEntity U;
    private Object e;
    private Screen T;

    public void attach(TotemGuard.Host host) {
        if (this.m != null) {
            return;
        }
        this.m = host;
        this.h = host.module();
        this.C = MinecraftClient.getInstance();
        this.S = host.mode();
        this.p = host.healthThreshold();
        this.V = host.absorption();
        this.X = host.swapMode();
        this.J = host.style();
        this.o = host.clickDelay();
        this.l = host.clickDelayMax();
        this.d = host.offhandKey();
        this.r = host.openInventory();
        this.g = host.delay();
        this.c = host.randomDelay();
        this.f = host.refill();
        this.t = host.reserves();
        this.E = host.inventoryScreen();
    }

    private boolean p() {
        return this.C != null && this.C.player != null && this.C.world != null;
    }

    public void enable() {
        if (this.m == null) {
            return;
        }
        this.Z.reset();
        this.v = null;
        this.A = null;
        this.q();
        this.G("module enabled");
    }

    public void disable() {
        if (this.m == null) {
            return;
        }
        this.U("module disabled", true);
        this.G("module disabled");
        this.Z.reset();
        this.v = null;
        this.A = null;
    }

    public boolean holdsInput(ClientPlayerEntity clientPlayerEntity) {
        return this.m != null && clientPlayerEntity != null && this.w.active() && this.U == clientPlayerEntity && this.h.isRuntimeActive();
    }

    public boolean busy(boolean bl) {
        if (this.m == null || !this.h.isRuntimeActive()) {
            return false;
        }
        ClientPlayerEntity clientPlayerEntity = this.C.player;
        if (clientPlayerEntity != null && this.U == clientPlayerEntity && (this.q.active() || this.w.active() && !bl)) {
            return true;
        }
        if (clientPlayerEntity != null && this.j == clientPlayerEntity && (bl ? this.R.q() : this.R.active())) {
            return true;
        }
        if (clientPlayerEntity == null || this.C.world == null || !clientPlayerEntity.isAlive() || clientPlayerEntity.isSpectator() || CameraState.free() || clientPlayerEntity.currentScreenHandler != clientPlayerEntity.playerScreenHandler || !clientPlayerEntity.playerScreenHandler.getCursorStack().isEmpty() || !this.Q(this.C.currentScreen)) {
            return false;
        }
        if (bl && !this.X.is("Hotbar")) {
            return false;
        }
        if (this.A == clientPlayerEntity && this.v == this.C.world && Util.getMeasuringTimeMs() - this.M < 100L) {
            return true;
        }
        return this.U(this.F()) != null;
    }

    public void serverSlot(int n2, int n3, int n4) {
        if (!this.H() || n2 != 0) {
            return;
        }
        int n5 = sf.K(n3);
        if (n5 >= 0) {
            this.Y(n5, "slot update", n4);
        }
    }

    public void serverInventory(int n2) {
        if (this.H() && (n2 >= 0 && n2 < 36 || n2 == 40)) {
            this.Y(n2, "inventory update", -1);
        }
    }

    public void serverResync(int n2, int n3) {
        if (!this.H() || n2 != 0 || !this.R.active()) {
            return;
        }
        this.R.Q();
        BlacklistLog.debug((String)"AutoTotem", (String)"Server resent the whole inventory (state {}); {} unanswered moves replan from it", (Object[])new Object[]{n3, this.R.k()});
    }

    public void entityEvent(Entity entity, byte by) {
        if (!this.H() || by != 35 || entity != this.C.player) {
            return;
        }
        this.R.B();
        BlacklistLog.debug((String)"AutoTotem", (String)"Totem popped; offhand empty on the server, {} unanswered moves settle now", (Object[])new Object[]{this.R.k()});
    }

    public void timeSync() {
        if (this.H()) {
            this.R.timeSync();
        }
    }

    public void swapSent() {
        int n2;
        if (!this.H()) {
            return;
        }
        long l5 = Util.getMeasuringTimeMs();
        if (this.R.K(l5, n2 = this.C.player.getInventory().getSelectedSlot())) {
            BlacklistLog.debug((String)"AutoTotem", (String)"Swap hands sent for hotbar {}; waiting for the server's slot update", (Object[])new Object[]{n2 + 1});
        } else {
            BlacklistLog.debug((String)"AutoTotem", (String)"Swap hands sent by the player with hotbar {} held; that slot waits for the server", (Object[])new Object[]{n2 + 1});
        }
    }

    private boolean H() {
        if (this.m == null || !this.h.isRuntimeActive() || this.C == null || this.C.player == null || !this.C.isOnThread()) {
            return false;
        }
        return this.j == this.C.player && this.y == this.C.world;
    }

    private void Y(int n2, String string, int n3) {
        if (!this.R.r(Util.getMeasuringTimeMs(), n2)) {
            return;
        }
        ItemStack itemStack = n2 == 40 ? this.C.player.getOffHandStack() : this.C.player.getInventory().getStack(n2);
        BlacklistLog.debug((String)"AutoTotem", (String)"Server {} for {} (state {}): now {}", (Object[])new Object[]{string, sd.c(n2), n3, itemStack.isEmpty() ? "empty" : itemStack.getItem().toString()});
    }

    public void tick() {
        if (this.m == null) {
            return;
        }
        if (this.U != null && (this.U != this.C.player || this.e != this.C.world)) {
            BlacklistLog.debug((String)"AutoTotem", (String)"Player or world changed during a swap; state dropped without packets", (Object[])new Object[0]);
            this.q();
        }
        long l5 = Util.getMeasuringTimeMs();
        if (this.C.player != null) {
            this.s(l5);
        }
        if (!this.p() || this.C.interactionManager == null || !this.C.player.isAlive() || this.C.player.isSpectator() || CameraState.free() || this.C.player.currentScreenHandler != this.C.player.playerScreenHandler || !this.C.player.playerScreenHandler.getCursorStack().isEmpty() || !this.Q(this.C.currentScreen)) {
            this.U("context changed", true);
            this.Z.t();
            this.N = -1L;
            return;
        }
        if (this.q.active()) {
            this.v(l5);
            return;
        }
        if (this.w.active()) {
            this.x(l5);
            return;
        }
        boolean bl = this.F();
        if (!bl) {
            this.Z.t();
            this.N = -1L;
            this.Q = false;
        } else if (this.N < 0L) {
            this.N = l5;
        }
        if (bl && this.R.V(l5)) {
            if (!this.Q) {
                BlacklistLog.debug((String)"AutoTotem", (String)"Equip waits up to {} ms for the server's answer to swap hands", (Object[])new Object[]{this.R.K()});
            }
            this.Q = true;
            return;
        }
        this.Q = false;
        sf.w w10 = this.U(bl);
        if (w10 == null) {
            this.Z.t();
            return;
        }
        if (bl && this.J.is("Legit") && ((Boolean)this.d.getValue()).booleanValue() && this.o()) {
            w10 = sf.Z(w10, this.N(), !this.Y(), this.C.player.isUsingItem());
        }
        if (bl) {
            int n2;
            int n3 = n2 = !this.Z.Z() && (Double)this.c.getValue() > 0.0 ? ThreadLocalRandom.current().nextInt(((Double)this.c.getValue()).intValue() + 1) : 0;
            if (!this.Z.z(l5, ((Double)this.g.getValue()).intValue() + n2)) {
                return;
            }
        } else if (!this.Z.T(l5)) {
            return;
        }
        if (!this.b(w10)) {
            this.Z.t();
            return;
        }
        if (this.J.is("Legit")) {
            this.p(l5, w10, bl);
            return;
        }
        this.a(l5, w10, "Instant click");
    }

    private void a(long l5, sf.w w10, String string) {
        PlayerScreenHandler playerScreenHandler = this.C.player.playerScreenHandler;
        int n2 = playerScreenHandler.getRevision();
        this.C.interactionManager.clickSlot(playerScreenHandler.syncId, w10.y(), w10.T(), SlotActionType.SWAP, this.C.player);
        this.R.g(l5, w10.B(), w10.T());
        this.A = this.C.player;
        this.v = this.C.world;
        this.M = l5;
        this.Z.J(l5, w10.j());
        BlacklistLog.debug((String)"AutoTotem", (String)"{} {} to {} (state {}), {} ms after the offhand needed a totem; predicted, not yet confirmed", (Object[])new Object[]{string, sd.c(w10.B()), w10.T() == 40 ? "offhand" : sd.c(w10.T()), n2, this.N < 0L ? -1L : l5 - this.N});
    }

    private void s(long l5) {
        if (this.R.active() && (this.j != this.C.player || this.y != this.C.world)) {
            this.G("player or world changed");
        }
        this.j = this.C.player;
        this.y = this.C.world;
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.C.getNetworkHandler();
        PlayerListEntry playerListEntry = clientPlayNetworkHandler == null ? null : clientPlayNetworkHandler.getPlayerListEntry(this.C.player.getUuid());
        this.R.T(playerListEntry == null ? 0 : playerListEntry.getLatency());
        if (this.R.z() && !CombatPortSupport.clicks((KeyBinding)this.C.options.swapHandsKey)) {
            this.K(this.R.e(l5));
        }
        for (sf.h.f f2 : this.R.y(l5, this.K)) {
            this.K(f2);
        }
    }

    private void K(sf.h.f f2) {
        if (f2 == null) {
            return;
        }
        String string = f2.j() == sf.h.n.L ? (f2.v() ? "Swap hands press" : "Player's swap hands press") + " from " + sd.c(f2.U()) : "Click " + sd.c(f2.U()) + " to " + sd.c(f2.target());
        long l5 = f2.M();
        switch (f2.Q()) {
            case e: {
                BlacklistLog.debug((String)"AutoTotem", (String)"{}: server answer seen after {} ms", (Object[])new Object[]{string, l5});
                break;
            }
            case D: {
                BlacklistLog.debug((String)"AutoTotem", (String)"{}: server corrected the prediction and sent no full inventory within {} ms; replanning from the current inventory", (Object[])new Object[]{string, l5});
                break;
            }
            case B: {
                BlacklistLog.debug((String)"AutoTotem", (String)"{}: settled by the full inventory after {} ms; replanning", (Object[])new Object[]{string, l5});
                break;
            }
            case f: {
                BlacklistLog.debug((String)"AutoTotem", (String)"{}: a totem popped {} ms after it was sent; replanning", (Object[])new Object[]{string, l5});
                break;
            }
            case A: {
                BlacklistLog.debug((String)"AutoTotem", (String)"{}: no server answer after {} ms; vanilla sends none when the server agrees, so the prediction stands", (Object[])new Object[]{string, l5});
                break;
            }
            case w: {
                BlacklistLog.debug((String)"AutoTotem", (String)"{}: released after {} ms without being sent; nothing to undo", (Object[])new Object[]{string, l5});
                break;
            }
            case y: {
                BlacklistLog.warn((String)"AutoTotem", (String)"{}: no answer after {} ms and {} server time syncs; the server ignored it, the slot may be pressed again", (Object[])new Object[]{string, l5, 3});
                break;
            }
            case G: {
                BlacklistLog.warn((String)"AutoTotem", (String)"{}: still unanswered after {} ms; releasing its slots", (Object[])new Object[]{string, l5});
            }
        }
    }

    private void G(String string) {
        this.g();
        if (this.R.active()) {
            BlacklistLog.debug((String)"AutoTotem", (String)"Dropped {} unanswered moves ({})", (Object[])new Object[]{this.R.k(), string});
        }
        this.R.clear();
        this.N = -1L;
        this.Q = false;
    }

    private void g() {
        sf.h.f f2;
        if (!this.R.z() || this.C == null) {
            return;
        }
        CombatKeyAccessor combatKeyAccessor = (CombatKeyAccessor)this.C.options.swapHandsKey;
        if (combatKeyAccessor.blacklistClickCount() > 0) {
            combatKeyAccessor.blacklistSetClickCount(combatKeyAccessor.blacklistClickCount() - 1);
        }
        if ((f2 = this.R.e(Util.getMeasuringTimeMs())) != null) {
            BlacklistLog.debug((String)"AutoTotem", (String)"Withdrew the queued swap hands press after {} ms; nothing was sent", (Object[])new Object[]{f2.M()});
        }
    }

    private void p(long l5, sf.w w10, boolean bl) {
        boolean bl2;
        Screen screen = this.C.currentScreen;
        if (w10.j() && w10.B() < 9 && ((Boolean)this.d.getValue()).booleanValue() && screen == null) {
            this.U = this.C.player;
            this.e = this.C.world;
            int n2 = this.C.player.getInventory().getSelectedSlot();
            this.q.a(l5, n2, w10.B(), this.V());
            BlacklistLog.debug((String)"AutoTotem", (String)"Swap hands route: hotbar {} to offhand, selected slot {}, {} ms after the need, {} unanswered", (Object[])new Object[]{w10.B() + 1, n2 + 1, this.N < 0L ? -1L : l5 - this.N, this.R.k()});
            this.v(l5);
            return;
        }
        boolean bl3 = screen instanceof InventoryScreen;
        if (!(bl || bl3 || this.Y())) {
            return;
        }
        this.U = this.C.player;
        this.e = this.C.world;
        this.w.G(l5, !bl3);
        boolean bl4 = bl2 = screen == null && (Boolean)this.r.getValue() != false;
        if (bl2) {
            this.T = new InventoryScreen(this.C.player);
            this.C.setScreen(this.T);
        }
        BlacklistLog.debug((String)"AutoTotem", (String)"Inventory visit for {} from {}: {}, waiting for idle input and no sprint, {} unanswered", (Object[])new Object[]{bl ? "equip" : "refill", sd.c(w10.B()), bl2 ? "opened the inventory" : (bl3 ? "player inventory already open" : "silent visit"), this.R.k()});
        this.x(l5);
    }

    private void x(long l5) {
        if (this.T != null && this.C.currentScreen != this.T) {
            BlacklistLog.debug((String)"AutoTotem", (String)"Opened inventory was closed after {} clicks; visit ended", (Object[])new Object[]{this.w.u()});
            this.T = null;
            this.w.H();
            this.J();
            return;
        }
        if (this.w.S(l5)) {
            BlacklistLog.warn((String)"AutoTotem", (String)"Inventory visit timed out in stage {}; closing and releasing input", (Object[])new Object[]{this.w.Y()});
            this.U("timed out", true);
            return;
        }
        boolean bl = this.Y();
        switch (this.w.Y()) {
            case a: {
                if (!this.w.q(l5, bl, this.V())) break;
                BlacklistLog.debug((String)"AutoTotem", (String)"Server has idle input and no sprint; first click after a human pause", (Object[])new Object[0]);
                break;
            }
            case F: {
                sf.w w10;
                if (this.w.j()) {
                    this.q(l5, "click limit of 6 reached");
                    return;
                }
                if (!this.w.y(l5, bl)) {
                    return;
                }
                boolean bl2 = this.F();
                if (!bl2) {
                    this.N = -1L;
                }
                sf.w w11 = w10 = bl2 && this.R.V(l5) ? null : this.U(bl2);
                if (w10 == null || !this.b(w10)) {
                    this.q(l5, "nothing left to click");
                    return;
                }
                this.a(l5, w10, "Visit click");
                this.w.q(l5, this.V());
                break;
            }
            case b: {
                if (!this.w.O(l5, bl)) {
                    return;
                }
                this.O();
                BlacklistLog.debug((String)"AutoTotem", (String)"Closed the inventory while still; input released", (Object[])new Object[0]);
                this.z();
                break;
            }
            default: {
                this.z();
            }
        }
    }

    private void q(long l5, String string) {
        if (this.w.d(l5, this.V())) {
            BlacklistLog.debug((String)"AutoTotem", (String)"Clicks done ({}, {}); closing the inventory after a pause", (Object[])new Object[]{this.w.u(), string});
        } else {
            BlacklistLog.debug((String)"AutoTotem", (String)"Visit ended after {} clicks ({})", (Object[])new Object[]{this.w.u(), string});
            this.z();
        }
    }

    private void v(long l5) {
        ClientPlayerEntity clientPlayerEntity = this.C.player;
        PlayerInventory playerInventory = clientPlayerEntity.getInventory();
        if (this.q.D(l5)) {
            BlacklistLog.warn((String)"AutoTotem", (String)"Swap hands route timed out in stage {}", (Object[])new Object[]{this.q.p()});
            this.U("timed out", true);
            return;
        }
        if (!this.q.m(l5)) {
            return;
        }
        int n2 = this.q.S();
        switch (this.q.p()) {
            case e: {
                if (!playerInventory.getStack(n2).isOf(Items.TOTEM_OF_UNDYING) || clientPlayerEntity.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
                    BlacklistLog.debug((String)"AutoTotem", (String)"Hotbar totem moved before selection; route cancelled", (Object[])new Object[0]);
                    this.q.X();
                    this.J();
                    return;
                }
                playerInventory.setSelectedSlot(n2);
                this.q.K(l5, this.V());
                BlacklistLog.debug((String)"AutoTotem", (String)"Selected hotbar {}; swap hands follows on a later tick", (Object[])new Object[]{n2 + 1});
                break;
            }
            case M: {
                if (playerInventory.getSelectedSlot() != n2) {
                    BlacklistLog.debug((String)"AutoTotem", (String)"Player changed the selected slot; swap hands route cancelled", (Object[])new Object[0]);
                    this.q.X();
                    this.J();
                    return;
                }
                if (clientPlayerEntity.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) || !playerInventory.getStack(n2).isOf(Items.TOTEM_OF_UNDYING) || this.R.K(n2)) {
                    BlacklistLog.debug((String)"AutoTotem", (String)"Offhand or hotbar changed before swap hands; restoring the slot", (Object[])new Object[0]);
                    this.q.K(l5, this.V());
                    return;
                }
                if (!this.o() || CombatPortSupport.clicks((KeyBinding)this.C.options.swapHandsKey)) {
                    return;
                }
                ((CombatKeyAccessor)this.C.options.swapHandsKey).blacklistSetClickCount(1);
                this.R.W(l5, n2);
                this.A = clientPlayerEntity;
                this.v = this.C.world;
                this.M = l5;
                this.Z.J(l5, true);
                this.q.K(l5, this.V());
                BlacklistLog.debug((String)"AutoTotem", (String)"Queued swap hands for hotbar {}, {} ms after the need; vanilla sends it next tick", (Object[])new Object[]{n2 + 1, this.N < 0L ? -1L : l5 - this.N});
                break;
            }
            case J: {
                if (this.q.n(playerInventory.getSelectedSlot())) {
                    playerInventory.setSelectedSlot(this.q.L());
                    BlacklistLog.debug((String)"AutoTotem", (String)"Restored hotbar {}", (Object[])new Object[]{this.q.L() + 1});
                } else {
                    BlacklistLog.debug((String)"AutoTotem", (String)"Player chose another slot; restore skipped", (Object[])new Object[0]);
                }
                this.q.X();
                this.J();
                break;
            }
            default: {
                this.q.X();
                this.J();
            }
        }
    }

    private void U(String string, boolean bl) {
        boolean bl2;
        boolean bl3 = bl2 = this.U != null && this.U == this.C.player && this.e == this.C.world;
        if (this.w.active()) {
            if (bl && bl2 && this.w.b() && (this.w.u() > 0 || this.T != null)) {
                this.O();
            }
            BlacklistLog.debug((String)"AutoTotem", (String)"Inventory visit stopped ({}) after {} clicks", (Object[])new Object[]{string, this.w.u()});
        }
        if (this.q.active() && bl2 && this.q.p() != sf.z.s.e && this.q.n(this.U.getInventory().getSelectedSlot())) {
            this.U.getInventory().setSelectedSlot(this.q.L());
            BlacklistLog.debug((String)"AutoTotem", (String)"Swap hands route stopped ({}); restored hotbar {}", (Object[])new Object[]{string, this.q.L() + 1});
        }
        this.q();
    }

    private void O() {
        ClientPlayerEntity clientPlayerEntity = this.C.player;
        if (clientPlayerEntity == null || clientPlayerEntity != this.U || clientPlayerEntity.currentScreenHandler != clientPlayerEntity.playerScreenHandler) {
            return;
        }
        if (this.T != null && this.C.currentScreen == this.T) {
            clientPlayerEntity.closeHandledScreen();
        } else if (!(this.C.currentScreen instanceof InventoryScreen)) {
            clientPlayerEntity.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(clientPlayerEntity.playerScreenHandler.syncId));
        }
        this.T = null;
    }

    private void z() {
        this.w.H();
        this.J();
    }

    private void J() {
        if (!this.w.active() && !this.q.active()) {
            this.q();
        }
    }

    private void q() {
        this.g();
        this.w.H();
        this.q.X();
        this.U = null;
        this.e = null;
        this.T = null;
    }

    private boolean Q(Screen screen) {
        return screen == null || this.T != null && screen == this.T || (Boolean)this.E.getValue() != false && screen instanceof InventoryScreen || screen instanceof ChatScreen || screen instanceof GameMenuScreen || screen instanceof ClientInterfaceScreen;
    }

    private boolean o() {
        return this.C.currentScreen == null;
    }

    private int N() {
        int n2 = 0;
        for (int i2 = 0; i2 < 9; ++i2) {
            if (!this.C.player.getInventory().getStack(i2).isOf(Items.TOTEM_OF_UNDYING) || this.R.K(i2)) continue;
            n2 |= 1 << i2;
        }
        return n2;
    }

    private boolean Y() {
        CombatLocalPlayerAccessor combatLocalPlayerAccessor = (CombatLocalPlayerAccessor)this.C.player;
        PlayerInput playerInput = combatLocalPlayerAccessor.blacklistLastSentInput();
        return playerInput != null && sf.f(combatLocalPlayerAccessor.blacklistWasSprinting(), playerInput.forward(), playerInput.backward(), playerInput.left(), playerInput.right(), playerInput.jump(), playerInput.sneak());
    }

    private int V() {
        return sf.k(((Double)this.o.getValue()).intValue(), ((Double)this.l.getValue()).intValue(), ThreadLocalRandom.current().nextDouble());
    }

    private boolean F() {
        ItemStack itemStack = this.C.player.getOffHandStack();
        return sf.Y(itemStack.isOf(Items.TOTEM_OF_UNDYING), itemStack.isEmpty(), this.S.is("Always"), this.C.player.getHealth(), this.C.player.getAbsorptionAmount(), (Boolean)this.V.getValue(), (Double)this.p.getValue());
    }

    private sf.w U(boolean bl) {
        long l5 = 0L;
        int n2 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            if (this.R.K(i2)) continue;
            ItemStack itemStack = this.C.player.getInventory().getStack(i2);
            if (itemStack.isOf(Items.TOTEM_OF_UNDYING)) {
                l5 |= 1L << i2;
                continue;
            }
            if (i2 >= 9 || !itemStack.isEmpty()) continue;
            n2 |= 1 << i2;
        }
        return sf.g(l5, n2, bl, this.X.is("Hotbar"), (Boolean)this.f.getValue(), ((Double)this.t.getValue()).intValue());
    }

    private boolean b(sf.w w10) {
        Slot slot2 = this.C.player.playerScreenHandler.getSlot(w10.y());
        return !(!slot2.getStack().isOf(Items.TOTEM_OF_UNDYING) || !slot2.canTakeItems(this.C.player) || !slot2.canInsert(w10.j() ? this.C.player.getOffHandStack() : ItemStack.EMPTY) || this.R.K(w10.B()) || !w10.j() && this.R.K(w10.T()) || !w10.j() && !this.C.player.getInventory().getStack(w10.T()).isEmpty());
    }

    private static String c(int n2) {
        return n2 == 40 ? "offhand" : (n2 < 9 ? "hotbar " + (n2 + 1) : "storage slot " + n2);
    }
}


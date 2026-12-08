/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.AutoTotemFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat;

import com.blacklist.loader.TotemGuard;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class AutoTotem
extends Module {
    private static AutoTotem U;
    private final ModeSetting h = this.addSetting(new ModeSetting("Mode", "When to protect your offhand", "Health", "Health", "Always"));
    private final NumberSetting B = this.addSetting(new NumberSetting("Health", "Equip at or below this health; an empty offhand is always protected", 10.0, 1.0, 20.0, 0.5));
    private final BooleanSetting g = this.addSetting(new BooleanSetting("Include Absorption", "Count absorption hearts when comparing health", false));
    private final ModeSetting l = this.addSetting(new ModeSetting("Swap Mode", "Route from inventory to offhand", "Direct", "Direct", "Hotbar"));
    private final ModeSetting n = this.addSetting(new ModeSetting("Swap Style", "Legit stops and clicks like a player in the inventory; Instant clicks at once and gets flagged", "Instant", "Legit", "Instant"));
    private final NumberSetting D = this.addSetting(new NumberSetting("Click Delay", "Shortest pause in milliseconds before each legit inventory step", 100.0, 0.0, 1000.0, 10.0));
    private final NumberSetting G = this.addSetting(new NumberSetting("Click Delay Max", "Longest pause in milliseconds before each legit inventory step", 200.0, 0.0, 1000.0, 10.0));
    private final BooleanSetting t = this.addSetting(new BooleanSetting("Offhand Key", "Equip hotbar totems with the swap hands key, which works while moving", true));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Open Inventory", "Show the inventory during legit clicks, which also stops camera turns", false));
    private final NumberSetting W = this.addSetting(new NumberSetting("Delay", "Milliseconds before equipping", 0.0, 0.0, 1000.0, 10.0));
    private final NumberSetting s = this.addSetting(new NumberSetting("Random Delay", "Maximum additional milliseconds, sampled once per equip", 0.0, 0.0, 1000.0, 10.0));
    private final BooleanSetting Q = this.addSetting(new BooleanSetting("Hotbar Refill", "Keep spare totems in empty hotbar slots without replacing items", false));
    private final NumberSetting L = this.addSetting(new NumberSetting("Hotbar Reserves", "Desired number of hotbar slots holding spare totems", 1.0, 1.0, 9.0, 1.0));
    private final BooleanSetting f = this.addSetting(new BooleanSetting("In Inventory", "Allow swaps in the survival inventory when the cursor is empty", true));
    private final TotemGuard.Host K = new TotemGuard.Host(){

        @Override
        public Module module() {
            return AutoTotem.this;
        }

        @Override
        public ModeSetting mode() {
            return AutoTotem.this.h;
        }

        @Override
        public NumberSetting healthThreshold() {
            return AutoTotem.this.B;
        }

        @Override
        public BooleanSetting absorption() {
            return AutoTotem.this.g;
        }

        @Override
        public ModeSetting swapMode() {
            return AutoTotem.this.l;
        }

        @Override
        public ModeSetting style() {
            return AutoTotem.this.n;
        }

        @Override
        public NumberSetting clickDelay() {
            return AutoTotem.this.D;
        }

        @Override
        public NumberSetting clickDelayMax() {
            return AutoTotem.this.G;
        }

        @Override
        public BooleanSetting offhandKey() {
            return AutoTotem.this.t;
        }

        @Override
        public BooleanSetting openInventory() {
            return AutoTotem.this.Y;
        }

        @Override
        public NumberSetting delay() {
            return AutoTotem.this.W;
        }

        @Override
        public NumberSetting randomDelay() {
            return AutoTotem.this.s;
        }

        @Override
        public BooleanSetting refill() {
            return AutoTotem.this.Q;
        }

        @Override
        public NumberSetting reserves() {
            return AutoTotem.this.L;
        }

        @Override
        public BooleanSetting inventoryScreen() {
            return AutoTotem.this.f;
        }
    };
    private static final boolean i;
    private static Supplier<TotemGuard> z;
    private static Supplier<TotemGuard> b;
    private TotemGuard O;
    private TotemGuard c;
    private boolean A;

    public AutoTotem() {
        super("AutoTotem", "Puts a totem in your offhand automatically", Category.COMBAT, -1);
        U = this;
        this.B.visibleWhen(() -> this.h.is("Health"));
        this.g.visibleWhen(() -> this.h.is("Health"));
        this.L.visibleWhen(this.Q::getValue);
        this.D.rangeWith(this.G).label("Click Delay");
        this.D.visibleWhen(() -> this.n.is("Legit"));
        this.G.visibleWhen(() -> this.n.is("Legit"));
        this.t.visibleWhen(() -> this.n.is("Legit"));
        this.Y.visibleWhen(() -> this.n.is("Legit"));
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public void onEnable() {
        this.A = false;
        this.P();
    }

    @Override
    public void onDisable() {
        TotemGuard totemGuard = this.l();
        if (totemGuard != null) {
            totemGuard.disable();
        }
        this.A = false;
    }

    public static boolean holdsInput(ClientPlayerEntity clientPlayerEntity) {
        AutoTotem autoTotem = U;
        if (autoTotem == null || clientPlayerEntity == null) {
            return false;
        }
        TotemGuard totemGuard = autoTotem.P();
        return totemGuard != null && totemGuard.holdsInput(clientPlayerEntity) && autoTotem.isRuntimeActive();
    }

    public static boolean busy() {
        return AutoTotem.v(false);
    }

    public static boolean wantsHotbar() {
        return AutoTotem.v(true);
    }

    private static boolean v(boolean bl) {
        AutoTotem autoTotem = U;
        if (autoTotem == null || !autoTotem.isRuntimeActive()) {
            return false;
        }
        TotemGuard totemGuard = autoTotem.P();
        return totemGuard != null && totemGuard.busy(bl);
    }

    public static void onServerSlot(int n, int n2, int n3) {
        TotemGuard totemGuard = AutoTotem.w();
        if (totemGuard != null) {
            totemGuard.serverSlot(n, n2, n3);
        }
    }

    public static void onServerInventory(int n) {
        TotemGuard totemGuard = AutoTotem.w();
        if (totemGuard != null) {
            totemGuard.serverInventory(n);
        }
    }

    public static void onServerResync(int n, int n2) {
        TotemGuard totemGuard = AutoTotem.w();
        if (totemGuard != null) {
            totemGuard.serverResync(n, n2);
        }
    }

    public static void onEntityEvent(Entity entity, byte by) {
        TotemGuard totemGuard = AutoTotem.w();
        if (totemGuard != null) {
            totemGuard.entityEvent(entity, by);
        }
    }

    public static void onTimeSync() {
        TotemGuard totemGuard = AutoTotem.w();
        if (totemGuard != null) {
            totemGuard.timeSync();
        }
    }

    public static void onSwapSent() {
        TotemGuard totemGuard = AutoTotem.w();
        if (totemGuard != null) {
            totemGuard.swapSent();
        }
    }

    private static TotemGuard w() {
        AutoTotem autoTotem = U;
        MinecraftClient minecraftClient = AutoTotem.getMc();
        if (autoTotem == null || !autoTotem.isRuntimeActive() || minecraftClient == null || minecraftClient.player == null || !minecraftClient.isOnThread()) {
            return null;
        }
        return autoTotem.P();
    }

    @Override
    public void onTick() {
        TotemGuard totemGuard = this.P();
        if (totemGuard != null) {
            totemGuard.tick();
        }
    }

    private TotemGuard P() {
        TotemGuard totemGuard;
        if (i) {
            totemGuard = z == null ? null : z.get();
        } else {
            if (this.O == null) {
                this.O = null;
            }
            totemGuard = this.O;
        }
        if (totemGuard != this.c) {
            this.c = totemGuard;
            this.A = false;
            if (totemGuard != null) {
                totemGuard.attach(this.K);
            }
        }
        if (totemGuard != null && !this.A && this.isRuntimeActive()) {
            this.A = true;
            totemGuard.enable();
        }
        return totemGuard;
    }

    private TotemGuard l() {
        TotemGuard totemGuard = i ? (b == null ? null : b.get()) : this.O;
        return totemGuard != null && totemGuard == this.c ? totemGuard : null;
    }

    public static void useStreamedGuard(Supplier<TotemGuard> supplier, Supplier<TotemGuard> supplier2) {
        if (!i) {
            throw new IllegalStateException("The streamed AutoTotem host requires its bootstrap marker");
        }
        z = Objects.requireNonNull(supplier);
        b = Objects.requireNonNull(supplier2);
    }

    static {
        i = AutoTotem.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}


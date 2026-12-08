/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.RodSwapFactory
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.module.modules.combat;

import com.blacklist.loader.RodThrow;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public final class RodSwap
extends Module {
    private static RodSwap H;
    private final ModeSetting j = this.addSetting(new ModeSetting("Mode", "Cast Only returns once the bobber hits or misses; Hook and Reel pulls a hooked player once", "Cast Only", "Cast Only", "Hook and Reel"));
    private final NumberSetting k = this.addSetting(new NumberSetting("Range", "Farthest player distance for a throw; Kill Aura tracks players this far while a rod is ready", 6.0, 3.0, 8.0, 0.25));
    private final NumberSetting s = this.addSetting(new NumberSetting("Delay", "Milliseconds with your weapon back in hand before the next throw", 1000.0, 250.0, 5000.0, 50.0));
    private final NumberSetting L = this.addSetting(new NumberSetting("Timeout", "Longest a throw keeps the rod out before returning to your weapon", 1000.0, 250.0, 2000.0, 50.0));
    private final RodThrow.Host T = new RodThrow.Host(){

        @Override
        public Module module() {
            return RodSwap.this;
        }

        @Override
        public ModeSetting mode() {
            return RodSwap.this.j;
        }

        @Override
        public NumberSetting range() {
            return RodSwap.this.k;
        }

        @Override
        public NumberSetting delay() {
            return RodSwap.this.s;
        }

        @Override
        public NumberSetting timeout() {
            return RodSwap.this.L;
        }
    };
    private static final boolean N;
    private static Supplier<RodThrow> x;
    private static Supplier<RodThrow> z;
    private RodThrow p;
    private RodThrow b;
    private boolean t;

    public RodSwap() {
        super("Rod Swap", "Kill Aura throws a rod from your hotbar at its target after a delay, then switches back to the weapon", Category.COMBAT, -1);
        H = this;
        this.j.onChange(string -> {
            RodThrow rodThrow = this.b();
            if (rodThrow != null) {
                rodThrow.modeChanged();
            }
        });
    }

    @Override
    public String getDisplayName() {
        return "Auto Rod";
    }

    public List<Setting<?>> actionSettings() {
        return List.of(this.j);
    }

    public List<Setting<?>> timingSettings() {
        return List.of(this.k, this.s, this.L);
    }

    public static void manualSelection() {
        RodThrow rodThrow;
        if (H != null && H.isRuntimeActive() && (rodThrow = H.S()) != null) {
            rodThrow.manualSelection();
        }
    }

    public static boolean holdingRod() {
        if (H == null || !H.isRuntimeActive()) {
            return false;
        }
        RodThrow rodThrow = H.S();
        return rodThrow != null && rodThrow.holdingRod();
    }

    public static void yieldForAttack() {
        if (RodSwap.holdingRod()) {
            H.S().yieldForAttack();
        }
    }

    public static double trackingRange() {
        RodSwap rodSwap = H;
        if (rodSwap == null || !rodSwap.isRuntimeActive()) {
            return 0.0;
        }
        RodThrow rodThrow = rodSwap.S();
        return rodThrow == null ? 0.0 : rodThrow.trackingRange();
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public String getStatus() {
        if (!this.isEnabled()) {
            return "";
        }
        RodThrow rodThrow = this.b();
        if (rodThrow == null) {
            return N ? "Waiting for the feature to load" : "Enable Kill Aura";
        }
        return rodThrow.status();
    }

    @Override
    public void onEnable() {
        this.t = false;
        this.S();
    }

    @Override
    public void onDisable() {
        RodThrow rodThrow = this.b();
        if (rodThrow != null) {
            rodThrow.disable();
        }
        this.t = false;
    }

    public static Vec3d auraAim(LivingEntity livingEntity) {
        RodSwap rodSwap = H;
        if (rodSwap == null) {
            return null;
        }
        RodThrow rodThrow = rodSwap.S();
        return rodThrow == null ? null : rodThrow.auraAim(livingEntity);
    }

    public void beforeInputTick() {
        if (!this.isRuntimeActive()) {
            return;
        }
        RodThrow rodThrow = this.S();
        if (rodThrow != null) {
            rodThrow.beforeInput();
        }
    }

    @Override
    public void onTick() {
        RodThrow rodThrow = this.S();
        if (rodThrow != null) {
            rodThrow.tick();
        }
    }

    private RodThrow S() {
        RodThrow rodThrow;
        if (N) {
            rodThrow = x == null ? null : x.get();
        } else {
            if (this.p == null) {
                this.p = null;
            }
            rodThrow = this.p;
        }
        if (rodThrow != this.b) {
            this.b = rodThrow;
            this.t = false;
            if (rodThrow != null) {
                rodThrow.attach(this.T);
            }
        }
        if (rodThrow != null && !this.t && this.isRuntimeActive()) {
            this.t = true;
            rodThrow.enable();
        }
        return rodThrow;
    }

    private RodThrow b() {
        RodThrow rodThrow = N ? (z == null ? null : z.get()) : this.p;
        return rodThrow != null && rodThrow == this.b ? rodThrow : null;
    }

    public static void useStreamedThrow(Supplier<RodThrow> supplier, Supplier<RodThrow> supplier2) {
        if (!N) {
            throw new IllegalStateException("The streamed Rod Swap host requires its bootstrap marker");
        }
        x = Objects.requireNonNull(supplier);
        z = Objects.requireNonNull(supplier2);
    }

    static {
        N = RodSwap.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.blacklist.loader.features.combat.ClickerFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.component.DataComponentTypes
 */
package com.blacklist.module.modules.combat;

import com.google.gson.JsonObject;
import com.blacklist.control.CameraState;
import com.blacklist.control.InteractionController;
import com.blacklist.control.MovementControl;
import com.blacklist.loader.ClickCadence;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.combat.Reach;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.component.DataComponentTypes;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class AutoClicker
extends Module {
    private static AutoClicker J;
    private final ModeSetting z = this.addSetting(new ModeSetting("Activation", "Hold each attack/use bind, or click while the module is enabled", "Hold", "Hold", "Automatic"));
    private final BooleanSetting U = this.addSetting(new BooleanSetting("Left Click", "Repeat attacks", true));
    private final BooleanSetting L = this.addSetting(new BooleanSetting("Right Click", "Repeat item use and placement", false));
    private final NumberSetting t = this.addSetting(new NumberSetting("CPS", "Maximum left clicks per second", 10.0, 1.0, 20.0, 1.0));
    private final NumberSetting N = this.addSetting(new NumberSetting("Right CPS", "Maximum right clicks per second", 10.0, 1.0, 20.0, 1.0));
    private final BooleanSetting k = this.addSetting(new BooleanSetting("Randomize CPS", "Choose a rate within each button's range after a click", false));
    private final NumberSetting H = this.addSetting(new NumberSetting("Min CPS", "Minimum left rate, capped by CPS", 8.0, 1.0, 20.0, 1.0));
    private final NumberSetting h = this.addSetting(new NumberSetting("Min Right CPS", "Minimum right rate, capped by Right CPS", 8.0, 1.0, 20.0, 1.0));
    private final BooleanSetting x = this.addSetting(new BooleanSetting("Only Weapon", "Only click while holding a weapon", false));
    private final BooleanSetting v = this.addSetting(new BooleanSetting("Wait Cooldown", "Wait for a fully charged attack", false));
    private final BooleanSetting G = this.addSetting(new BooleanSetting("Only Entities", "Left clicks require an entity under your actual aim", false));
    private final BooleanSetting B = this.addSetting(new BooleanSetting("Break Blocks", "Keep native continuous mining while aiming at blocks", true));
    private static final boolean O;
    private static Supplier<ClickCadence> n;
    private static Supplier<ClickCadence> D;
    private ClickCadence W;
    private boolean Q;
    private String s = "Waiting for input";
    private long u;
    private int j;
    private int K;

    public AutoClicker() {
        super("AutoClicker", "Clicks attack and use for you at the speed you set", Category.COMBAT, -1);
        J = this;
        this.t.visibleWhen(this.U::getValue);
        this.N.visibleWhen(this.L::getValue);
        this.H.visibleWhen(() -> (Boolean)this.U.getValue() != false && (Boolean)this.k.getValue() != false);
        this.h.visibleWhen(() -> (Boolean)this.L.getValue() != false && (Boolean)this.k.getValue() != false);
        this.v.visibleWhen(this.U::getValue);
        this.G.visibleWhen(this.U::getValue);
        this.B.visibleWhen(() -> (Boolean)this.U.getValue() != false && (Boolean)this.G.getValue() == false);
        for (Setting<?> setting : this.getSettings()) {
            setting.onChange(object -> this.C());
        }
    }

    public static AutoClicker getInstance() {
        return J;
    }

    public static void migrate(JsonObject jsonObject) {
        if (!jsonObject.has("Right CPS") && jsonObject.has("CPS")) {
            jsonObject.add("Right CPS", jsonObject.get("CPS").deepCopy());
        }
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }

    public List<Setting<?>> inputSettings() {
        return List.of(this.z, this.U, this.L, this.x);
    }

    public List<Setting<?>> timingSettings() {
        return List.of(this.t, this.N, this.k, this.H, this.h, this.v);
    }

    public List<Setting<?>> targetSettings() {
        return List.of(this.G, this.B);
    }

    private boolean k() {
        return this.isRuntimeActive() && this.CPlan() != null && this.isInGame() && AutoClicker.mc.interactionManager != null && AutoClicker.mc.player.isAlive() && !AutoClicker.mc.player.isSpectator() && mc.isWindowFocused() && AutoClicker.mc.currentScreen == null && mc.getOverlay() == null && ((Boolean)this.x.getValue() == false || Reach.holdingWeapon());
    }

    public boolean controlsLeft() {
        return this.k() && (Boolean)this.U.getValue() != false && !AutoClicker.mc.player.getMainHandStack().contains(DataComponentTypes.PIERCING_WEAPON);
    }

    public boolean controlsRight() {
        return this.k() && (Boolean)this.L.getValue() != false;
    }

    public boolean nativeClick() {
        return this.Q;
    }

    private boolean k(boolean bl) {
        return this.z.is("Automatic") || (bl ? AutoClicker.mc.options.useKey : AutoClicker.mc.options.attackKey).isPressed();
    }

    private boolean L() {
        return MovementControl.enabled("Aura") || CameraState.owner() != CameraState.Owner.NONE;
    }

    private boolean A(boolean bl) {
        return (bl ? this.controlsRight() : this.controlsLeft()) && this.k(bl) && InteractionController.allowed() && !this.L() && !AutoClicker.mc.player.isUsingItem() && !AutoClicker.mc.player.isRiding() && (bl || !AutoClicker.mc.options.useKey.isPressed());
    }

    public boolean keepUsing() {
        return this.controlsRight() && this.z.is("Automatic") && !this.L() && InteractionController.allowed() && AutoClicker.mc.player.isUsingItem();
    }

    @Override
    public void onTick() {
        boolean bl;
        ClickCadence clickCadence = this.f();
        if (clickCadence == null) {
            this.C();
            this.s = "Waiting for the feature to load";
            return;
        }
        if (!this.k() || !InteractionController.allowed() || this.L()) {
            this.C();
            this.s = "Paused: camera or input unavailable";
            return;
        }
        long l = System.nanoTime();
        String string2 = this.s = AutoClicker.mc.player.isUsingItem() ? "Using held item" : "Waiting for input";
        if (!this.A(false)) {
            clickCadence.clear(false);
        }
        if (!this.A(true)) {
            clickCadence.clear(true);
        }
        boolean bl2 = bl = this.A(true) && clickCadence.ready(true, l);
        if (bl && clickCadence.preferRight()) {
            this.h();
            return;
        }
        boolean bl3 = false;
        if (this.A(false) && clickCadence.ready(false, l)) {
            HitResult hitResult = this.T();
            if (hitResult instanceof EntityHitResult) {
                EntityHitResult entityHitResult = (EntityHitResult)hitResult;
                if (!((Boolean)this.v.getValue()).booleanValue() || InteractionController.cooldownReady()) {
                    Entity entity2 = entityHitResult.getEntity();
                    InteractionController.requestTracked(this, entity2, AutoClicker.mc.player.getEntityInteractionRange(), (Boolean)this.v.getValue(), () -> {
                        EntityHitResult entityHitResult2d;
                        HitResult hitResult2d;
                        return this.A(false) && (hitResult2d = this.T()) instanceof EntityHitResult && (entityHitResult2d = (EntityHitResult)hitResult2d).getEntity() == entity2;
                    }, 1, () -> this.E(false), string -> {
                        this.s = "Waiting: " + string;
                    });
                    bl3 = true;
                } else {
                    this.s = "Waiting for attack cooldown";
                }
            } else if (hitResult2d.getType() == HitResult.Type.MISS && !((Boolean)this.G.getValue()).booleanValue()) {
                InteractionController.requestUse(this, () -> this.U(() -> {
                    mc.doAttack();
                    this.E(false);
                }), () -> this.A(false) && (Boolean)this.G.getValue() == false && this.T().getType() == HitResult.Type.MISS && ((Boolean)this.v.getValue() == false || InteractionController.cooldownReady()));
                bl3 = true;
            }
        }
        if (bl && !bl3) {
            this.h();
        }
    }

    private void h() {
        InteractionController.requestUse(this, () -> this.U(() -> {
            mc.doItemUse();
            this.E(true);
        }), () -> this.A(true));
    }

    public void continueMining(Consumer<Boolean> consumer, boolean bl) {
        if (!this.controlsLeft()) {
            consumer.accept(bl);
            return;
        }
        this.U(() -> {
            boolean bl2d = this.A(false) && (Boolean)this.B.getValue() != false && (Boolean)this.G.getValue() == false && AutoClicker.mc.crosshairTarget.getType() == HitResult.Type.BLOCK;
            consumer.accept(bl2d);
            if (bl2d) {
                this.s = "Mining";
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void U(Runnable runnable) {
        HitResult hitResult = AutoClicker.mc.crosshairTarget;
        boolean bl = this.Q;
        AutoClicker.mc.crosshairTarget = this.T();
        this.Q = true;
        try {
            runnable.run();
        }
        finally {
            AutoClicker.mc.crosshairTarget = hitResult;
            this.Q = bl;
        }
    }

    private HitResult T() {
        return AutoClicker.mc.player.getCrosshairTarget(1.0f, (Entity)AutoClicker.mc.player);
    }

    private void E(boolean bl) {
        long l = System.nanoTime();
        double d = (Double)(bl ? this.N : this.t).getValue();
        double d2 = (Boolean)this.k.getValue() != false ? (Double)(bl ? this.h : this.H).getValue() : d;
        ClickCadence clickCadence = this.CPlan();
        if (clickCadence != null) {
            clickCadence.completed(bl, l, d2, d);
        }
        if (bl) {
            ++this.K;
        } else {
            ++this.j;
        }
        String string = this.s = bl ? "Using" : "Clicking";
        if (l - this.u >= 1000000000L) {
            this.u = l;
            BlacklistLog.debug("AutoClicker", "Native clicks: left={}, right={}; activation={}", this.j, this.K, this.z.getValue());
        }
    }

    private void C() {
        ClickCadence clickCadence = this.CPlan();
        if (clickCadence != null) {
            clickCadence.clear();
        }
        InteractionController.cancel(this);
    }

    private ClickCadence f() {
        return O ? (n == null ? null : n.get()) : this.o();
    }

    private ClickCadence CPlan() {
        return O ? (D == null ? null : D.get()) : this.o();
    }

    private ClickCadence o() {
        if (this.W == null) {
            this.W = null;
        }
        return this.W;
    }

    public static void useStreamedCadence(Supplier<ClickCadence> supplier, Supplier<ClickCadence> supplier2) {
        if (!O) {
            throw new IllegalStateException("The streamed AutoClicker host requires its bootstrap marker");
        }
        n = Objects.requireNonNull(supplier);
        D = Objects.requireNonNull(supplier2);
    }

    @Override
    public void onEnable() {
        this.C();
        ClickCadence clickCadence = this.CPlan();
        if (clickCadence != null) {
            clickCadence.reset();
        }
        this.K = 0;
        this.j = 0;
        this.u = 0L;
        this.s = "Waiting for input";
        BlacklistLog.debug("AutoClicker", "Enabled: activation={}, left={} CPS, right={} CPS, cooldown={}", this.z.getValue(), this.t.getValue(), this.N.getValue(), this.v.getValue());
    }

    @Override
    public void onDisable() {
        this.C();
        this.s = "Waiting for input";
        BlacklistLog.debug("AutoClicker", "Released pending clicks and button timers", new Object[0]);
    }

    @Override
    public String getStatus() {
        return this.s;
    }

    static {
        O = AutoClicker.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}


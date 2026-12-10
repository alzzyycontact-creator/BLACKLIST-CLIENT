/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.blacklist.loader.features.render.AnimationsFactory
 *  net.minecraft.util.Arm
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.render;

import com.google.gson.JsonObject;
import com.blacklist.config.AnimationConfigMigration;
import com.blacklist.loader.SwingPose;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.util.Arm;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.ClientPlayerEntity;

public class Animations
extends Module {
    private static final boolean M = Animations.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<SwingPose> k;
    private static Supplier<SwingPose> b;
    private final ModeSetting c = this.addSetting(new ModeSetting(this, "Swing", "Swing preset", "Module 6", SwingPose.MODES){

        @Override
        public String getDisplayName() {
            return "Mode";
        }

        @Override
        public void setValue(String string) {
            super.setValue(Animations.mapLegacyMode(string));
        }
    });
    private final BooleanSetting H = this.M("Only with aura", "Use swing presets while Kill Aura has a target", false);
    private final NumberSetting F = this.G("Legacy Strength", "Classic preset strength", 20.0, 20.0, 75.0, 0.1);
    private final NumberSetting T = this.G("Swing Strength", "Preset movement strength", 8.0, 1.0, 10.0, 0.1);
    private final NumberSetting s = this.G("Angle", "Module 2 and Module 4 angle", 100.0, 0.0, 360.0, 1.0);
    private final NumberSetting n = this.G("Turn", "Shift and Break turn", 0.0, -90.0, 90.0, 0.5);
    private final NumberSetting f = this.G("Down Strength", "Additional downward swing movement", 0.0, 0.0, 1.0, 0.05);
    private final NumberSetting m = this.G("Distance", "Preset depth", 0.25, 0.0, 0.8, 0.01);
    private final BooleanSetting S = this.M("Smooth Motion", "Ease swing progress", true);
    private final NumberSetting d = this.G("Smooth Amount", "Blend cubic easing", 0.65, 0.0, 1.0, 0.05);
    private final NumberSetting D = this.G("Motion Curve", "Progress curve exponent", 1.0, 0.45, 2.5, 0.05);
    private final BooleanSetting L = this.M("Item 360", "Continuously rotate held items", false);
    private final ModeSetting p = this.addSetting(new ModeSetting("Spin Axis", "Continuous spin axis", "X", "X", "Y", "Z"));
    private final NumberSetting W = this.G("Spin Speed", "Continuous spin speed", 3.6, 0.2, 12.0, 0.1);
    private final BooleanSetting P = this.M("Slow", "Override local hand swing duration", false);
    private final NumberSetting v = this.G("Speed", "Swing duration in ticks", 12.0, 1.0, 50.0, 1.0);
    private final SwingPose C = M ? null : new com.blacklist.loader.features.render.g_();
    private static Animations Y;

    public Animations() {
        super("Animations", "Change your swing animation and make held items spin", Category.VISUALS, -1);
        Y = this;
        this.F.visibleWhen(() -> this.c.is("Mode 2") || this.c.is("Mode 3") || this.c.is("Mode 4"));
        this.T.visibleWhen(() -> switch ((String)this.c.getValue()) {
            case "Module 1", "Module 2", "Module 3", "Module 4", "Module 6", "Module 7", "Shift", "Break", "Lunge", "Spear", "Jelly", "Shake" -> true;
            default -> false;
        });
        this.f.visibleWhen(() -> switch ((String)this.c.getValue()) {
            case "Mode 1", "Mode 2", "Mode 3", "Mode 4", "Mode 5", "Module 8" -> false;
            default -> true;
        });
        this.m.visibleWhen(() -> switch ((String)this.c.getValue()) {
            case "Module 2", "Module 4", "Slant", "Triangle", "Shift", "Break", "Lunge", "Spear", "Down", "Jelly", "Shake" -> true;
            default -> false;
        });
        this.s.visibleWhen(() -> this.c.is("Module 2") || this.c.is("Module 4"));
        this.n.visibleWhen(() -> this.c.is("Shift") || this.c.is("Break"));
        this.d.visibleWhen(this.S::getValue);
        this.p.visibleWhen(this.L::getValue);
        this.W.visibleWhen(this.L::getValue);
        this.v.visibleWhen(this.P::getValue);
        this.c.onChange(string -> {
            SwingPose swingPose = this.i();
            if (swingPose != null) {
                swingPose.resetCycle();
            }
        });
        this.G("Duration", "Retained legacy value", 1.0, 0.25, 3.0, 0.05).visibleWhen(() -> false);
        this.G("Strength", "Retained legacy value", 1.0, 0.0, 3.0, 0.05).visibleWhen(() -> false);
        this.M("Only During Swing", "Retained legacy value", false).visibleWhen(() -> false);
        this.M("Equip Motion", "Retained legacy value", false).visibleWhen(() -> false);
        this.M("Animate Offhand", "Retained legacy value", false).visibleWhen(() -> false);
    }

    private NumberSetting G(String string, String string2, double d, double d2, double d3, double d4) {
        return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
    }

    private BooleanSetting M(String string, String string2, boolean bl) {
        return this.addSetting(new BooleanSetting(string, string2, bl));
    }

    public static Animations getInstance() {
        return Y;
    }

    public List<Setting<?>> swingSettings() {
        return List.of(this.c, this.H, this.F, this.T, this.s, this.n, this.f, this.m, this.S, this.P, this.v);
    }

    public List<Setting<?>> tuningSettings() {
        return List.of(this.d, this.D, this.L, this.p, this.W);
    }

    @Override
    public String getDisplayName() {
        return "SwingAnimation";
    }

    public String getSwingMode() {
        return (String)this.c.getValue();
    }

    private boolean Z() {
        Aura aura = Aura.getInstance();
        return aura != null && aura.getTarget() != null;
    }

    public boolean appliesTo(Arm arm) {
        ClientPlayerEntity clientPlayerEntity = Animations.getMc().player;
        return this.isRuntimeActive() && clientPlayerEntity != null && clientPlayerEntity.getMainArm() == arm;
    }

    public boolean customSwing(Arm arm) {
        return this.appliesTo(arm) && ((Boolean)this.H.getValue() == false || this.Z()) && this.I() != null;
    }

    public boolean keepEquipMotion() {
        return false;
    }

    public boolean slowEnabled() {
        return (Boolean)this.P.getValue();
    }

    public int swingDuration(int n) {
        return (Boolean)this.P.getValue() != false ? ((Double)this.v.getValue()).intValue() : n;
    }

    public void swing(MatrixStack matrixStack, Arm arm, float f) {
        SwingPose swingPose = this.I();
        if (swingPose == null) {
            return;
        }
        swingPose.context(Animations.getMc().player, Animations.getMc().world);
        swingPose.swing(matrixStack, (String)this.c.getValue(), arm == Arm.LEFT, f, new SwingPose.Parameters(((Double)this.F.getValue()).floatValue(), ((Double)this.T.getValue()).floatValue(), ((Double)this.s.getValue()).floatValue(), ((Double)this.n.getValue()).floatValue(), ((Double)this.f.getValue()).floatValue(), ((Double)this.m.getValue()).floatValue(), (Boolean)this.S.getValue(), ((Double)this.d.getValue()).floatValue(), ((Double)this.D.getValue()).floatValue()));
    }

    public void itemSpin(MatrixStack matrixStack) {
        if (!this.isRuntimeActive() || !((Boolean)this.L.getValue()).booleanValue()) {
            return;
        }
        SwingPose swingPose = this.I();
        if (swingPose == null) {
            return;
        }
        swingPose.context(Animations.getMc().player, Animations.getMc().world);
        swingPose.spin(matrixStack, (String)this.p.getValue(), (Double)this.W.getValue());
    }

    @Override
    public void onEnable() {
        this.M();
        BlacklistLog.info("SwingAnimation", "Activated preset {}", this.c.getValue());
    }

    @Override
    public void onDisable() {
        this.M();
        BlacklistLog.info("SwingAnimation", "Cleared swing cycle and item spin state", new Object[0]);
    }

    private void M() {
        SwingPose swingPose = this.i();
        if (swingPose != null) {
            swingPose.reset();
        }
    }

    private SwingPose I() {
        return M ? (k == null ? null : k.get()) : this.C;
    }

    private SwingPose i() {
        return M ? (b == null ? null : b.get()) : this.C;
    }

    public static void useStreamedPose(Supplier<SwingPose> supplier, Supplier<SwingPose> supplier2) {
        if (!M) {
            throw new IllegalStateException("The streamed SwingAnimation host requires its bootstrap marker");
        }
        k = Objects.requireNonNull(supplier);
        b = Objects.requireNonNull(supplier2);
    }

    public static String mapLegacyMode(String string) {
        return AnimationConfigMigration.mode(string);
    }

    public static void migrate(JsonObject jsonObject) {
        AnimationConfigMigration.migrate(jsonObject);
    }
}


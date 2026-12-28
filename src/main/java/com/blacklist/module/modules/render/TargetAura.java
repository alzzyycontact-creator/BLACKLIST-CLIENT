/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.TargetAuraFactory
 *  net.minecraft.entity.LivingEntity
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.TargetEffect;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.CombatVisualTarget;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render3D;
import com.blacklist.render.Theme;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.entity.LivingEntity;

public final class TargetAura
extends Module {
    private static final boolean w = TargetAura.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<TargetEffect> i;
    private static Supplier<TargetEffect> d;
    private static TargetAura f;
    private final ModeSetting K = this.addSetting(new ModeSetting("Style", "Composed target effect", "Holo Diamonds", "Orbit", "Helix", "Energy", "Halo", "Atom", "Vortex", "Scanner", "BL", "Holo Diamonds", "Lock On", "Lightning", "Hex Shield"));
    private final ModeSetting T = this.addSetting(new ModeSetting(this, "Source", "Read-only target source", "Auto", new String[]{"Auto", "Aura", "Combat", "Crosshair"}){

        @Override
        public void setValue(String string) {
            super.setValue(TargetAura.E(string));
        }

        @Override
        public boolean acceptsValue(String string) {
            return super.acceptsValue(TargetAura.E(string));
        }
    });
    private final NumberSetting x = this.addSetting(new NumberSetting("Speed", "Cycles per second", 0.65, 0.1, 3.0, 0.05));
    private final NumberSetting B = this.addSetting(new NumberSetting("Width", "Trail width", 0.045, 0.01, 0.15, 0.005));
    private final NumberSetting o = this.addSetting(new NumberSetting("Particles Per Second", "Persistent aura emission", 18.0, 0.0, 60.0, 1.0));
    private final BooleanSetting l = this.addSetting(new BooleanSetting("Bloom", "Explicit glow pass", true));
    private final BooleanSetting N = this.addSetting(new BooleanSetting("Theme Colors", "Follow current theme", true));
    private final ColorSetting A = this.addSetting(new ColorSetting("Color", "Primary color", Theme.accent));
    private final ColorSetting R = this.addSetting(new ColorSetting("Gradient", "Secondary color", Theme.secondary));
    private final TargetEffect.Settings p = new TargetEffect.Settings(this.K, this.x, this.B, this.o, this.l, this.N, this.A, this.R);
    private final TargetEffect D = w ? null : new com.blacklist.loader.features.render.g();

    private static String E(String string) {
        return "KillAura".equalsIgnoreCase(string) ? "Aura" : string;
    }

    public TargetAura() {
        super("TargetAura", "Adds a glow effect around your target", Category.VISUALS, -1);
        f = this;
        this.A.visibleWhen(() -> (Boolean)this.N.getValue() == false);
        this.R.visibleWhen(() -> (Boolean)this.N.getValue() == false);
        this.K.onChange(string -> {
            TargetEffect targetEffect = this.W();
            if (targetEffect != null) {
                targetEffect.restyle();
            }
            BlacklistLog.info("TargetAura", "Style changed: {}", string);
        });
    }

    public static TargetAura getInstance() {
        return f;
    }

    public List<Setting<?>> effectSettings() {
        return List.of(this.K, this.T, this.x, this.B, this.o, this.l);
    }

    public List<Setting<?>> colorSettings() {
        return List.of(this.N, this.A, this.R);
    }

    public boolean glowing() {
        if(com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return false;
        TargetEffect targetEffect = this.M();
        return targetEffect != null && targetEffect.glowing();
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("TargetAura", "Expanded body-height aura: style={}, width={}, particle rate={}/s; readable base with bloom off", this.K.getValue(), this.B.getValue(), this.o.getValue());
    }

    @Override
    public void onTick() {
        if(com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        LivingEntity livingEntity = CombatVisualTarget.resolve((String)this.T.getValue());
        TargetEffect targetEffect = this.M();
        if (targetEffect != null) {
            targetEffect.tick(this.p, livingEntity);
        }
    }

    public void prepare(float f) {
        TargetEffect targetEffect;
        boolean bl = this.isRuntimeActive() && !com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this);
        TargetEffect targetEffect2 = targetEffect = bl ? this.M() : this.W();
        if (targetEffect != null) {
            targetEffect.prepare(this.p, bl ? CombatVisualTarget.resolve((String)this.T.getValue()) : null, f, bl);
        }
    }

    public void render(Render3D render3D, float f, boolean bl) {
        if(com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        TargetEffect targetEffect = this.M();
        if (targetEffect != null) {
            targetEffect.render(render3D, bl);
        }
    }

    @Override
    public void onDisable() {
        TargetEffect targetEffect = this.W();
        if (targetEffect != null) {
            targetEffect.clear();
        }
    }

    private TargetEffect M() {
        return w ? (i == null ? null : i.get()) : this.D;
    }

    private TargetEffect W() {
        return w ? (d == null ? null : d.get()) : this.D;
    }

    public static void useStreamedEffect(Supplier<TargetEffect> supplier, Supplier<TargetEffect> supplier2) {
        if (!w) {
            throw new IllegalStateException("The streamed TargetAura host requires its bootstrap marker");
        }
        i = Objects.requireNonNull(supplier);
        d = Objects.requireNonNull(supplier2);
    }
}


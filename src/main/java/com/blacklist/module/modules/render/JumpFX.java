/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.JumpFxFactory
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.JumpEffects;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PreparedRenderType;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderServices;
import com.blacklist.render.StagedVertexBuffer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.network.ClientPlayerEntity;

public final class JumpFX
extends Module {
    private static final boolean v = JumpFX.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<JumpEffects> x;
    private static Supplier<JumpEffects> F;
    private static JumpFX W;
    private final ModeSetting B = this.addSetting(new ModeSetting("Mode", "Terrain outlines, BL and Clarity jump effects", "BL", "Terrain", "BL", "Ripple", "Shockwave", "Rune", "Bloom", "Corona", "Vortex", "Spectrum", "Cloud", "End Rod", "Crit", "Flame", "Soul Flame", "Happy Villager"));
    private final ModeSetting d = this.addSetting(new ModeSetting("Trigger", "Movement transition", "Land", "Jump", "Land", "Both"));
    private final NumberSetting f = this.addSetting(new NumberSetting("Maximum Radius", "Blocks", 1.0, 1.0, 8.0, 0.25));
    private final NumberSetting o = this.addSetting(new NumberSetting("Pulse Duration", "Seconds", 1.0, 0.3, 3.0, 0.05));
    private final NumberSetting l = this.addSetting(new NumberSetting("Wave Width", "Soft wave band in blocks", 0.9, 0.5, 3.0, 0.05));
    private final NumberSetting Q = this.addSetting(new NumberSetting(this, "Outline Thickness", "World-space stroke width", 0.04, 0.005, 0.08, 0.005){

        @Override
        public String getValueAsString() {
            return String.format(Locale.ROOT, "%.3f", this.getValue());
        }
    });
    private final ModeSetting P = this.addSetting(new ModeSetting("Color Theme", "Theme gradient, white or custom color", "Custom", "Theme", "White", "Custom"));
    private final ColorSetting z = this.addSetting(new ColorSetting("Color", "Custom outline color", -15204097));
    private final NumberSetting C = this.addSetting(new NumberSetting("Opacity", "Outline opacity", 0.35, 0.05, 1.0, 0.05));
    private final NumberSetting K = this.addSetting(new NumberSetting("Glow Intensity", "Soft strokes and quality-controlled bloom", 2.0, 0.0, 2.0, 0.05));
    private final ColorSetting A = this.addSetting(new ColorSetting("Circle Colour", "Primary circle color", -9452545));
    private final ColorSetting p = this.addSetting(new ColorSetting("Circle Colour 2", "Secondary circle color", -3703297));
    private final NumberSetting J = this.addSetting(new NumberSetting("Circle Size", "Circle scale in blocks", 1.6, 0.5, 6.0, 0.1));
    private final NumberSetting N = this.addSetting(new NumberSetting("Circle Duration", "Seconds", 0.9, 0.2, 3.0, 0.1));
    private final BooleanSetting D = this.addSetting(new BooleanSetting("Circle Through Walls", "Show circles through terrain", false));
    private final NumberSetting H = this.addSetting(new NumberSetting("Radius", "Particle ring radius in blocks", 0.6, 0.1, 3.0, 0.1));
    private final NumberSetting O = this.addSetting(new NumberSetting("Points", "Particles per jump or landing", 16.0, 4.0, 64.0, 1.0));
    private final BooleanSetting r = this.addSetting(new BooleanSetting("Only Sprinting", "Emit Clarity effects only while sprinting", false));
    private final JumpEffects w = v ? null : new com.blacklist.loader.features.render.gx();

    public JumpFX() {
        super("JumpFX", "Adds glowing effects when you jump and land", Category.VISUALS, -1);
        W = this;
        this.z.visibleWhen(() -> this.s() && this.P.is("Custom"));
        for (Setting setting : List.of(this.f, this.o, this.Q, this.P, this.C)) {
            setting.visibleWhen(this::s);
        }
        for (Setting setting : List.of(this.A, this.p, this.J, this.N, this.D)) {
            setting.visibleWhen(() -> JumpEffects.circleStyle((String)this.B.getValue()) >= 0);
        }
        for (NumberSetting numberSetting : List.of(this.H, this.O)) {
            numberSetting.visibleWhen(() -> JumpEffects.isParticle((String)this.B.getValue()));
        }
        this.r.visibleWhen(() -> JumpEffects.reference((String)this.B.getValue()));
        this.K.visibleWhen(() -> this.s() || JumpEffects.circleStyle((String)this.B.getValue()) >= 0);
        this.l.visibleWhen(() -> this.B.is("Terrain"));
        this.B.onChange(string -> {
            this.r();
            BlacklistLog.info("JumpFX", "Mode changed: {}; active pulses cleared", string);
        });
    }

    public Setting<?> modeSetting() {
        return this.B;
    }

    public List<Setting<?>> triggerSettings() {
        return List.of(this.B, this.d, this.r);
    }

    public List<Setting<?>> shapeSettings() {
        return List.of(this.f, this.o, this.l, this.Q, this.J, this.N, this.D, this.H, this.O);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.P, this.z, this.C, this.K, this.A, this.p);
    }

    public static JumpFX getInstance() {
        return W;
    }

    @Override
    public void onEnable() {
        this.clear();
        BlacklistLog.info("JumpFX", "Enabled; mode={}, trigger={}, bounded world effects and native particles", this.B.getValue(), this.d.getValue());
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    private boolean s() {
        return this.B.is("Terrain") || this.B.is("BL");
    }

    private void r() {
        JumpEffects jumpEffects = this.R();
        if (jumpEffects != null) {
            jumpEffects.clearEffects();
        }
    }

    public void clear() {
        JumpEffects jumpEffects = this.R();
        if (jumpEffects != null) {
            jumpEffects.clear();
        }
    }

    private JumpEffects.Options q() {
        return new JumpEffects.Options((String)this.B.getValue(), (String)this.d.getValue(), (Double)this.f.getValue(), (Double)this.o.getValue(), (Double)this.l.getValue(), (Double)this.Q.getValue(), (String)this.P.getValue(), (Integer)this.z.getValue(), (Double)this.C.getValue(), (Double)this.K.getValue(), (Integer)this.A.getValue(), (Integer)this.p.getValue(), (Double)this.J.getValue(), (Double)this.N.getValue(), (Boolean)this.D.getValue(), (Double)this.H.getValue(), ((Double)this.O.getValue()).intValue(), (Boolean)this.r.getValue());
    }

    public void prepare() {
        if(com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)){this.clear();return;}
        JumpEffects jumpEffects = this.j();
        if (jumpEffects != null) {
            jumpEffects.prepare(this.q(), this.isRuntimeActive());
        }
    }

    private boolean Q() {
        ClientPlayerEntity clientPlayerEntity = this.getPlayer();
        Module module = RenderServices.module("Fly");
        Module module2 = RenderServices.module("Freecam");
        return !(clientPlayerEntity == null || !clientPlayerEntity.isAlive() || clientPlayerEntity.isSpectator() || clientPlayerEntity.isTouchingWater() || clientPlayerEntity.isInLava() || clientPlayerEntity.isClimbing() || clientPlayerEntity.hasVehicle() || clientPlayerEntity.isGliding() || clientPlayerEntity.getAbilities().flying || module != null && module.isOperational() || module2 != null && module2.isOperational());
    }

    public void groundJump() {
        if(com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this))return;
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        JumpEffects jumpEffects = this.j();
        if (jumpEffects != null) {
            jumpEffects.groundJump(this.q(), JumpFX.getMc().world, this.getPlayer(), this.Q());
        }
    }

    public void afterMovement() {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this) || !this.isRuntimeActive() || !this.isInGame()) {
            this.clear();
            return;
        }
        JumpEffects jumpEffects = this.j();
        if (jumpEffects != null) {
            jumpEffects.afterMovement(this.q(), JumpFX.getMc().world, this.getPlayer(), this.Q());
        }
    }

    public boolean glowing() {
        if(com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this))return false;
        if (!this.isRuntimeActive()) {
            return false;
        }
        JumpEffects jumpEffects = this.j();
        return jumpEffects != null && jumpEffects.glowing();
    }

    public void render(Render3D render3D, boolean bl) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        if (!this.isRuntimeActive()) {
            return;
        }
        JumpEffects jumpEffects = this.j();
        if (jumpEffects != null) {
            jumpEffects.render(render3D, bl);
        }
    }

    public static RenderLayer circleType(int n, boolean bl) {
        JumpFX jumpFX = W;
        JumpEffects jumpEffects = jumpFX == null ? null : jumpFX.R();
        return jumpEffects == null ? null : jumpEffects.circleType(n, bl);
    }

    public static boolean drawCircle(PreparedRenderType preparedRenderType, StagedVertexBuffer.ExecuteInfo executeInfo) {
        JumpFX jumpFX = W;
        JumpEffects jumpEffects = jumpFX == null ? null : jumpFX.R();
        return jumpEffects != null && jumpEffects.drawCircle(preparedRenderType, executeInfo);
    }

    private JumpEffects j() {
        return v ? (x == null ? null : x.get()) : this.w;
    }

    private JumpEffects R() {
        return v ? (F == null ? null : F.get()) : this.w;
    }

    public static void useStreamedEffects(Supplier<JumpEffects> supplier, Supplier<JumpEffects> supplier2) {
        if (!v) {
            throw new IllegalStateException("The streamed JumpFX host requires its bootstrap marker");
        }
        x = Objects.requireNonNull(supplier);
        F = Objects.requireNonNull(supplier2);
    }
}


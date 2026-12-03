/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.PearlFactory
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.PearlField;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderBatch;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.math.MatrixStack;

public final class PearlParticles
extends Module {
    private static final boolean b = PearlParticles.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<PearlField> i;
    private static Supplier<PearlField> P;
    private static PearlParticles J;
    private final ColorSetting U = this.addSetting(new ColorSetting("Color", "Particle tint", -8866817));
    private final NumberSetting m = this.K("Spawn Rate", "Particles per pearl each tick", 10.0, 1.0, 10.0, 1.0);
    private final NumberSetting F = this.K("Size", "Billboard width in blocks", 0.3, 0.05, 0.5, 0.01);
    private final NumberSetting l = this.K("Lifetime", "Seconds", 0.5, 0.5, 3.0, 0.1);
    private final NumberSetting O = this.K("Spread", "Initial velocity spread", 0.2, 0.01, 0.2, 0.01);
    private final NumberSetting r = this.K("Gravity", "Downward acceleration per tick", 0.008, 0.0, 0.03, 0.001);
    private final NumberSetting K = this.K("Fade Speed", "Opacity fade exponent", 2.0, 0.3, 2.0, 0.1);
    private final BooleanSetting N = this.addSetting(new BooleanSetting("Color Animation", "Animate the theme gradient", false));
    private final PearlField Q = b ? null : new com.blacklist.loader.features.render.bo();

    public PearlParticles() {
        super("Pearl Particles", "Gives ender pearls a glowing trail", Category.VISUALS, -1);
        J = this;
        this.U.visibleWhen(() -> (Boolean)this.N.getValue() == false);
    }

    public List<Setting<?>> emissionSettings() {
        return List.of(this.m, this.F, this.l);
    }

    public List<Setting<?>> colorSettings() {
        return List.of(this.N, this.U);
    }

    public List<Setting<?>> motionSettings() {
        return List.of(this.O, this.r, this.K);
    }

    private NumberSetting K(String string, String string2, double d, double d2, double d3, double d4) {
        return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
    }

    public static PearlParticles getInstance() {
        return J;
    }

    public void clear() {
        PearlField pearlField = this.s();
        if (pearlField != null) {
            pearlField.clear();
        }
    }

    @Override
    public void onEnable() {
        this.clear();
        BlacklistLog.info("PearlParticles", "Enabled; max 32 observed pearls, 4096 particles; source bloom sprite", new Object[0]);
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    @Override
    public void onTick() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            this.clear();
            return;
        }
        PearlField pearlField = this.y();
        if (pearlField != null) {
            pearlField.tick((Entity)this.getPlayer(), PearlParticles.getMc().world, ((Double)this.m.getValue()).intValue(), (Double)this.O.getValue(), (Double)this.r.getValue(), (Double)this.l.getValue());
        }
    }

    public boolean glowing(double d) {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return false;
        }
        PearlField pearlField = this.y();
        return pearlField != null && pearlField.glowing(PearlParticles.getMc().world, d, (Double)this.l.getValue(), (Double)this.K.getValue(), (Boolean)this.N.getValue(), (Integer)this.U.getValue());
    }

    public void render(MatrixStack matrixStack, RenderBatch renderBatch, CameraRenderState cameraRenderState, double d, boolean bl) {
        if (!this.isRuntimeActive()) {
            return;
        }
        PearlField pearlField = this.y();
        if (pearlField != null) {
            pearlField.render(matrixStack, renderBatch, cameraRenderState, PearlParticles.getMc().world, d, (Double)this.F.getValue(), (Double)this.l.getValue(), (Double)this.K.getValue(), (Boolean)this.N.getValue(), (Integer)this.U.getValue());
        }
    }

    private PearlField y() {
        return b ? (i == null ? null : i.get()) : this.Q;
    }

    private PearlField s() {
        return b ? (P == null ? null : P.get()) : this.Q;
    }

    public static void useStreamedField(Supplier<PearlField> supplier, Supplier<PearlField> supplier2) {
        if (!b) {
            throw new IllegalStateException("The streamed Pearl Particles host requires its bootstrap marker");
        }
        i = Objects.requireNonNull(supplier);
        P = Objects.requireNonNull(supplier2);
    }
}


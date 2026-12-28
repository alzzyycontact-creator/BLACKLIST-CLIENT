/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.BlacklistSkyFactory
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.block.enums.CameraSubmersionType
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.BlacklistSkyPass;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Theme;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.block.enums.CameraSubmersionType;

public final class SkyShader
extends Module {
    private static final boolean k = SkyShader.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<BlacklistSkyPass> F;
    private static Supplier<BlacklistSkyPass> v;
    private static SkyShader h;
    private final ModeSetting B = this.addSetting(new ModeSetting("Mode", "Blacklist sky shader", "Core Caustic", "Water", "Caustic", "Nebula", "Aurora", "Starfall", "BlackHole", "Plasma", "Voronoi", "Core Caustic", "Core Nebula", "Sunset", "Thunderstorm", "Volcano", "Sandstorm", "Christmas"));
    private final NumberSetting T = this.T("Speed", "Animation speed", 1.2, 0.1, 5.0, 0.1);
    private final NumberSetting Q = this.T("Scale", "Pattern scale", 5.0, 1.0, 20.0, 0.5);
    private final NumberSetting l = this.T("Intensity", "Pattern intensity", 0.01, 0.001, 0.05, 0.001);
    private final NumberSetting s = this.T("Alpha", "Sky opacity", 1.0, 0.3, 1.0, 0.05);
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Theme Color", "Use the client accent", true));
    private final ColorSetting D = this.addSetting(new ColorSetting("Custom Color", "Sky tint", -1));
    private final NumberSetting N = this.T("Lightning Rate", "How often lightning strikes", 1.0, 0.25, 3.0, 0.05);
    private final BlacklistSkyPass S = k ? null : new com.blacklist.loader.features.render.gw();
    private int p = -1;
    private Object R;
    private String u;
    private boolean W;
    private boolean m;
    private String P;
    private String b;
    private int g;
    private float J;
    private int n;

    public SkyShader() {
        super("Sky Shader", "Adds animated sky effects", Category.VISUALS, -1);
        h = this;
        this.D.visibleWhen(() -> (Boolean)this.A.getValue() == false);
        this.Q.visibleWhen(() -> !this.u() && !this.B.is("BlackHole"));
        this.l.visibleWhen(() -> !this.u());
        this.s.visibleWhen(() -> !this.u());
        this.N.visibleWhen(() -> this.B.is("Thunderstorm") || this.B.is("Volcano"));
    }

    private NumberSetting T(String string, String string2, double d, double d2, double d3, double d4) {
        return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
    }

    public static SkyShader getInstance() {
        return h;
    }

    public ModeSetting styleSelector() {
        return this.B;
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.A, this.D, this.l, this.s);
    }

    public List<Setting<?>> motionSettings() {
        return List.of(this.T, this.Q, this.N);
    }

    private boolean u() {
        return this.B.is("Core Caustic") || this.B.is("Core Nebula") || this.B.is("Sunset") || this.B.is("Thunderstorm") || this.B.is("Volcano") || this.B.is("Sandstorm") || this.B.is("Christmas");
    }

    public int tint() {
        return (Boolean)this.A.getValue() != false ? Theme.accent : (Integer)this.D.getValue();
    }

    public float speed() {
        return ((Double)this.T.getValue()).floatValue();
    }

    public float scale() {
        return ((Double)this.Q.getValue()).floatValue();
    }

    public float intensity() {
        return ((Double)this.l.getValue()).floatValue();
    }

    public float lightningRate() {
        return ((Double)this.N.getValue()).floatValue();
    }

    public float alpha() {
        return this.u() ? 1.0f : ((Double)this.s.getValue()).floatValue();
    }

    public int fogColor() {
        String string = (String)this.B.getValue();
        int n = this.tint();
        float f = this.intensity();
        if (!string.equals(this.b) || n != this.g || f != this.J) {
            BlacklistSkyPass blacklistSkyPass = this.S();
            if (blacklistSkyPass == null) {
                return this.n;
            }
            this.b = string;
            this.g = n;
            this.J = f;
            this.n = blacklistSkyPass.horizon(string, n, f);
        }
        return this.n;
    }

    public boolean activeForCurrentDimension() {
        BlacklistSkyPass blacklistSkyPass;
        CustomSky customSky = CustomSky.getInstance();
        return !(!this.isRuntimeActive() || !this.isInGame() || customSky != null && customSky.isOperational() || !CustomSky.skyDimension(SkyShader.getMc().world.getDimension().skybox()) || SkyShader.getMc().gameRenderer.getCamera().getSubmersionType() != CameraSubmersionType.NONE || (blacklistSkyPass = this.S()) == null || this.p == PostEffects.resourceGeneration && !blacklistSkyPass.available((String)this.B.getValue()));
    }

    public void beginFrame() {
        this.m = false;
    }

    public boolean suppressVanillaSky() {
        return this.m && this.activeForCurrentDimension() && ((String)this.B.getValue()).equals(this.P);
    }

    @Override
    public void onEnable() {
        ShaderSkies.disableForLegacySky();
        this.clear();
        BlacklistLog.info("SkyShader", "Enabled; mode={}; CustomSky takes precedence when enabled", this.B.getValue());
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    @Override
    public void onTick() {
        BlacklistSkyPass blacklistSkyPass;
        CustomSky customSky;
        boolean bl;
        if (this.R != SkyShader.getMc().world) {
            this.clear();
            this.R = SkyShader.getMc().world;
        }
        boolean bl2 = bl = (customSky = CustomSky.getInstance()) != null && customSky.isOperational();
        if (bl && !this.W) {
            BlacklistLog.info("SkyShader", "CustomSky is enabled; Blacklist sky is suspended without changing either preference", new Object[0]);
        }
        this.W = bl;
        if (bl && (blacklistSkyPass = this.G()) != null) {
            blacklistSkyPass.suspend();
        }
    }

    public boolean render(Framebuffer framebuffer) {
        BlacklistSkyPass blacklistSkyPass;
        this.m = false;
        if (!this.activeForCurrentDimension()) {
            return false;
        }
        String string = (String)this.B.getValue();
        if (this.p != PostEffects.resourceGeneration) {
            this.clear();
            this.p = PostEffects.resourceGeneration;
            this.R = SkyShader.getMc().world;
        }
        if (!string.equals(this.u)) {
            this.u = string;
            BlacklistLog.info("SkyShader", "Rendering Blacklist shader {}; full-screen coverage, vanilla celestial/dark-disc/cloud suppression after success", string);
        }
        if ((blacklistSkyPass = this.S()) == null || !blacklistSkyPass.render(framebuffer, string, this)) {
            return false;
        }
        this.m = true;
        this.P = string;
        return true;
    }

    public void clear() {
        this.m = false;
        this.P = null;
        BlacklistSkyPass blacklistSkyPass = this.G();
        if (blacklistSkyPass != null) {
            blacklistSkyPass.clear();
        }
        this.p = -1;
        this.R = null;
        this.u = null;
        this.W = false;
    }

    private BlacklistSkyPass S() {
        return k ? (F == null ? null : F.get()) : this.S;
    }

    private BlacklistSkyPass G() {
        return k ? (v == null ? null : v.get()) : this.S;
    }

    public static void useStreamedPass(Supplier<BlacklistSkyPass> supplier, Supplier<BlacklistSkyPass> supplier2) {
        if (!k) {
            throw new IllegalStateException("The streamed Sky Shader host requires its bootstrap marker");
        }
        F = Objects.requireNonNull(supplier);
        v = Objects.requireNonNull(supplier2);
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.SnowFactory
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.material;

import com.blacklist.material.TerrainMaterials;
import com.blacklist.loader.SnowWeather;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.NoWeather;
import com.blacklist.module.modules.render.Removals;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.VisualClock;
import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.math.Vec3d;

public final class SnowGround
extends Module {
    public static final int TRAIL_POINTS = 48;
    public static final int TRAIL_BYTES = 800;
    private static final boolean Y = SnowGround.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<SnowWeather> s;
    private static Supplier<SnowWeather> W;
    private static SnowGround i;
    public final NumberSetting coverage = this.e("Coverage", "Snow coverage on exposed ground and roofs, percent", 100.0, 0.0, 100.0, 5.0);
    public final NumberSetting depth = this.e("Depth", "Soft drift relief and snow along upper edges, percent", 75.0, 0.0, 100.0, 5.0);
    public final NumberSetting sparkle = this.e("Sparkle", "Small sunlit ice crystals, percent", 30.0, 0.0, 100.0, 5.0);
    public final BooleanSetting snowfall = this.addSetting(new BooleanSetting("Snowfall", "Falling snow even in clear server weather", true));
    public final NumberSetting density = this.e("Density", "Falling snow density, percent", 85.0, 0.0, 100.0, 5.0);
    public final NumberSetting wind = this.e("Wind", "Sideways drift and rolling gusts, percent", 35.0, 0.0, 100.0, 5.0);
    public final NumberSetting radius = this.e("Radius", "Snowfall radius around the camera in blocks", 24.0, 12.0, 40.0, 2.0);
    public final ModeSetting quality = this.addSetting(new ModeSetting("Quality", "Snow detail and bounded flake count", "High", "Low", "Medium", "High"));
    public final BooleanSetting footsteps = this.addSetting(new BooleanSetting("Footsteps", "Clear powder beneath you and leave a soft walking trail", true));
    public final NumberSetting trailTime = this.e("Trail Time", "Seconds before walking trails fill back in", 12.0, 2.0, 30.0, 1.0);
    private final SnowWeather k = Y ? null : new com.blacklist.loader.features.render.bn();
    private Object J;
    private Object u;
    private int D = -1;
    private int H = -1;
    private boolean T = !Y;

    private NumberSetting e(String string, String string2, double d, double d2, double d3, double d4) {
        return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
    }

    public SnowGround() {
        super("Snow Ground", "Thick snow on the ground, drifts shaped by the wind and heavy snowfall", Category.RENDER, -1);
        i = this;
        this.density.visibleWhen(this.snowfall::getValue);
        this.wind.visibleWhen(this.snowfall::getValue);
        this.radius.visibleWhen(this.snowfall::getValue);
        this.trailTime.visibleWhen(this.footsteps::getValue);
        this.footsteps.onChange(bl -> this.S());
        this.snowfall.onChange(bl -> this.c());
        this.quality.onChange(string -> {
            this.c();
            TerrainMaterials.refreshTags();
        });
        this.radius.onChange(d -> this.c());
    }

    public static boolean active() {
        return i != null && i.isRuntimeActive();
    }

    public static boolean terrainActive() {
        SnowGround snowGround = i;
        return snowGround != null && snowGround.isRuntimeActive() && snowGround.b() != null;
    }

    public static SnowGround getInstance() {
        return i;
    }

    public int detail() {
        return this.quality.is("High") ? 2 : (this.quality.is("Medium") ? 1 : 0);
    }

    public static int flakeLimit(int n) {
        return n >= 2 ? 3200 : (n == 1 ? 1600 : 800);
    }

    public static boolean precipitationActive() {
        SnowGround snowGround = i;
        return snowGround != null && SnowGround.active() && snowGround.D != PostEffects.resourceGeneration && (Boolean)snowGround.snowfall.getValue() != false && (Double)snowGround.density.getValue() > 0.0 && !NoWeather.isActive() && !Removals.removes("weather");
    }

    public void clear() {
        SnowWeather snowWeather = this.U();
        if (snowWeather != null) {
            snowWeather.clear();
        }
        this.u = null;
        this.J = null;
    }

    private void c() {
        SnowWeather snowWeather = this.U();
        if (snowWeather != null) {
            snowWeather.clearSnowfall();
        }
    }

    private void S() {
        SnowWeather snowWeather = this.U();
        if (snowWeather != null) {
            snowWeather.clearTrail();
        }
    }

    public void writeTrail(ByteBuffer byteBuffer, Vec3d vec3d, double d, boolean bl) {
        SnowWeather snowWeather = this.b();
        if (snowWeather == null) {
            for (int i = 0; i < 100; ++i) {
                byteBuffer.putLong(0L);
            }
            return;
        }
        snowWeather.writeTrail(byteBuffer, vec3d, d, (Double)this.trailTime.getValue(), bl && SnowGround.active() && (Boolean)this.footsteps.getValue() != false && this.J == SnowGround.mc.world && this.u == SnowGround.mc.player);
    }

    public void suspendRendering() {
        this.clear();
        this.D = PostEffects.resourceGeneration;
    }

    public static boolean replacesPrecipitation() {
        if (!SnowGround.precipitationActive()) {
            return false;
        }
        SnowWeather snowWeather = i.b();
        return snowWeather != null && snowWeather.prepared();
    }

    @Override
    public void onEnable() {
        this.clear();
        TerrainMaterials.activated();
        TerrainMaterials.refreshTags();
        BlacklistLog.info("SnowGround", "Enabled powder and snowfall; quality={}, flake cap={}, radius={} blocks, footsteps={}, trail={} seconds", this.quality.getValue(), SnowGround.flakeLimit(this.detail()), this.radius.getValue(), this.footsteps.getValue(), this.trailTime.getValue());
        TerrainMaterials.describeSnow(this.detail());
        boolean bl = NoWeather.isActive();
        if (((Boolean)this.snowfall.getValue()).booleanValue() && (bl || Removals.removes("weather"))) {
            BlacklistLog.info("SnowGround", "Snowfall hidden while {} removes weather; powder and footsteps still draw", bl ? "NoWeather" : "Removals");
        }
    }

    @Override
    public void onDisable() {
        this.clear();
        TerrainMaterials.refreshTags();
        TerrainMaterials.releaseIfIdle();
    }

    @Override
    public String getStatus() {
        return this.isRuntimeActive() && TerrainMaterials.snowFailed() ? "Material fallback" : "";
    }

    @Override
    public void onTick() {
        boolean bl;
        boolean bl2 = bl = this.b() != null;
        if (bl != this.T) {
            this.T = bl;
            TerrainMaterials.refreshTags();
            BlacklistLog.info("SnowGround", "Delivered snow weather {}; refreshing snow terrain", bl ? "attached" : "unavailable");
        }
        if (this.H != PostEffects.resourceGeneration) {
            this.clear();
            this.H = PostEffects.resourceGeneration;
        }
        if (!this.isInGame()) {
            this.clear();
            return;
        }
        if (this.J != SnowGround.mc.world || this.u != SnowGround.mc.player) {
            this.clear();
            this.J = SnowGround.mc.world;
            this.u = SnowGround.mc.player;
        }
        if (mc.isPaused()) {
            return;
        }
        SnowWeather snowWeather = this.b();
        if (snowWeather == null) {
            return;
        }
        Vec3d vec3d = new Vec3d(SnowGround.mc.player.getX(), SnowGround.mc.player.getBoundingBox().minY, SnowGround.mc.player.getZ());
        snowWeather.feet(vec3d);
        if (((Boolean)this.footsteps.getValue()).booleanValue()) {
            snowWeather.footsteps(vec3d, SnowGround.mc.player.isOnGround() && !SnowGround.mc.player.hasVehicle() && !SnowGround.mc.player.isSpectator() && !SnowGround.mc.player.isTouchingWater() && !SnowGround.mc.player.getAbilities().flying, VisualClock.tickTime(), (Double)this.trailTime.getValue());
        } else {
            snowWeather.clearTrail();
        }
        if (!SnowGround.precipitationActive()) {
            snowWeather.clearSnowfall();
            return;
        }
        snowWeather.snowfall(SnowGround.mc.gameRenderer.getCamera().getCameraPos(), (Double)this.radius.getValue(), (Double)this.density.getValue() / 100.0, (Double)this.wind.getValue() / 100.0, SnowGround.flakeLimit(this.detail()), SnowGround.mc.world);
    }

    public void prepare(float f, CameraRenderState cameraRenderState) {
        if (!SnowGround.active() || this.J != SnowGround.mc.world || this.u != SnowGround.mc.player) {
            this.clear();
            return;
        }
        SnowWeather snowWeather = this.b();
        if (snowWeather == null) {
            return;
        }
        snowWeather.feet(SnowGround.mc.player.getCameraPosVec(f).subtract(0.0, (double)SnowGround.mc.player.getStandingEyeHeight(), 0.0));
        if (!SnowGround.precipitationActive()) {
            snowWeather.clearSnowfall();
            return;
        }
        snowWeather.prepare(cameraRenderState.pos, f);
    }

    public void render(Render3D render3D) {
        if (!SnowGround.active() || !SnowGround.precipitationActive() || this.J != SnowGround.mc.world || this.u != SnowGround.mc.player) {
            return;
        }
        SnowWeather snowWeather = this.b();
        if (snowWeather != null) {
            snowWeather.render(render3D);
        }
    }

    private SnowWeather b() {
        return Y ? (s == null ? null : s.get()) : this.k;
    }

    private SnowWeather U() {
        return Y ? (W == null ? null : W.get()) : this.k;
    }

    public static void useStreamedWeather(Supplier<SnowWeather> supplier, Supplier<SnowWeather> supplier2) {
        if (!Y) {
            throw new IllegalStateException("The streamed Snow Ground host requires its bootstrap marker");
        }
        s = Objects.requireNonNull(supplier);
        W = Objects.requireNonNull(supplier2);
    }
}


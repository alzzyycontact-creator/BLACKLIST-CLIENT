/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Position
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.world.dimension.DimensionType$Skybox
 *  net.minecraft.world.Heightmap$Type
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ParticleContact;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.Theme;
import com.blacklist.render.effect.EffectBudgets;
import com.blacklist.render.effect.WorldVisualEffect;
import com.blacklist.render.effect.celestial.CelestialField;
import java.util.List;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.Heightmap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public final class CelestialWeather
extends Module
implements WorldVisualEffect {
    private static CelestialWeather P;
    public final ModeSetting style = this.addSetting(new ModeSetting("Style", "Local celestial atmosphere", "Meteor Shower", "Meteor Shower", "Stardust", "Astral Rain", "Glowing Snow"));
    public final NumberSetting density = this.z("Density", "Emission strength within the weather budget", 1.0, 0.1, 4.0, 0.1);
    public final NumberSetting speed = this.z("Speed", "Flight and floating motion", 1.0, 0.0, 3.0, 0.1);
    public final NumberSetting size = this.z("Size", "Meteor cores, dust, droplets and snowflakes", 1.0, 0.4, 2.5, 0.1);
    public final BooleanSetting theme = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme palette", true));
    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Celestial cores and dust", -2561281));
    public final ColorSetting secondary = this.addSetting(new ColorSetting("Secondary Color", "Celestial tails and contact glow", -6059009));
    public final BooleanSetting bloom = this.addSetting(new BooleanSetting("Bloom", "Use shared world glow", true));
    public final NumberSetting radius = this.z("Radius", "World-space emission region in blocks", 28.0, 8.0, 48.0, 1.0);
    public final NumberSetting wind = this.z("Wind Strength", "Coherent horizontal drift", 0.8, 0.0, 6.0, 0.1);
    public final BooleanSetting surfaceImpacts = this.addSetting(new BooleanSetting("Surface Impacts", "Selected nearby flights contact actual block surfaces", true));
    public final NumberSetting renderDistance = this.z("Render Distance", "Fade celestial weather beyond this distance", 80.0, 24.0, 128.0, 4.0);
    public final ModeSetting dimension = this.addSetting(new ModeSetting("Dimension Filter", "Choose where local weather appears", "Overworld", "Overworld", "All"));
    public final ModeSetting indoors = this.addSetting(new ModeSetting("Indoors", "Fade weather when the camera is sheltered", "Fade", "Fade", "Allow"));
    private final CelestialField.Ground L = this::Q;
    private final CelestialField U = new CelestialField();
    private Object r;
    private Object z;
    private Vec3d B;
    private int S;
    private boolean C;
    private boolean o;

    public CelestialWeather() {
        super("Celestial Weather", "Adds meteor showers, stardust and glowing rain and snow", Category.VISUALS, -1);
        P = this;
        this.color.visibleWhen(() -> (Boolean)this.theme.getValue() == false);
        this.secondary.visibleWhen(() -> (Boolean)this.theme.getValue() == false);
        this.surfaceImpacts.visibleWhen(() -> !this.style.is("Stardust") && !this.style.is("Glowing Snow"));
        this.indoors.visibleWhen(() -> !this.style.is("Glowing Snow"));
        this.style.onChange(string -> this.clear());
        this.dimension.onChange(string -> this.clear());
    }

    private NumberSetting z(String string, String string2, double d, double d2, double d3, double d4) {
        return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
    }

    public List<Setting<?>> effectSettings() {
        return List.of(this.style, this.density, this.speed, this.size);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.theme, this.color, this.secondary, this.bloom);
    }

    public List<Setting<?>> advancedSettings() {
        return List.of(this.radius, this.wind, this.surfaceImpacts, this.renderDistance, this.dimension, this.indoors);
    }

    public static CelestialWeather getInstance() {
        return P;
    }

    public CelestialField field() {
        return this.U;
    }

    public CelestialField.Options options() {
        CelestialField.Style style = this.style.is("Stardust") ? CelestialField.Style.STARDUST : (this.style.is("Astral Rain") ? CelestialField.Style.ASTRAL_RAIN : (this.style.is("Glowing Snow") ? CelestialField.Style.GLOWING_SNOW : CelestialField.Style.METEOR_SHOWER));
        return new CelestialField.Options(style, (Double)this.density.getValue(), (Double)this.radius.getValue(), (Double)this.speed.getValue(), (Double)this.size.getValue(), (Double)this.wind.getValue(), (Double)this.renderDistance.getValue(), (Boolean)this.theme.getValue() != false ? Theme.accent : (Integer)this.color.getValue(), (Boolean)this.theme.getValue() != false ? Theme.secondary : (Integer)this.secondary.getValue(), (Boolean)this.bloom.getValue(), (Boolean)this.surfaceImpacts.getValue(), EffectBudgets.detailLimit(256));
    }

    @Override
    public String effectName() {
        return "Celestial Weather";
    }

    @Override
    public void tick(MinecraftClient minecraftClient) {
        if (!this.isRuntimeActive() || minecraftClient.world == null || minecraftClient.player == null || !minecraftClient.player.isAlive()) {
            this.clear();
            return;
        }
        this.o = minecraftClient.isPaused();
        if (this.o) {
            return;
        }
        Vec3d vec3d3 = minecraftClient.gameRenderer.getCamera().getCameraPos();
        if (this.r != minecraftClient.world || this.z != minecraftClient.player || this.B != null && this.B.squaredDistanceTo(vec3d3) > 4096.0) {
            this.clear();
            this.r = minecraftClient.world;
            this.z = minecraftClient.player;
            BlacklistLog.debug(this.effectName(), "World field initialized; style={}; max flights={}; max sprites={}; max terrain queries/tick={}", this.style.getValue(), 256, 1024, 4);
        }
        this.B = vec3d3;
        if (this.dimension.is("Overworld") && minecraftClient.world.getDimension().comp_5220() != DimensionType.Skybox.field_64386) {
            this.U.clear();
            return;
        }
        if (this.S++ % 5 == 0) {
            boolean bl;
            BlockPos blockPos = BlockPos.ofFloored((Position)vec3d3);
            boolean bl2 = bl = this.indoors.is("Allow") || this.style.is("Glowing Snow") || minecraftClient.world.isChunkLoaded(blockPos) && minecraftClient.world.isSkyVisible(blockPos);
            if (bl != this.C) {
                BlacklistLog.debug(this.effectName(), "Exposure changed: {}; doorway fade active", bl ? "outdoors" : "sheltered");
            }
            this.C = bl;
        }
        this.U.tick(vec3d3, this.options(), this.C, (vec3d, vec3d2) -> ParticleContact.trace(minecraftClient.world, vec3d, vec3d2), this.style.is("Glowing Snow") ? this.L : null);
    }

    private double Q(int n, int n2) {
        ClientWorld clientWorld = MinecraftClient.getInstance().world;
        if (clientWorld == null || !clientWorld.isChunkLoaded(n >> 4, n2 >> 4)) {
            return Double.NaN;
        }
        return clientWorld.getTopY(Heightmap.Type.field_13197, n, n2);
    }

    @Override
    public void prepare(float f, CameraRenderState cameraRenderState) {
        if (!this.isRuntimeActive()) {
            this.U.clear();
            return;
        }
        this.U.prepare(cameraRenderState.pos, this.o ? 1.0f : f, RenderFrameContext.frustum());
    }

    @Override
    public void render(Render3D render3D, boolean bl) {
        this.U.render(render3D, bl);
    }

    @Override
    public boolean glowing() {
        return this.U.glowing();
    }

    @Override
    public boolean soft() {
        return this.U.soft();
    }

    @Override
    public void clear() {
        this.U.clear();
        this.z = null;
        this.r = null;
        this.B = null;
        this.S = 0;
        this.o = false;
        this.C = false;
    }

    @Override
    public void onEnable() {
        this.clear();
        BlacklistLog.info(this.effectName(), "Enabled {}; isolated weather pool; terrain queries capped at {}/tick", this.style.getValue(), 4);
    }

    @Override
    public void onDisable() {
        this.clear();
    }
}


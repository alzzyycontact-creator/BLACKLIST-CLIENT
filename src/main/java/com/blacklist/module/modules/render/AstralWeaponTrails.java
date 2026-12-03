/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.util.Hand
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import com.blacklist.render.effect.EffectBudgets;
import com.blacklist.render.effect.WorldVisualEffect;
import com.blacklist.render.effect.weapon.WeaponTrailGeometry;
import com.blacklist.render.effect.weapon.WeaponTrailRenderer;
import java.util.List;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;

public final class AstralWeaponTrails
extends Module
implements WorldVisualEffect {
    private static AstralWeaponTrails b;
    private final ModeSetting M = this.addSetting(new ModeSetting("Style", "Energy ribbon appearance", "Astral", "Astral", "Prismatic", "Void"));
    private final NumberSetting x = this.addSetting(new NumberSetting("Trail Duration", "Seconds of recent blade motion", 0.28, 0.1, 0.7, 0.02));
    private final NumberSetting D = this.addSetting(new NumberSetting("Width", "Ribbon span along the actual blade", 0.65, 0.15, 1.0, 0.05));
    private final NumberSetting L = this.addSetting(new NumberSetting("Intensity", "Body and leading edge brightness", 1.0, 0.2, 2.0, 0.1));
    private final BooleanSetting v = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme palette", true));
    private final ColorSetting z = this.addSetting(new ColorSetting("Primary Color", "Leading energy color", -8790017));
    private final ColorSetting m = this.addSetting(new ColorSetting("Secondary Color", "Fading wake color", -9142785));
    private final BooleanSetting T = this.addSetting(new BooleanSetting("Bloom", "Soft emissive halo on the native hand ribbon", true));
    private final BooleanSetting p = this.addSetting(new BooleanSetting("Sparks", "Small streaks separating from the swing", true));
    private final BooleanSetting W = this.addSetting(new BooleanSetting("First Person", "Show trails on the local rendered weapon", true));
    private final BooleanSetting G = this.addSetting(new BooleanSetting("Motion Smoothing", "Curve between captured blade poses", true));
    private Object F;
    private Object u;
    private Vec3d R;
    private int d = -1;
    private int H = -1;
    private boolean U;

    public AstralWeaponTrails() {
        super("Astral Weapon Trails", "Glowing trails that follow your sword or knife", Category.VISUALS, -1);
        b = this;
        this.z.visibleWhen(() -> (Boolean)this.v.getValue() == false);
        this.m.visibleWhen(() -> (Boolean)this.v.getValue() == false);
        this.M.onChange(string -> {
            WeaponTrailRenderer.clear();
            BlacklistLog.debug("WeaponTrails", "Style changed to {}; history reset", string);
        });
        this.W.onChange(bl -> WeaponTrailRenderer.clear());
    }

    public static AstralWeaponTrails getInstance() {
        return b;
    }

    public List<Setting<?>> effectSettings() {
        return List.of(this.M, this.x, this.D, this.L);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.v, this.z, this.m, this.T);
    }

    public List<Setting<?>> advancedSettings() {
        return List.of(this.p, this.W, this.G);
    }

    public int historyLimit() {
        return Math.max(16, EffectBudgets.detailLimit(64));
    }

    public WeaponTrailGeometry.Parameters parameters() {
        return new WeaponTrailGeometry.Parameters((String)this.M.getValue(), (Double)this.x.getValue(), (Double)this.D.getValue(), (Double)this.L.getValue(), (Boolean)this.v.getValue() != false ? Theme.accent : (Integer)this.z.getValue(), (Boolean)this.v.getValue() != false ? Theme.secondary : (Integer)this.m.getValue(), (Boolean)this.T.getValue() != false && EffectBudgets.quality != PostEffects.Quality.Off, (Boolean)this.p.getValue(), (Boolean)this.G.getValue(), EffectBudgets.enhanced() ? 3 : 2);
    }

    public boolean captureEnabled(ItemStack itemStack) {
        MinecraftClient minecraftClient = AstralWeaponTrails.getMc();
        return this.isRuntimeActive() && (Boolean)this.W.getValue() != false && SwordModels.eligible(itemStack) && minecraftClient.player != null && minecraftClient.world != null && minecraftClient.player.isAlive() && !minecraftClient.player.isUsingSpyglass() && minecraftClient.options.getPerspective().isFirstPerson();
    }

    @Override
    public String effectName() {
        return "WeaponTrails";
    }

    @Override
    public void onEnable() {
        this.clear();
        BlacklistLog.info("WeaponTrails", "Enabled {}; native sword layer and articulated knife blade capture, two hands, at most 128 retained samples", this.M.getValue());
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    @Override
    public void tick(MinecraftClient minecraftClient) {
        if (!this.isRuntimeActive()) {
            this.clear();
            return;
        }
        boolean bl = minecraftClient.options.getPerspective().isFirstPerson();
        if (this.F != minecraftClient.world || this.u != minecraftClient.player || this.U != bl || this.d != PostEffects.resourceGeneration) {
            this.clear();
            this.F = minecraftClient.world;
            this.u = minecraftClient.player;
            this.U = bl;
            this.d = PostEffects.resourceGeneration;
        }
        if (minecraftClient.player == null || minecraftClient.world == null || !minecraftClient.player.isAlive() || !bl) {
            WeaponTrailRenderer.clear();
            return;
        }
        Vec3d vec3d = minecraftClient.player.getEntityPos();
        if (this.R != null && this.R.squaredDistanceTo(vec3d) > 64.0) {
            WeaponTrailRenderer.clear();
            BlacklistLog.debug("WeaponTrails", "Cleared blade history after player relocation", new Object[0]);
        }
        this.R = vec3d;
        int n = minecraftClient.player.getInventory().getSelectedSlot();
        if (this.H != n) {
            WeaponTrailRenderer.clear(Hand.field_5808);
        }
        this.H = n;
        if (!SwordModels.eligible(minecraftClient.player.getMainHandStack())) {
            WeaponTrailRenderer.clear(Hand.field_5808);
        }
        if (!SwordModels.eligible(minecraftClient.player.getOffHandStack())) {
            WeaponTrailRenderer.clear(Hand.field_5810);
        }
        WeaponTrailRenderer.expire(VisualClock.tickTime(), (Double)this.x.getValue());
    }

    @Override
    public void prepare(float f, CameraRenderState cameraRenderState) {
    }

    @Override
    public void render(Render3D render3D, boolean bl) {
    }

    @Override
    public boolean glowing() {
        return false;
    }

    @Override
    public void clear() {
        WeaponTrailRenderer.clear();
        this.u = null;
        this.F = null;
        this.R = null;
        this.H = -1;
    }
}


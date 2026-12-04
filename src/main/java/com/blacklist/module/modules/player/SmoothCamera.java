/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.visuals.SmoothingFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.render.Camera
 *  net.minecraft.client.option.Perspective
 */
package com.blacklist.module.modules.player;

import com.blacklist.control.CameraState;
import com.blacklist.loader.CameraSmoothing;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.option.Perspective;

public final class SmoothCamera
extends Module {
    private static SmoothCamera S;
    private final ModeSetting J = this.addSetting(new ModeSetting("Mode", "How the camera follows movement", "Default", "Default", "Smooth"));
    private final BooleanSetting P = this.addSetting(new BooleanSetting("Enable First POV", "Also smooth camera movement in first person", false));
    private final BooleanSetting n = this.addSetting(new BooleanSetting("Reset On Perspective", "Reset smoothing when switching perspective", true));
    private final NumberSetting m = this.Y("Horizontal Factor", "Higher values add more horizontal lag", 0.9);
    private final NumberSetting c = this.Y("Vertical Factor", "Higher values add more vertical lag", 0.93);
    private final NumberSetting B = this.addSetting(new NumberSetting("Smooth Horizontal Speed", "Horizontal follow speed in blocks per second", 2.2, 0.1, 10.0, 0.1));
    private final NumberSetting K = this.addSetting(new NumberSetting("Smooth Vertical Speed", "Higher values make vertical movement catch up faster", 1.4, 0.1, 10.0, 0.1));
    private static final boolean U;
    private static Supplier<CameraSmoothing> O;
    private final CameraSmoothing p = U ? null : new com.blacklist.loader.features.visuals.w();
    private Object L;
    private Object s;
    private Object D;
    private Vec3d N;
    private long H;

    public SmoothCamera() {
        super("SmoothCamera", "Smooths out your camera as you move", Category.PLAYER, -1);
        S = this;
        this.m.visibleWhen(() -> this.J.is("Default"));
        this.c.visibleWhen(() -> this.J.is("Default"));
        this.B.visibleWhen(() -> this.J.is("Smooth"));
        this.K.visibleWhen(() -> this.J.is("Smooth"));
        for (Setting<?> setting : this.getSettings()) {
            setting.onChange(object -> this.C());
        }
    }

    public static SmoothCamera getInstance() {
        return S;
    }

    public static boolean supportsOwner(CameraState.Owner owner) {
        return owner == CameraState.Owner.NONE || owner == CameraState.Owner.AURA || owner == CameraState.Owner.AUTOTRAP || owner == CameraState.Owner.AUTOWEB || owner == CameraState.Owner.AUTOANCHOR || owner == CameraState.Owner.ANTITRAP || owner == CameraState.Owner.MACE || owner == CameraState.Owner.ELYTRAMACE || owner == CameraState.Owner.AUTOCRYSTAL || owner == CameraState.Owner.PEARLCATCH || owner == CameraState.Owner.WINDHOP || owner == CameraState.Owner.RETURN;
    }

    private NumberSetting Y(String string, String string2, double d) {
        return this.addSetting(new NumberSetting(this, string, string2, d, 0.0, 1.0, 0.01){

            @Override
            public String getValueAsString() {
                return String.format(Locale.ROOT, "%.2f", this.getValue());
            }
        });
    }

    public Vec3d sample(Camera camera2, Vec3d vec3d) {
        LivingEntity livingEntity;
        Entity entity;
        MinecraftClient minecraftClient = SmoothCamera.getMc();
        if (!this.isRuntimeActive() || minecraftClient == null || minecraftClient.world == null || minecraftClient.player == null || !minecraftClient.player.isAlive() || camera2.getFocusedEntity() == null || (entity = camera2.getFocusedEntity()) instanceof LivingEntity && (livingEntity = (LivingEntity)entity).isSleeping() || SmoothCamera.mc.gameRenderer.isRenderingPanorama() || !SmoothCamera.supportsOwner(CameraState.owner()) || minecraftClient.options.getPerspective().isFirstPerson() && !((Boolean)this.P.getValue()).booleanValue()) {
            this.C();
            return vec3d;
        }
        long l = System.nanoTime();
        Perspective perspective2 = minecraftClient.options.getPerspective();
        double d = (double)(l - this.H) * 1.0E-9;
        boolean bl = this.L != minecraftClient.world || this.s != camera2.getFocusedEntity() || (Boolean)this.n.getValue() != false && this.D != perspective2 || this.N == null || this.N.squaredDistanceTo(vec3d) > 256.0 || d > 0.25;
        this.L = minecraftClient.world;
        this.s = camera2.getFocusedEntity();
        this.D = perspective2;
        this.N = vec3d;
        this.H = l;
        CameraSmoothing cameraSmoothing = this.K();
        if (cameraSmoothing == null) {
            this.C();
            return vec3d;
        }
        if (bl) {
            cameraSmoothing.clear();
        }
        return cameraSmoothing.advance(vec3d, d, this.J.is("Smooth"), (Double)this.m.getValue(), (Double)this.c.getValue(), (Double)this.B.getValue(), (Double)this.K.getValue());
    }

    private void C() {
        CameraSmoothing cameraSmoothing = this.K();
        if (cameraSmoothing != null) {
            cameraSmoothing.clear();
        }
        this.D = null;
        this.s = null;
        this.L = null;
        this.N = null;
        this.H = 0L;
    }

    @Override
    public void onEnable() {
        this.C();
        BlacklistLog.debug("SmoothCamera", "Position smoothing enabled; mode={}, first POV={}", this.J.getValue(), this.P.getValue());
    }

    @Override
    public void onDisable() {
        this.C();
    }

    private CameraSmoothing K() {
        return U ? (O == null ? null : O.get()) : this.p;
    }

    public static void useStreamedMotion(Supplier<CameraSmoothing> supplier) {
        if (!U) {
            throw new IllegalStateException("The streamed SmoothCamera host requires its bootstrap marker");
        }
        O = Objects.requireNonNull(supplier);
    }

    static {
        U = SmoothCamera.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}


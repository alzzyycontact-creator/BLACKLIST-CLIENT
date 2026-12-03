/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.ShoulderViewFactory
 *  net.minecraft.client.render.entity.state.LivingEntityRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.option.GameOptions
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen
 *  net.minecraft.client.gui.screen.ingame.InventoryScreen
 *  net.minecraft.client.option.Perspective
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.CameraState;
import com.blacklist.loader.ShoulderView;
import com.blacklist.mixin.Ui3DScreenAccessor;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.Freelook;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.Animation;
import com.blacklist.render.GuiWarp;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.network.ClientPlayerEntity;

public final class Ui3D
extends Module {
    private static final boolean Q = Ui3D.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<ShoulderView> D;
    private static Ui3D U;
    private final ModeSetting b = this.addSetting(new ModeSetting("Screens", "Which menus open in 3D", "Inventory", "Inventory", "All Containers"));
    private final ModeSetting d = this.addSetting(new ModeSetting("Side", "Screen side for the menu; the camera moves over the opposite shoulder", "Right", "Right", "Left"));
    private final NumberSetting G = this.addSetting(new NumberSetting("Menu Angle", "Degrees the menu turns toward the center of the view", 14.0, 0.0, 45.0, 1.0));
    private final NumberSetting H = this.addSetting(new NumberSetting("Menu Screen Height", "On-screen menu height, tabs included, as a percent of the screen", 76.0, 30.0, 90.0, 1.0));
    private final NumberSetting v = this.addSetting(new NumberSetting("Camera Distance", "Camera distance behind the player in blocks", 1.1, 0.6, 4.0, 0.1));
    private final NumberSetting g = this.addSetting(new NumberSetting("Camera Offset", "Sideways camera offset in blocks", 0.5, 0.0, 1.5, 0.05));
    private final NumberSetting R = this.addSetting(new NumberSetting("Camera Height", "Camera height relative to the torso in blocks", 0.1, -0.6, 0.6, 0.05));
    private final NumberSetting t = this.addSetting(new NumberSetting("Camera Pitch", "Camera pitch in degrees; positive looks down", 3.0, -15.0, 40.0, 1.0));
    private final NumberSetting C = this.addSetting(new NumberSetting("Transition", "Camera and menu transition in milliseconds", 320.0, 0.0, 800.0, 10.0));
    private final BooleanSetting s = this.addSetting(new BooleanSetting("Dim Background", "Keep the vanilla darkened backdrop behind the menu", false));
    private final BooleanSetting z = this.addSetting(new BooleanSetting("Show HUD", "Keep the hotbar and HUD visible while a 3D menu is open", true));
    private final ModeSetting F = this.addSetting(new ModeSetting("Player Facing", "Where your player turns while a 3D menu is open: its own way, around to look at you, or by Player Turn. Only you see it", "Forward", "Forward", "Camera", "Custom"));
    private final NumberSetting j = this.addSetting(new NumberSetting("Player Turn", "Degrees your player turns from its own facing; 180 faces the camera", 180.0, -180.0, 180.0, 5.0));
    private final Animation u = new Animation(0.0);
    private Perspective K;
    private final ShoulderView B = Q ? null : new com.blacklist.loader.features.render.rh();

    public Ui3D() {
        super("3D UI", "Over the shoulder third person with your inventory floating next to you in 3D", Category.RENDER, -1);
        U = this;
        this.j.visibleWhen(() -> this.F.is("Custom"));
    }

    public static Ui3D getInstance() {
        return U;
    }

    private boolean q() {
        MinecraftClient minecraftClient = Ui3D.getMc();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        return this.isRuntimeActive() && clientPlayerEntity != null && minecraftClient.world != null && clientPlayerEntity.isAlive() && !clientPlayerEntity.isSleeping() && this.a() != null && !clientPlayerEntity.isSpectator() && !CameraState.free() && !Freelook.isActiveCamera();
    }

    public boolean qualifies(Screen screen2) {
        if (!(screen2 instanceof HandledScreen) || !this.q()) {
            return false;
        }
        return this.b.is("All Containers") || screen2 instanceof InventoryScreen || screen2 instanceof CreativeInventoryScreen;
    }

    private double O() {
        boolean bl = this.qualifies(Ui3D.getMc().currentScreen);
        double d = this.u.to(bl ? 1.0 : 0.0, ((Double)this.C.getValue()).intValue(), Animation.Ease.CUBIC_OUT);
        return Math.clamp(d, 0.0, 1.0);
    }

    public static void updatePerspective() {
        Ui3D ui3D = U;
        if (ui3D != null) {
            ui3D.J();
        }
    }

    private void J() {
        if (!this.q()) {
            this.g("view unavailable");
            this.u.reset(0.0);
            return;
        }
        double d = this.O();
        if (d <= 0.001 && !this.qualifies(Ui3D.getMc().currentScreen)) {
            this.g("closed");
            return;
        }
        GameOptions gameOptions = Ui3D.getMc().options;
        if (this.K == null) {
            this.K = gameOptions.getPerspective();
            BlacklistLog.debug("Camera", "3D UI view engaged from {}", this.K);
        } else if (gameOptions.getPerspective() != Perspective.THIRD_PERSON_BACK) {
            BlacklistLog.debug("Camera", "3D UI view yielded to perspective {}", gameOptions.getPerspective());
            this.K = null;
            this.u.reset(0.0);
            return;
        }
        if (gameOptions.getPerspective() != Perspective.THIRD_PERSON_BACK) {
            gameOptions.setPerspective(Perspective.THIRD_PERSON_BACK);
        }
    }

    private void g(String string) {
        if (this.K == null) {
            return;
        }
        GameOptions gameOptions = Ui3D.getMc().options;
        if (gameOptions.getPerspective() == Perspective.THIRD_PERSON_BACK) {
            gameOptions.setPerspective(this.K);
        }
        BlacklistLog.debug("Camera", "3D UI view released ({}), perspective {}", string, gameOptions.getPerspective());
        this.K = null;
    }

    public Pose cameraPose(Vec3d vec3d, float f, float f2, Entity entity, float f3, float f4) {
        if (this.K == null || entity == null) {
            return null;
        }
        ShoulderView shoulderView = this.a();
        if (shoulderView == null) {
            return null;
        }
        double d = this.O();
        if (d <= 0.001) {
            return null;
        }
        Vec3d vec3d2 = this.K.isFirstPerson() ? entity.getLerpedPos(f3).add(0.0, (double)f4, 0.0) : vec3d;
        return shoulderView.cameraPose(vec3d2, f, f2, entity, f3, (float)d, (Double)this.v.getValue(), (Double)this.g.getValue(), (Double)this.R.getValue(), ((Double)this.t.getValue()).floatValue(), this.d.is("Right"));
    }

    private ShoulderView.Facing F(ShoulderView shoulderView, Entity entity, float f) {
        if (this.K == null || this.F.is("Forward") || entity == null || entity != Ui3D.getMc().player) {
            return null;
        }
        float f2 = (float)this.O();
        if ((double)f2 <= 0.001) {
            return null;
        }
        if (this.F.is("Custom")) {
            return new ShoulderView.Facing(entity.getYaw(f) + ((Double)this.j.getValue()).floatValue(), Float.NaN, f2);
        }
        Vec3d vec3d = Ui3D.getMc().gameRenderer.getCamera().getCameraPos();
        Vec3d vec3d2 = entity.getCameraPosVec(f);
        return shoulderView.lookAt(vec3d2, vec3d, f2);
    }

    public static void face(Entity entity, LivingEntityRenderState livingEntityRenderState, float f) {
        ShoulderView.Facing facing;
        Ui3D ui3D = U;
        ShoulderView shoulderView = ui3D == null ? null : ui3D.a();
        ShoulderView.Facing facing2 = facing = shoulderView == null ? null : ui3D.F(shoulderView, entity, f);
        if (facing != null) {
            shoulderView.face(facing, livingEntityRenderState);
        }
    }

    public static float bodyYaw(Entity entity, float f, float f2) {
        Ui3D ui3D = U;
        ShoulderView shoulderView = ui3D == null ? null : ui3D.a();
        ShoulderView.Facing facing = shoulderView == null ? null : ui3D.F(shoulderView, entity, f2);
        return facing == null ? f : shoulderView.bodyYaw(facing, f);
    }

    public static GuiWarp.Frame frame(Screen screen2) {
        Ui3D ui3D = U;
        GuiWarp.Frame frame = ui3D == null ? null : ui3D.T(screen2);
        GuiWarp.extracted(screen2, frame);
        return frame;
    }

    private GuiWarp.Frame T(Screen screen2) {
        if (this.K == null || !this.qualifies(screen2)) {
            return null;
        }
        ShoulderView shoulderView = this.a();
        if (shoulderView == null) {
            return null;
        }
        double d = this.O();
        if (d <= 0.001) {
            return null;
        }
        double[] dArray = GuiWarp.content(screen2);
        if (dArray == null) {
            Ui3DScreenAccessor ui3DScreenAccessor = (Ui3DScreenAccessor)screen2;
            dArray = new double[]{ui3DScreenAccessor.blacklistLeftPos(), ui3DScreenAccessor.blacklistTopPos(), ui3DScreenAccessor.blacklistLeftPos() + ui3DScreenAccessor.blacklistImageWidth(), ui3DScreenAccessor.blacklistTopPos() + ui3DScreenAccessor.blacklistImageHeight()};
        }
        return shoulderView.layout(screen2, dArray, d, this.d.is("Right"), (Double)this.G.getValue(), (Double)this.H.getValue());
    }

    public static void backdrop(DrawContext drawContext, int n, int n2) {
        float f;
        Ui3D ui3D = U;
        if (ui3D == null) {
            return;
        }
        float f2 = f = (Boolean)ui3D.s.getValue() != false ? 1.0f : (float)(1.0 - ui3D.O());
        if (f <= 0.01f) {
            return;
        }
        drawContext.fillGradient(0, 0, n, n2, Ui3D.Z(-1072689136, f), Ui3D.Z(-804253680, f));
    }

    private static int Z(int n, float f) {
        return Math.round((float)(n >>> 24) * f) << 24 | n & 0xFFFFFF;
    }

    public static boolean hidesHud() {
        Ui3D ui3D = U;
        return ui3D != null && (Boolean)ui3D.z.getValue() == false && ui3D.K != null && ui3D.qualifies(Ui3D.getMc().currentScreen);
    }

    @Override
    public void onEnable() {
        BlacklistLog.debug("Camera", "3D UI active: screens={}, side={}, player facing={}{}", this.b.getValue(), this.d.getValue(), this.F.getValue(), this.F.is("Custom") ? " " + ((Double)this.j.getValue()).intValue() + " degrees" : "");
    }

    @Override
    public void onDisable() {
        this.g("module inactive");
        this.u.reset(0.0);
        GuiWarp.extracted(null, null);
    }

    private ShoulderView a() {
        return Q ? (D == null ? null : D.get()) : this.B;
    }

    public static void useStreamedView(Supplier<ShoulderView> supplier) {
        if (!Q) {
            throw new IllegalStateException("The streamed 3D UI host requires its bootstrap marker");
        }
        D = Objects.requireNonNull(supplier);
    }

    public record Pose(double x, double y, double z, float yaw, float pitch) {
    }
}


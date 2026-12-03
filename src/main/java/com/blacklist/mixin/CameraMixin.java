/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.world.World
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.render.Camera
 *  net.minecraft.entity.attribute.EntityAttributes
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.gen.Invoker
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import com.blacklist.loader.FreelookOrbit;
import com.blacklist.module.modules.player.SmoothCamera;
import com.blacklist.module.modules.render.Freelook;
import com.blacklist.module.modules.render.GuiAnimation;
import com.blacklist.module.modules.render.Removals;
import com.blacklist.module.modules.render.Ui3D;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.attribute.EntityAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Camera.class})
public abstract class CameraMixin
implements FreelookOrbit.Camera {
    @Unique
    private float l = 4.0f;
    @Shadow
    private float cameraY;
    @Shadow
    private float lastCameraY;

    @Shadow
    protected abstract void setRotation(float var1, float var2);

    @Shadow
    protected abstract void moveBy(float var1, float var2, float var3);

    @Invoker(value="clipToSpace")
    protected abstract float invokeGetMaxZoom(float var1);

    @Shadow
    protected abstract void setPos(double var1, double var3, double var5);

    @Override
    public void orbitRotate(float f, float f2) {
        this.setRotation(f, f2);
    }

    @Override
    public void orbitPlace(double d, double d2, double d3) {
        this.setPos(d, d2, d3);
    }

    @Override
    public void orbitMove(float f, float f2, float f3) {
        this.moveBy(f, f2, f3);
    }

    @Inject(method={"update"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/Camera;setPos(DDD)V", shift=At.Shift.AFTER), @At(value="INVOKE", target="Lnet/minecraft/client/render/Camera;setPos(Lnet/minecraft/util/math/Vec3d;)V", shift=At.Shift.AFTER)})
    private void blacklistSmoothCameraPivot(CallbackInfo callbackInfo) {
        if (CameraState.independentView()) {
            return;
        }
        SmoothCamera smoothCamera = SmoothCamera.getInstance();
        if (smoothCamera == null) {
            return;
        }
        Camera camera = (Camera)(Object)this;
        Vec3d vec3d = smoothCamera.sample(camera, camera.getCameraPos());
        this.setPos(vec3d.x, vec3d.y, vec3d.z);
    }

    @ModifyArg(method={"update"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/Camera;clipToSpace(F)F")}, index=0)
    private float blacklistPerspectiveDistance(float f) {
        this.l = f;
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        return guiAnimation != null && guiAnimation.perspective() ? f * guiAnimation.perspectiveProgress(true) : f;
    }

    @Inject(method={"update"}, at={@At(value="TAIL")})
    private void blacklistFirstPersonTransition(CallbackInfo callbackInfo) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        if (guiAnimation == null || !guiAnimation.perspective() || !minecraftClient.options.getPerspective().isFirstPerson() || minecraftClient.player == null || minecraftClient.player.isSleeping()) {
            return;
        }
        float f = guiAnimation.perspectiveProgress(false);
        if (f > 0.001f) {
            this.moveBy(-this.invokeGetMaxZoom(this.l * f), 0.0f, 0.0f);
        }
    }

    @Inject(method={"update"}, at={@At(value="TAIL")})
    private void onCameraUpdate(World world, Entity entity, boolean bl, boolean bl2, float f, CallbackInfo callbackInfo) {
        Entity entity2 = ((Camera)(Object)this).getFocusedEntity();
        if (CameraState.free()) {
            Vec3d vec3d = CameraState.position(((Camera)(Object)this).getLastTickProgress());
            this.setRotation(CameraState.yaw(), CameraState.pitch());
            this.setPos(vec3d.x, vec3d.y, vec3d.z);
            return;
        }
        if (CameraState.independentView() && entity2 != null) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            float f2 = CameraState.yaw();
            float f3 = CameraState.pitch();
            this.setRotation(f2, f3);
            Vec3d vec3d2 = entity2.getLerpedPos(f).add(0.0, (double)entity2.getStandingEyeHeight(), 0.0);
            SmoothCamera smoothCamera = SmoothCamera.getInstance();
            if (smoothCamera != null) {
                vec3d2 = smoothCamera.sample((Camera)(Object)this, vec3d2);
            }
            this.setPos(vec3d2.x, vec3d2.y, vec3d2.z);
            if (!minecraftClient.options.getPerspective().isFirstPerson()) {
                float f4 = 4.0f;
                float f5 = 1.0f;
                if (entity2 instanceof LivingEntity) {
                    LivingEntity livingEntity = (LivingEntity)entity2;
                    f4 = (float)livingEntity.getAttributeValue(EntityAttributes.CAMERA_DISTANCE);
                    f5 = livingEntity.getScale();
                }
                this.moveBy(-this.invokeGetMaxZoom(f4 * f5), 0.0f, 0.0f);
            }
            return;
        }
        if (!Freelook.isActiveCamera() || entity2 == null) {
            return;
        }
        float f6 = Freelook.getCamYaw();
        float f7 = Freelook.getCamPitch();
        float f8 = Freelook.getCamDist();
        float f9 = ((Camera)(Object)this).getLastTickProgress();
        Vec3d vec3d3 = entity2.getLerpedPos(f9);
        double d = vec3d3.y + (double)entity2.getStandingEyeHeight();
        this.setRotation(f6, f7);
        this.setPos(vec3d3.x, d, vec3d3.z);
        this.moveBy(-f8, 0.0f, 0.0f);
    }

    @Inject(method={"update"}, at={@At(value="HEAD")})
    private void blacklist3dUiPerspective(CallbackInfo callbackInfo) {
        Ui3D.updatePerspective();
    }

    @Inject(method={"update"}, at={@At(value="TAIL")})
    private void blacklist3dUiCamera(CallbackInfo callbackInfo) {
        Ui3D ui3D = Ui3D.getInstance();
        if (ui3D == null) {
            return;
        }
        Camera camera = (Camera)(Object)this;
        float f = camera.getLastTickProgress();
        Ui3D.Pose pose = ui3D.cameraPose(camera.getCameraPos(), camera.getYaw(), camera.getPitch(), camera.getFocusedEntity(), f, MathHelper.lerp((float)f, (float)this.lastCameraY, (float)this.cameraY));
        if (pose == null) {
            return;
        }
        this.setRotation(pose.yaw(), pose.pitch());
        this.setPos(pose.x(), pose.y(), pose.z());
    }

    @Inject(method={"clipToSpace"}, at={@At(value="HEAD")}, cancellable=true)
    private void removalsClip(float f, CallbackInfoReturnable<Float> callbackInfoReturnable) {
        if (Removals.removes("clip")) {
            callbackInfoReturnable.setReturnValue(Float.valueOf(f));
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.client.render.DrawStyle
 *  net.minecraft.world.debug.gizmo.GizmoDrawing
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat;

import com.blacklist.module.modules.combat.Mace;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.Theme;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerEntity;

public final class MaceIndicator {
    private static final int q = 64;
    private static final float i = 3.5f;
    private static final double P = 0.06;
    private static final double o = 0.07;
    private static final double E = 1.8;
    private static Object G;
    private static long U;
    private static double u;
    private static double r;

    public static void init() {
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(MaceIndicator::g);
    }

    private static void g(WorldRenderContext worldRenderContext) {
        Mace mace = Mace.getInstance();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (mace == null || !mace.isRuntimeActive() || minecraftClient.player == null || minecraftClient.world == null || minecraftClient.currentScreen != null || minecraftClient.options.hudHidden) {
            return;
        }
        float f = minecraftClient.getRenderTickCounter().getTickProgress(false);
        MaceIndicator.R(mace, minecraftClient, f);
        MaceIndicator.L(mace, minecraftClient.player, f);
    }

    private static void R(Mace mace, MinecraftClient minecraftClient, float f) {
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        long l = minecraftClient.world.getTime();
        if (G != minecraftClient.world || U != l) {
            G = minecraftClient.world;
            U = l;
            u = mace.ringRange(clientPlayerEntity);
            r = u > 0.0 ? MaceIndicator.O(minecraftClient, clientPlayerEntity, u) : Double.NaN;
        }
        MaceIndicator.w(clientPlayerEntity, u, r, f);
    }

    private static void w(ClientPlayerEntity clientPlayerEntity, double d, double d2, float f) {
        Mace mace = Mace.getInstance();
        if (d <= 0.0 || Double.isNaN(d2) || mace == null) {
            return;
        }
        Vec3d vec3d = clientPlayerEntity.getLerpedPos(f);
        double d3 = mace.ringRadius(d, vec3d.y + (double)clientPlayerEntity.getStandingEyeHeight(), d2);
        if (d3 <= 0.0) {
            return;
        }
        Vec3d vec3d2 = new Vec3d(vec3d.x, d2 + 0.06, vec3d.z);
        int n = ColorUtil.mix(Theme.accent, -1, 0.3) | 0xFF000000;
        for (int i = 0; i < 64; ++i) {
            GizmoDrawing.line((Vec3d)MaceIndicator.x(vec3d2, i, d3), (Vec3d)MaceIndicator.x(vec3d2, i + 1, d3), (int)n, (float)3.5f);
        }
    }

    private static double O(MinecraftClient minecraftClient, ClientPlayerEntity clientPlayerEntity, double d) {
        Vec3d vec3d;
        Vec3d vec3d2 = clientPlayerEntity.getEntityPos().add(0.0, 0.05, 0.0);
        BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d2, vec3d = clientPlayerEntity.getEyePos().subtract(0.0, 1.8 + d, 0.0), RaycastContext$ShapeType.field_17558, RaycastContext$FluidHandling.field_1348, (Entity)clientPlayerEntity));
        return blockHitResult.getType() == HitResult$Type.field_1332 ? blockHitResult.getPos().y : Double.NaN;
    }

    private static void L(Mace mace, ClientPlayerEntity clientPlayerEntity, float f) {
        LivingEntity livingEntity = mace.markedTarget();
        if (livingEntity != null) {
            MaceIndicator.r(clientPlayerEntity, livingEntity, f);
        }
    }

    private static void r(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity, float f) {
        Box box = livingEntity.getBoundingBox().offset(livingEntity.getLerpedPos(f).subtract(livingEntity.getEntityPos()));
        Vec3d vec3d = clientPlayerEntity.getCameraPosVec(f);
        Vec3d vec3d2 = clientPlayerEntity.getRotationVec(f);
        Vec3d vec3d3 = vec3d.add(vec3d2.multiply(vec3d.distanceTo(box.getCenter()) + box.getAverageSideLength()));
        Optional optional = box.expand((double)livingEntity.getTargetingMargin()).raycast(vec3d, vec3d3);
        int n = (optional.isPresent() ? ColorUtil.mix(Theme.accent, -8327246, 0.35) : ColorUtil.mix(Theme.accent, -12672, 0.5)) | 0xFF000000;
        GizmoDrawing.box((Box)box, (DrawStyle)DrawStyle.stroked((int)n, (float)2.0f)).ignoreOcclusion();
        Vec3d vec3d4 = optional.orElseGet(() -> MaceIndicator.J(vec3d, vec3d2, box.getCenter()));
        GizmoDrawing.box((Box)new Box(vec3d4, vec3d4).expand(0.07), (DrawStyle)DrawStyle.filled((int)n)).ignoreOcclusion();
    }

    private static Vec3d J(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3) {
        return vec3d.add(vec3d2.multiply(Math.max(0.0, vec3d3.subtract(vec3d).dotProduct(vec3d2))));
    }

    private static Vec3d x(Vec3d vec3d, int n, double d) {
        double d2 = Math.PI * 2 * (double)n / 64.0;
        return vec3d.add(Math.cos(d2) * d, 0.0, Math.sin(d2) * d);
    }

    private MaceIndicator() {
    }

    static {
        U = Long.MIN_VALUE;
        r = Double.NaN;
    }
}


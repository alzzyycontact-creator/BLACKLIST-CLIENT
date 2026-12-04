/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.world.debug.gizmo.VisibilityConfigurable
 *  net.minecraft.world.debug.gizmo.GizmoDrawing
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.world.BlockView
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.block.ShapeContext
 */
package com.blacklist.module.modules.combat.aura;

import com.blacklist.control.HitZoneGeometry;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.Render3D;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.world.debug.gizmo.VisibilityConfigurable;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.ShapeContext;

public final class AuraIndicator {
    private static Object g;
    private static int P;
    private static long y;
    private static Box H;
    private static double G;
    private static double O;
    private static boolean q;
    private static HitZoneGeometry.Mesh n;
    private static int I;
    private static Vec3d X;
    private static final double u = 0.25;
    private static double V;

    public static void init() {
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(AuraIndicator::S);
    }

    private static void S(WorldRenderContext worldRenderContext) {
        Aura aura = Aura.getInstance();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (aura == null || !aura.isOperational() || minecraftClient.player == null || minecraftClient.currentScreen != null || minecraftClient.options.hudHidden) {
            return;
        }
        float f = minecraftClient.getRenderTickCounter().getTickProgress(false);
        if (aura.showFovCone()) {
            double d = AuraIndicator.radius(aura.indicatorRange(), VisualClock.delta());
            int n = AuraIndicator.coneColor(aura.getRange() - d);
            Vec3d vec3d = minecraftClient.player.getLerpedPos(f).add(0.0, 0.12, 0.0);
            double d2 = (double)minecraftClient.player.getYaw() - aura.getFov() / 2.0;
            int n2 = Math.max(8, (int)Math.ceil(aura.getFov() / 6.0));
            for (int i = 0; i < n2; ++i) {
                AuraIndicator.N(aura, AuraIndicator.J(vec3d, d2 + aura.getFov() * (double)i / (double)n2, d), AuraIndicator.J(vec3d, d2 + aura.getFov() * (double)(i + 1) / (double)n2, d), n, aura.indicatorWidth());
            }
            if (aura.getFov() < 360.0) {
                AuraIndicator.N(aura, vec3d, AuraIndicator.J(vec3d, d2, d), n, aura.indicatorWidth());
                AuraIndicator.N(aura, vec3d, AuraIndicator.J(vec3d, d2 + aura.getFov(), d), n, aura.indicatorWidth());
            }
        } else {
            V = Double.NaN;
        }
    }

    public static double radius(double d, double d2) {
        if (!Double.isFinite(d)) {
            V = Double.NaN;
            return Double.NaN;
        }
        if (!Double.isFinite(V) || d <= V) {
            V = d;
            return V;
        }
        double d3 = 1.0 - Math.exp(-Math.max(0.0, d2) * 12.0);
        V = Math.min(d, V + (d - V) * d3);
        return V;
    }

    public static int coneColor(double d) {
        int n = ColorUtil.mix(Theme.accent, -1, 0.3);
        if (d <= 0.005) {
            return n;
        }
        double d2 = 0.35 + 0.65 * Math.clamp(d / 0.25, 0.0, 1.0);
        return ColorUtil.mix(n, -19641, d2);
    }

    public static void prepare() {
        Aura aura = Aura.getInstance();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (aura == null || !aura.showHitZone() || minecraftClient.world == null || minecraftClient.player == null || minecraftClient.currentScreen != null || minecraftClient.options.hudHidden) {
            n = null;
            g = null;
            I = 0;
            return;
        }
        AuraIndicator.i(aura, minecraftClient);
        String string = aura.zoneStatus();
        int n = string.equals("Valid attack ray") ? ColorUtil.mix(Theme.accent, -8327246, 0.35) : (string.equals("Outside reach") ? ColorUtil.mix(Theme.accent, -1277295, 0.55) : ColorUtil.mix(Theme.accent, -12672, 0.5));
        I = I == 0 ? n : ColorUtil.mix(I, n, 1.0 - Math.exp(-VisualClock.delta() * 9.0));
    }

    private static void i(Aura aura, MinecraftClient minecraftClient) {
        LivingEntity livingEntity = aura.getTarget();
        Box box2d = livingEntity.getBoundingBox();
        double d = aura.indicatorRange();
        double d4 = minecraftClient.player.getStandingEyeHeight();
        long l2d = minecraftClient.world.getTime();
        if (n == null || g != minecraftClient.world || P != livingEntity.getId() || y != l2d || !box2d.equals((Object)H) || G != d || O != d4 || q != aura.zoneFill()) {
            HashMap<Long, List<Box>> hashMap = new HashMap<>();
            double d5 = livingEntity.getY();
            ShapeContext shapeContext = ShapeContext.of((Entity)minecraftClient.player);
            HitZoneGeometry.Sampler sampler = (d2, d3) -> {
                int n = (int)Math.floor(d2);
                int n2 = (int)Math.floor(d3);
                long l2 = BlockPos.asLong((int)n, (int)0, (int)n2);
                List<Box> list = hashMap.computeIfAbsent(l2, key -> {
                    ArrayList<Box> arrayList = new ArrayList<Box>();
                    int n3 = (int)Math.floor(d5 - 2.5);
                    while ((double)n3 <= Math.ceil(d5 + 3.1)) {
                        BlockPos blockPos = new BlockPos(n, n3, n2);
                        if (minecraftClient.world.isChunkLoaded(blockPos)) {
                            for (Box shapeBox : minecraftClient.world.getBlockState(blockPos).getCollisionShape((BlockView)minecraftClient.world, blockPos, shapeContext).getBoundingBoxes()) {
                                arrayList.add(shapeBox.offset((double)n, (double)n3, (double)n2));
                            }
                        }
                        ++n3;
                    }
                    return arrayList;
                });
                return HitZoneGeometry.surface(list, d2, d3, d5);
            };
            n = HitZoneGeometry.build(box2d, d, d4, sampler, aura.zoneFill());
            if (g != minecraftClient.world || P != livingEntity.getId()) {
                I = 0;
            }
            g = minecraftClient.world;
            P = livingEntity.getId();
            y = l2d;
            H = box2d;
            G = d;
            O = d4;
            q = aura.zoneFill();
        }
        X = box2d.getCenter();
    }

    public static boolean glowing() {
        Aura aura = Aura.getInstance();
        return n != null && !n.outline().isEmpty() && aura != null && aura.zoneBloom();
    }

    public static void renderZone(Render3D render3D, boolean bl) {
        Aura aura = Aura.getInstance();
        if (n == null || aura == null || bl && !aura.zoneBloom()) {
            return;
        }
        double d = aura.zoneOpacity() * (bl ? 0.65 : 1.0);
        double d2 = (double)aura.zoneWidth() * 0.035;
        double d3 = aura.zoneMotion() ? VisualClock.time() : 0.0;
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        for (HitZoneGeometry.Line line : n.outline()) {
            Vec3d object = line.from();
            Vec3d vec3d = line.to();
            int n = AuraIndicator.b(object, d3, d, aura.zoneMotion());
            int n2 = AuraIndicator.b(vec3d, d3, d, aura.zoneMotion());
            render3D.layeredRibbon(object.x, object.y, object.z, vec3d.x, vec3d.y, vec3d.z, d2, d2, n, n2);
        }
        if (aura.zoneMotion()) {
            for (int i = 0; i < 3; ++i) {
                double d4 = d3 * 0.55 + (double)i * Math.PI * 2.0 / 3.0;
                double d5 = Math.cos(d4);
                double d6 = Math.sin(d4);
                double d7 = Double.POSITIVE_INFINITY;
                Vec3d vec3d2 = null;
                for (HitZoneGeometry.Line line : n.outline()) {
                    double d8;
                    Vec3d vec3d3 = line.from();
                    Vec3d vec3d4 = line.to();
                    double d9 = vec3d3.x - AuraIndicator.X.x;
                    double d10 = vec3d3.z - AuraIndicator.X.z;
                    double d11 = vec3d4.x - vec3d3.x;
                    double d12 = vec3d4.z - vec3d3.z;
                    double d13 = d11 * d6 - d12 * d5;
                    double d14 = Math.abs(d13) < 1.0E-8 ? 0.5 : Math.clamp((d10 * d5 - d9 * d6) / d13, 0.0, 1.0);
                    Vec3d vec3d5 = vec3d3.lerp(vec3d4, d14);
                    double d15 = vec3d5.x - AuraIndicator.X.x;
                    double d16 = vec3d5.z - AuraIndicator.X.z;
                    if (d15 * d5 + d16 * d6 <= 0.0 || !((d8 = Math.abs(d15 * d6 - d16 * d5)) < d7)) continue;
                    d7 = d8;
                    vec3d2 = vec3d5;
                }
                if (vec3d2 == null || !(d7 < 0.08)) continue;
                int n = ColorUtil.fade(ColorUtil.mix(I, -1, 0.65), d);
                render3D.particle(vec3d2.x, vec3d2.y + 0.018, vec3d2.z, d2 * 1.6, d3 * 0.6, ColorUtil.fade(n, 0.45), ParticleEngine.Style.Glow, 0.0, 0.0, 0.0);
                render3D.sprite(vec3d2.x, vec3d2.y + 0.018, vec3d2.z, d2 * 0.6, d3 * 0.6, n);
            }
        }
        render3D.blend(ParticleEmitter.Blend.ALPHA);
        if (!bl) {
            int n = ColorUtil.fade(I, d * 0.065);
            for (HitZoneGeometry.Triangle triangle : AuraIndicator.n.fill()) {
                AuraIndicator.w(render3D, triangle.a(), n);
                AuraIndicator.w(render3D, triangle.b(), n);
                AuraIndicator.w(render3D, triangle.c(), n);
                AuraIndicator.w(render3D, triangle.c(), n);
            }
        }
    }

    private static void w(Render3D render3D, Vec3d vec3d, int n) {
        render3D.vertex(vec3d.x, vec3d.y, vec3d.z, n);
    }

    private static int b(Vec3d vec3d, double d, double d2, boolean bl) {
        double d3 = Math.atan2(vec3d.z - AuraIndicator.X.z, vec3d.x - AuraIndicator.X.x);
        double d4 = bl ? Math.pow(0.5 + 0.5 * Math.cos(d3 * 3.0 - d * 1.65), 12.0) : 0.0;
        return ColorUtil.fade(ColorUtil.mix(I, -1, 0.15 + d4 * 0.55), d2 * (0.65 + d4 * 0.35));
    }

    private static void N(Aura aura, Vec3d vec3d, Vec3d vec3d2, int n, float f) {
        VisibilityConfigurable visibilityConfigurable = GizmoDrawing.line((Vec3d)vec3d, (Vec3d)vec3d2, (int)(n | 0xFF000000), (float)f);
        if (aura.visibleLines()) {
            visibilityConfigurable.ignoreOcclusion();
        }
    }

    private static Vec3d J(Vec3d vec3d, double d, double d2) {
        double d3 = Math.toRadians(d);
        return vec3d.add(-Math.sin(d3) * d2, 0.0, Math.cos(d3) * d2);
    }

    private AuraIndicator() {
    }

    static {
        y = Long.MIN_VALUE;
        V = Double.NaN;
    }
}


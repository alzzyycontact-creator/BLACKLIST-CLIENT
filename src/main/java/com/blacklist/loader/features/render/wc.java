/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.EntityHighlight
 *  com.blacklist.loader.EntityHighlight$Settings
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.EspStyle
 *  com.blacklist.render.FontManager
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.ProjectedBox
 *  com.blacklist.render.ProjectedBox$Area
 *  com.blacklist.render.ProjectedBox$Label
 *  com.blacklist.render.ProjectedBox$Segment
 *  com.blacklist.render.Render2D
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.RenderServices
 *  com.blacklist.util.EntityHealth
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.EntityHighlight;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import com.blacklist.render.FontManager;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ProjectedBox;
import com.blacklist.render.Render2D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.RenderServices;
import com.blacklist.util.EntityHealth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class wc
implements EntityHighlight {
    private static final int S = -670364656;
    private final Set<Integer> a = new HashSet<Integer>();
    private final Map<Integer, Boolean> W = new HashMap<Integer, Boolean>();
    private final Set<Integer> g = new HashSet<Integer>();
    private final Set<Integer> N = new HashSet<Integer>();
    private boolean J = true;

    public void clear() {
        this.a.clear();
        this.W.clear();
        this.g.clear();
        this.N.clear();
        this.J = true;
    }

    public void tick(EntityHighlight.Settings settings, boolean bl) {
        this.W.clear();
        if (!bl) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.a.clear();
        if (settings.mode().is("Outline")) {
            for (Object object : EspStyle.nearest(minecraftClient.world.getEntities(), (Entity)minecraftClient.player, (double)((Double)settings.range().getValue()), (int)((Double)settings.limit().getValue()).intValue(), entity -> wc.t(settings, entity))) {
                this.a.add(((Entity)object).getId());
            }
        }
        if (!((Boolean)settings.notifications().getValue()).booleanValue()) {
            this.g.clear();
            this.N.clear();
            this.J = true;
            return;
        }
        HashSet hashSet = new HashSet();
        for (Entity entity2 : minecraftClient.world.getEntities()) {
            boolean bl2;
            double d2;
            PlayerEntity playerEntity;
            if (entity2 == minecraftClient.player || !(entity2 instanceof PlayerEntity) || !(playerEntity = (PlayerEntity)entity2).isAlive() || (d2 = (double)minecraftClient.player.distanceTo(entity2)) > (Double)settings.range().getValue()) continue;
            hashSet.add(entity2.getId());
            boolean bl3 = !this.g.contains(entity2.getId());
            boolean bl4 = bl2 = !this.N.contains(entity2.getId());
            if ((bl3 || bl2) && !this.J) {
                this.g.add(entity2.getId());
                String string = playerEntity.getName().getString();
                int n2 = (int)EntityHealth.current((LivingEntity)playerEntity);
                String string2 = String.format("%.0fm", d2);
                RenderServices.espPlayerDetected((String)(string + " - " + n2 + "HP - " + string2));
                continue;
            }
            this.g.add(entity2.getId());
        }
        this.g.retainAll(hashSet);
        this.N.clear();
        this.N.addAll(hashSet);
        this.J = false;
    }

    private static boolean t(EntityHighlight.Settings settings, Entity entity) {
        return entity instanceof LivingEntity && (entity instanceof PlayerEntity ? (Boolean)settings.players().getValue() != false : (entity instanceof Monster ? (Boolean)settings.mobs().getValue() != false : entity instanceof AnimalEntity && (Boolean)settings.animals().getValue() != false));
    }

    public boolean outlining() {
        return !this.a.isEmpty();
    }

    public int outlineColor(EntityHighlight.Settings settings, LivingEntity livingEntity) {
        if (!wc.t(settings, livingEntity) || !this.a.contains(livingEntity.getId())) {
            return 0;
        }
        double d2 = MinecraftClient.getInstance().player.distanceTo(livingEntity);
        if (d2 >= (Double)settings.range().getValue()) {
            return 0;
        }
        return wc.L(settings, livingEntity, d2);
    }

    private static int L(EntityHighlight.Settings settings, LivingEntity livingEntity, double d2) {
        int n2 = livingEntity instanceof PlayerEntity ? -4221441 : (livingEntity instanceof Monster ? -943189 : -7677757);
        return settings.style().color(n2, d2, ((Double)settings.range().getValue()).doubleValue(), EspStyle.health((LivingEntity)livingEntity), livingEntity.getId());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void renderBoxes(EntityHighlight.Settings settings) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        float f2 = minecraftClient.getRenderTickCounter().getTickProgress(false);
        long l5 = RenderProfiler.begin();
        try {
            for (Entity entity2 : EspStyle.nearest(minecraftClient.world.getEntities(), (Entity)minecraftClient.player, (double)((Double)settings.range().getValue()), (int)((Double)settings.limit().getValue()).intValue(), entity -> wc.t(settings, entity))) {
                int n2 = wc.L(settings, (LivingEntity)entity2, minecraftClient.player.distanceTo(entity2));
                Box box2 = EspStyle.interpolated((Entity)entity2, (float)f2);
                settings.style().box(box2, "Box", n2);
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"ESP", (String)"Entity overlay failed", (Throwable)runtimeException);
        }
        finally {
            RenderProfiler.end((String)"ESP", (long)l5);
        }
    }

    public void renderScreen(EntityHighlight.Settings settings, DrawContext drawContext, float f2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        EspStyle espStyle = settings.style();
        ModeSetting modeSetting = settings.mode();
        Camera camera = minecraftClient.gameRenderer.getCamera();
        Matrix4f matrix4f = EspStyle.liveViewProjection((Matrix4f)new Matrix4f());
        int n3 = minecraftClient.getWindow().getScaledWidth();
        int n4 = minecraftClient.getWindow().getScaledHeight();
        float f3 = 1.0f / (float)Math.max(1, minecraftClient.getWindow().getScaleFactor());
        boolean bl = false;
        float f4 = wc.d(espStyle.width(), f3);
        float f5 = wc.d(0.5f, f3);
        List list = EspStyle.nearest(minecraftClient.world.getEntities(), (Entity)minecraftClient.player, (double)((Double)settings.range().getValue()), (int)((Double)settings.limit().getValue()).intValue(), entity -> wc.t(settings, entity));
        for (int i2 = list.size() - 1; i2 >= 0; --i2) {
            LivingEntity livingEntity;
            int n5;
            ProjectedBox.Area area;
            Entity entity2 = (Entity)list.get(i2);
            if (!espStyle.throughWalls() && !this.W.computeIfAbsent(entity2.getId(), n2 -> minecraftClient.player.canSee(entity2)).booleanValue() || (area = ProjectedBox.area((Box)EspStyle.interpolated((Entity)entity2, (float)f2), (Vec3d)camera.getCameraPos(), (Matrix4f)matrix4f, (int)n3, (int)n4, (boolean)bl)) == null) continue;
            float f6 = wc.V(area.left(), f3);
            float f7 = wc.V(area.top(), f3);
            float f8 = wc.V(area.right(), f3);
            float f9 = wc.V(area.bottom(), f3);
            if (f8 - f6 < 2.0f || f9 - f7 < 3.0f || (n5 = wc.L(settings, livingEntity = (LivingEntity)entity2, minecraftClient.player.distanceTo(entity2))) >>> 24 == 0) continue;
            double d2 = (double)(n5 >>> 24) / 255.0;
            int n6 = ColorUtil.fade((int)-670364656, (double)d2);
            if (modeSetting.is("Box") || modeSetting.is("Filled")) {
                if (modeSetting.is("Filled")) {
                    int n7 = ColorUtil.fade((int)n5, (double)espStyle.fillOpacity());
                    Render2D.areaGradient((DrawContext)drawContext, (float)(f6 + f4 + f5), (float)(f7 + f4 + f5), (float)(f8 - f4 - f5), (float)(f9 - f4 - f5), (int)n7, (int)ColorUtil.fade((int)n7, (double)0.45));
                }
                wc.w(drawContext, f6 - f5, f7 - f5, f8 + f5, f9 + f5, f4 + 2.0f * f5, n6);
                wc.w(drawContext, f6, f7, f8, f9, f4, n5);
            } else if (modeSetting.is("Corners")) {
                float f10 = f8 - f6;
                float f11 = f9 - f7;
                float f12 = Math.min(Math.max(wc.V(f10 * 0.28f, f3), 2.0f * f4), f10 / 2.0f - f5);
                float f13 = Math.min(Math.max(wc.V(f11 * 0.2f, f3), 2.0f * f4), f11 / 2.0f - f5);
                f12 = Math.max(f12, f4);
                f13 = Math.max(f13, f4);
                for (int i3 = 0; i3 < 2; ++i3) {
                    float f14 = i3 == 0 ? f5 : 0.0f;
                    int n8 = i3 == 0 ? n6 : n5;
                    for (int i4 = 0; i4 < 4; ++i4) {
                        int n9 = (i4 & 1) == 0 ? 1 : -1;
                        int n10 = i4 < 2 ? 1 : -1;
                        float f15 = (n9 > 0 ? f6 : f8) - (float)n9 * f14;
                        float f16 = (n10 > 0 ? f7 : f9) - (float)n10 * f14;
                        wc.J(drawContext, f15, f16, n9, n10, f12 + 2.0f * f14, f13 + 2.0f * f14, f4 + 2.0f * f14, n8);
                    }
                }
            }
            if (modeSetting.is("Skeleton")) {
                try {
                    wc.B(drawContext, livingEntity, f2, camera, matrix4f, n3, n4, bl, n5, f4, f5);
                }
                catch (RuntimeException runtimeException) {
                    BlacklistLog.once((String)"ESP", (String)"Skeleton overlay failed", (Throwable)runtimeException);
                }
            }
            if (!((Boolean)settings.healthBars().getValue()).booleanValue()) continue;
            wc.A(settings, drawContext, livingEntity, f6, f7, f8, f9, n3, n4, f3, f5, d2, n6);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void A(EntityHighlight.Settings settings, DrawContext drawContext, LivingEntity livingEntity, float f2, float f3, float f4, float f5, int n2, int n3, float f6, float f7, double d2, int n4) {
        float f8;
        float f9;
        float f10 = wc.d(((Double)settings.healthWidth().getValue()).floatValue(), f6);
        float f11 = wc.V(2.0f, f6);
        boolean bl = f2 - f7 - f11 - f10 - f7 >= 1.0f;
        float f12 = bl ? f2 - f7 - f11 - f10 : Math.min((float)n2 - f10 - f7, f4 + f7 + f11);
        double d3 = Math.clamp(EspStyle.health((LivingEntity)livingEntity), 0.0, 1.0);
        float f13 = wc.V(f5 - (f5 - f3) * (float)d3, f6);
        int n5 = d3 < 0.5 ? ColorUtil.mix((int)-44442, (int)-10660, (double)(d3 * 2.0)) : ColorUtil.mix((int)-10660, (int)-10951269, (double)((d3 - 0.5) * 2.0));
        Render2D.area((DrawContext)drawContext, (float)(f12 - f7), (float)(f3 - f7), (float)(f12 + f10 + f7), (float)(f5 + f7), (int)n4);
        Render2D.area((DrawContext)drawContext, (float)f12, (float)f3, (float)(f12 + f10), (float)f5, (int)ColorUtil.fade((int)-1070977739, (double)d2));
        Render2D.areaGradient((DrawContext)drawContext, (float)f12, (float)f13, (float)(f12 + f10), (float)f5, (int)ColorUtil.fade((int)n5, (double)d2), (int)ColorUtil.fade((int)ColorUtil.mix((int)n5, (int)-16777216, (double)0.22), (double)d2));
        if (livingEntity.getAbsorptionAmount() > 0.0f) {
            double d4 = Math.min(1.0f, livingEntity.getAbsorptionAmount() / Math.max(1.0f, livingEntity.getMaxHealth()));
            f9 = Math.max(f6, wc.V(f10 / 3.0f, f6));
            f8 = wc.V(f5 - (f5 - f3) * (float)d4, f6);
            float f14 = bl ? f12 : f12 + f10 - f9;
            Render2D.area((DrawContext)drawContext, (float)f14, (float)f8, (float)(f14 + f9), (float)f5, (int)ColorUtil.fade((int)-10660, (double)d2));
        }
        if (!((Boolean)settings.healthText().getValue()).booleanValue()) {
            return;
        }
        String string = (int)Math.ceil(EntityHealth.current((LivingEntity)livingEntity)) + " HP";
        int n6 = FontManager.width((String)string);
        f9 = wc.V(Math.clamp((f2 + f4 - (float)n6) / 2.0f, 3.0f, (float)Math.max(3, n2 - n6 - 3)), f6);
        f8 = wc.V(Math.min((float)(n3 - 11), f5 + f7 + 3.0f), f6);
        Render2D.area((DrawContext)drawContext, (float)(f9 - 3.0f), (float)(f8 - 1.5f), (float)(f9 + (float)n6 + 3.0f), (float)(f8 + 9.5f), (int)n4);
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f9, f8);
            FontManager.draw((DrawContext)drawContext, (String)string, (int)0, (int)0, (int)ColorUtil.fade((int)-723464, (double)d2));
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    private static float V(float f2, float f3) {
        return (float)Math.round(f2 / f3) * f3;
    }

    private static float d(float f2, float f3) {
        return Math.max(f3, wc.V(f2, f3));
    }

    private static void w(DrawContext drawContext, float f2, float f3, float f4, float f5, float f6, int n2) {
        Render2D.area((DrawContext)drawContext, (float)f2, (float)f3, (float)f4, (float)(f3 + f6), (int)n2);
        Render2D.area((DrawContext)drawContext, (float)f2, (float)(f5 - f6), (float)f4, (float)f5, (int)n2);
        Render2D.area((DrawContext)drawContext, (float)f2, (float)(f3 + f6), (float)(f2 + f6), (float)(f5 - f6), (int)n2);
        Render2D.area((DrawContext)drawContext, (float)(f4 - f6), (float)(f3 + f6), (float)f4, (float)(f5 - f6), (int)n2);
    }

    private static void J(DrawContext drawContext, float f2, float f3, int n2, int n3, float f4, float f5, float f6, int n4) {
        Render2D.area((DrawContext)drawContext, (float)Math.min(f2, f2 + (float)n2 * f4), (float)Math.min(f3, f3 + (float)n3 * f6), (float)Math.max(f2, f2 + (float)n2 * f4), (float)Math.max(f3, f3 + (float)n3 * f6), (int)n4);
        Render2D.area((DrawContext)drawContext, (float)Math.min(f2, f2 + (float)n2 * f6), (float)Math.min(f3 + (float)n3 * f6, f3 + (float)n3 * f5), (float)Math.max(f2, f2 + (float)n2 * f6), (float)Math.max(f3 + (float)n3 * f6, f3 + (float)n3 * f5), (int)n4);
    }

    private static void B(DrawContext drawContext, LivingEntity livingEntity, float f2, Camera camera, Matrix4f matrix4f, int n2, int n3, boolean bl, int n4, float f3, float f4) {
        Vec3d vec3d4 = EspStyle.renderPosition((Entity)livingEntity, (float)f2);
        double d2 = livingEntity.getHeight();
        double d3 = livingEntity.getWidth();
        double d4 = Math.toRadians(MathHelper.lerpAngleDegrees(f2, livingEntity.lastBodyYaw, livingEntity.bodyYaw));
        Vec3d vec3d5 = new Vec3d(-Math.sin(d4), 0.0, Math.cos(d4));
        Vec3d vec3d6 = new Vec3d(Math.cos(d4), 0.0, Math.sin(d4));
        double d5 = (double)livingEntity.limbAnimator.getAnimationProgress(f2) * 0.6662;
        double d6 = Math.min(1.0f, livingEntity.limbAnimator.getAmplitude(f2));
        double d7 = Math.cos(d5) * 1.4 * d6;
        double d8 = Math.cos(d5) * d6;
        Vec3d vec3d7 = vec3d4.add(0.0, d2 * 0.375, 0.0);
        Vec3d vec3d8 = vec3d4.add(0.0, d2 * 0.75, 0.0);
        Vec3d vec3d9 = vec3d4.add(0.0, d2 * 0.6875, 0.0);
        Vec3d vec3d10 = vec3d9.add(vec3d6.multiply(d3 * 0.55));
        Vec3d vec3d11 = vec3d9.add(vec3d6.multiply(-d3 * 0.55));
        Vec3d vec3d = vec3d7.add(vec3d6.multiply(d3 * 0.18));
        Vec3d vec3d2 = vec3d7.add(vec3d6.multiply(-d3 * 0.18));
        ProjectedBox.Label label = new ProjectedBox.Label[][]{{vec3d7, vec3d8}, {vec3d10, vec3d11}, {vec3d, vec3d2}, {vec3d10, wc.x(vec3d10, vec3d5, d2 * 0.3125, d8)}, {vec3d11, wc.x(vec3d11, vec3d5, d2 * 0.3125, -d8)}, {vec3d, wc.x(vec3d, vec3d5, d2 * 0.375, -d7)}, {vec3d2, wc.x(vec3d2, vec3d5, d2 * 0.375, d7)}};
        Vec3d vec3d3 = camera.getCameraPos();
        ArrayList<ProjectedBox.Segment> arrayList = new ArrayList<ProjectedBox.Segment>(((Vec3d[][])label).length);
        for (Vec3d[] Vec3dArray : label) {
            ProjectedBox.Segment segment = ProjectedBox.segment((Vec3d)Vec3dArray[0], (Vec3d)Vec3dArray[1], (Vec3d)vec3d3, (Matrix4f)matrix4f, (int)n2, (int)n3, (boolean)bl);
            if (segment == null) continue;
            arrayList.add(segment);
        }
        ProjectedBox.Label label2 = ProjectedBox.label((Vec3d)vec3d4.add(0.0, d2 * 0.875, 0.0), (Vec3d)vec3d3, (Matrix4f)matrix4f, (Vector3f)new Vector3f(camera.getVerticalPlane()), (int)n2, (int)n3, (boolean)bl);
        int n5 = label2 == null ? 0 : Math.max(1, Math.round(label2.scale() * (float)d2 * 0.125f));
        int n6 = ColorUtil.fade((int)-670364656, (double)((double)(n4 >>> 24) / 255.0));
        for (int i2 = 0; i2 < 2; ++i2) {
            int n7 = i2 == 0 ? n6 : n4;
            float f5 = i2 == 0 ? f3 + 2.0f * f4 : f3;
            for (ProjectedBox.Segment segment : arrayList) {
                Render2D.line((DrawContext)drawContext, (float)segment.x1(), (float)segment.y1(), (float)segment.x2(), (float)segment.y2(), (float)f5, (int)n7);
            }
            if (label2 == null) continue;
            Render2D.circle((DrawContext)drawContext, (int)Math.round(label2.x()), (int)Math.round(label2.y()), (int)(n5 + (i2 == 0 ? 1 : 0)), (int)n7);
        }
    }

    private static Vec3d x(Vec3d vec3d4, Vec3d vec3d5, double d2, double d3) {
        return vec3d4.add(vec3d5.multiply(-Math.sin(d3) * d2)).add(0.0, -Math.cos(d3) * d2, 0.0);
    }
}


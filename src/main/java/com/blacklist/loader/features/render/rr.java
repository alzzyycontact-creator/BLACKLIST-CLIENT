/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ChamsModels
 *  com.blacklist.loader.ChamsModels$Settings
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.DistanceFogRenderer
 *  com.blacklist.render.EspStyle
 *  com.blacklist.render.GradientChamsPass
 *  com.blacklist.render.GradientChamsPass$Model
 *  com.blacklist.render.GradientChamsSettings
 *  com.blacklist.render.GradientChamsSettings$Frame
 *  com.blacklist.render.GradientChamsSettings$Phase
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.ModelVisualRenderer
 *  com.blacklist.render.ModelVisualRenderer$Material
 *  com.blacklist.render.RenderBatch
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.VisualClock
 *  org.joml.Matrix4f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.ChamsModels;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.DistanceFogRenderer;
import com.blacklist.render.EspStyle;
import com.blacklist.render.GradientChamsPass;
import com.blacklist.render.GradientChamsSettings;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.VisualClock;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.Frustum;
import org.joml.Matrix4f;

public final class rr
implements ChamsModels {
    private static final double e = 4.0;
    private final GradientChamsPass t = new GradientChamsPass("Chams");
    private final GradientChamsSettings.Phase u = new GradientChamsSettings.Phase();
    private List<GradientChamsPass.Model> g = List.of();
    private GradientChamsSettings.Frame P;
    private ModelVisualRenderer.Material n = ModelVisualRenderer.Material.CHAMS_SURFACE;
    private double F = 1.0;
    private float z;
    private Object R;
    private Object L;
    private boolean d;
    private boolean I;

    public void prepare(ChamsModels.Settings settings, float f2, Frustum frustum, boolean bl) {
        this.B(settings, f2, frustum, bl);
    }

    private void B(ChamsModels.Settings settings, float f2, Frustum frustum, boolean bl) {
        ArrayList object = null;
        this.g = List.of();
        this.P = null;
        if (!bl) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        GradientChamsSettings gradientChamsSettings = settings.appearance();
        this.R = minecraftClient.world;
        this.L = minecraftClient.player;
        this.d = (Boolean)settings.throughWalls().getValue();
        this.P = gradientChamsSettings.frame(((Boolean)settings.teamColors().getValue()).booleanValue());
        this.n = rr.l((String)settings.style().getValue());
        this.F = (Double)settings.patternScale().getValue();
        this.z = this.u.advance(VisualClock.time(), (Double)gradientChamsSettings.speed.getValue() / 4.0);
        if (this.n != ModelVisualRenderer.Material.CHAMS_SURFACE) {
            GradientChamsSettings.Frame frame = this.P;
            this.P = new GradientChamsSettings.Frame(frame.color1(), frame.color2(), frame.lineWidth(), frame.scale(), ((Double)settings.styleOpacity().getValue()).floatValue(), frame.outline(), frame.radius(), frame.intensity(), frame.phase(), frame.entityColor());
        }
        object = new ArrayList();
        if (((Boolean)settings.renderSelf().getValue()).booleanValue() && !minecraftClient.options.getPerspective().isFirstPerson() && minecraftClient.player.isAlive()) {
            ((ArrayList)object).add(new GradientChamsPass.Model(ModelVisualRenderer.snapshot((Entity)minecraftClient.player, (float)f2), rr.Y(settings, minecraftClient.player)));
        }
        c c2 = c.G(frustum, this.P);
        int n2 = 0;
        for (Entity entity2 : EspStyle.nearest(minecraftClient.world.getEntities(), (Entity)minecraftClient.player, (double)((Double)settings.range().getValue()), (int)(((Double)settings.limit().getValue()).intValue() - ((ArrayList)object).size()), entity -> {
            LivingEntity livingEntity;
            return entity instanceof LivingEntity && (livingEntity = (LivingEntity)entity).isAlive() && (entity instanceof PlayerEntity ? (Boolean)settings.players().getValue() : (Boolean)settings.mobs().getValue()) != false;
        })) {
            if (c2 != null && !c2.e(entity2)) {
                ++n2;
                continue;
            }
            ((ArrayList)object).add(new GradientChamsPass.Model(ModelVisualRenderer.snapshot((Entity)entity2, (float)f2), ColorUtil.fade((int)rr.Y(settings, entity2), (double)EspStyle.fade((double)minecraftClient.player.distanceTo(entity2), (double)((Double)settings.range().getValue())))));
        }
        this.g = List.copyOf(object);
        RenderProfiler.count((String)"Chams models", (long)this.g.size());
        RenderProfiler.count((String)"Chams off-screen skipped", (long)n2);
        if (c2 == null && frustum != null && !this.I) {
            this.I = true;
            BlacklistLog.warn((String)"Chams", (String)"World projection not captured yet; off-screen targets are drawn this frame", (Object[])new Object[0]);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean render(MatrixStack matrixStack, RenderBatch renderBatch, Object object, Object object2) {
        if (this.R != object || this.L != object2 || this.P == null) {
            return false;
        }
        renderBatch.draw();
        long l5 = RenderProfiler.begin();
        try {
            this.t.entities(this.g, matrixStack, this.P, this.d, this.n, this.F, this.z);
        }
        finally {
            RenderProfiler.end((String)"Chams render", (long)l5);
        }
        return true;
    }

    public boolean stale(Object object, Object object2) {
        return this.R != null && (this.R != object || this.L != object2);
    }

    public static ModelVisualRenderer.Material l(String string) {
        return switch (string) {
            case "Plasma" -> ModelVisualRenderer.Material.SURFACE_PLASMA;
            case "Force Field" -> ModelVisualRenderer.Material.SURFACE_FORCEFIELD;
            case "Fracture" -> ModelVisualRenderer.Material.SURFACE_FRACTURE;
            case "Galaxy" -> ModelVisualRenderer.Material.SURFACE_GALAXY;
            case "Wireframe" -> ModelVisualRenderer.Material.SURFACE_WIREFRAME;
            default -> ModelVisualRenderer.Material.CHAMS_SURFACE;
        };
    }

    private static int Y(ChamsModels.Settings settings, Entity entity) {
        if (((Boolean)settings.teamColors().getValue()).booleanValue()) {
            return 0xFF000000 | entity.getTeamColorValue();
        }
        return settings.style().is("Gradient") ? -1 : 0xFF000000 | (Integer)settings.appearance().color1.getValue();
    }

    public void clear() {
        this.g = List.of();
        this.P = null;
        this.L = null;
        this.R = null;
        this.t.close();
        this.u.reset();
    }

    static final class c {
        private final Frustum d;
        private final double Z;
        private final double q;
        private final double n;
        private final double H;
        private static final double O = 1.0;

        c(Frustum frustum, double d2, double d3, double d4, double d5) {
            this.d = frustum;
            this.Z = d2;
            this.q = d3;
            this.n = d4;
            this.H = d5;
        }

        static c G(Frustum frustum, GradientChamsSettings.Frame frame) {
            if (frustum == null || frame == null) {
                return null;
            }
            Matrix4f matrix4f = new Matrix4f();
            if (!DistanceFogRenderer.worldProjection((Matrix4f)matrix4f)) {
                return null;
            }
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            double d2 = Math.abs(matrix4f.m00()) * (float)framebuffer.textureWidth;
            double d3 = Math.abs(matrix4f.m11()) * (float)framebuffer.textureHeight;
            if (!(d2 > 0.0) || !(d3 > 0.0)) {
                return null;
            }
            double d4 = Math.ceil(Math.max(frame.lineWidth(), 1.0f)) + (frame.glowing() ? Math.ceil(Math.clamp(frame.radius(), 1.0f, 32.0f)) : 0.0) + 2.0;
            return new c(frustum, frustum.getX(), frustum.getY(), frustum.getZ(), d4 * 2.0 / Math.min(d2, d3) * 1.5);
        }

        boolean e(Entity entity) {
            if (entity instanceof EnderDragonEntity) {
                return true;
            }
            Box box = entity.getBoundingBox().stretch(entity.lastX - entity.getX(), entity.lastY - entity.getY(), entity.lastZ - entity.getZ());
            Vec3d vec3d = box.getCenter();
            double d2 = Math.max(box.getLengthX(), Math.max(box.getLengthY(), box.getLengthZ())) * 0.87;
            double d3 = Math.sqrt(vec3d.squaredDistanceTo(this.Z, this.q, this.n)) + d2 + 1.0;
            return this.d.isVisible(box.expand(1.0 + d3 * this.H));
        }




        public Frustum w() {
            return this.d;
        }

        public double J() {
            return this.Z;
        }

        public double F() {
            return this.q;
        }

        public double s() {
            return this.n;
        }

        public double Y() {
            return this.H;
        }
    }
}


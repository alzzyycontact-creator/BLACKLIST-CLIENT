/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.combat;

import com.blacklist.loader.PacketBacktrack;
import com.blacklist.module.modules.combat.Backtrack;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EffectCurve;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.TrailGeometry;
import com.blacklist.render.VisualClock;
import com.blacklist.render.effect.WorldVisualEffect;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;

public final class BacktrackEsp
implements WorldVisualEffect {
    private static final Map<Backtrack, BacktrackEsp> p = new WeakHashMap<Backtrack, BacktrackEsp>();
    private static final double H = 0.55;
    private static final int[][] T = new int[][]{{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
    private final Backtrack O;
    private final TrailGeometry.Path F = new TrailGeometry.Path(25);
    private boolean P;
    private boolean Y;
    private Object E;
    private int h = -1;
    private int n;
    private int y;
    private Vec3d t;
    private double A;
    private double Q;
    private double w;
    private double v;
    private double G;
    private double a = -1.0;
    private EntityRenderState s;
    private Vec3d X;
    private double d;
    private double m;
    private double j = -10.0;

    private BacktrackEsp(Backtrack backtrack) {
        this.O = backtrack;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static BacktrackEsp of(Backtrack backtrack) {
        Map<Backtrack, BacktrackEsp> map = p;
        synchronized (map) {
            return p.computeIfAbsent(backtrack, BacktrackEsp::new);
        }
    }

    public boolean active() {
        return this.O.isRuntimeActive();
    }

    public void markRelease(Box box) {
        this.X = new Vec3d((box.minX + box.maxX) / 2.0, box.minY, (box.minZ + box.maxZ) / 2.0);
        this.d = Math.max(box.getLengthX(), box.getLengthZ()) / 2.0;
        this.m = box.getLengthY();
        this.j = VisualClock.time();
    }

    public Box ghostBox(Entity entity) {
        return this.t != null && this.h == entity.getId() ? new Box(this.t.x - this.A, this.t.y, this.t.z - this.Q, this.t.x + this.A, this.t.y + this.w, this.t.z + this.Q) : null;
    }

    private Box s() {
        PacketBacktrack packetBacktrack = this.O.localBacktrack;
        return packetBacktrack == null ? null : packetBacktrack.serverBox(this.O.settings);
    }

    private Entity X() {
        PacketBacktrack packetBacktrack = this.O.localBacktrack;
        return packetBacktrack == null ? null : packetBacktrack.target();
    }

    private int B() {
        PacketBacktrack packetBacktrack = this.O.localBacktrack;
        return packetBacktrack == null ? 0 : packetBacktrack.held();
    }

    @Override
    public String effectName() {
        return "Backtrack";
    }

    @Override
    public void tick(MinecraftClient minecraftClient) {
    }

    @Override
    public boolean glowing() {
        return this.P && this.Y;
    }

    @Override
    public void clear() {
        this.P = false;
        this.X = null;
        this.t = null;
        this.s = null;
        this.E = null;
        this.h = -1;
        this.v = 0.0;
        this.G = 0.0;
        this.a = -1.0;
        this.j = -10.0;
        this.F.clear();
    }

    @Override
    public void prepare(float f, CameraRenderState cameraRenderState) {
        Vec3d vec3d;
        EntityRenderState entityRenderState;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.P = false;
        this.s = null;
        this.F.clear();
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null || this.O.esp.is("None")) {
            this.clear();
            return;
        }
        double d = VisualClock.time();
        double d2 = VisualClock.delta();
        this.Y = (Boolean)this.O.bloom.getValue();
        this.n = (Integer)this.O.color.getValue();
        this.y = (Integer)this.O.gradient.getValue();
        this.a = this.X != null && d - this.j < 0.55 ? Math.max(0.0, d - this.j) / 0.55 : -1.0;
        Box box = this.s();
        if (box == null) {
            this.t = null;
            this.h = -1;
            this.G = 0.0;
            this.P = this.a >= 0.0;
            return;
        }
        Entity entity = this.X();
        Vec3d vec3d2 = new Vec3d((box.minX + box.maxX) / 2.0, box.minY, (box.minZ + box.maxZ) / 2.0);
        boolean bl = this.t != null && this.h == entity.getId() && this.E == minecraftClient.world && this.t.squaredDistanceTo(vec3d2) < 16.0;
        this.t = bl ? this.t.lerp(vec3d2, 1.0 - Math.exp(-d2 * 24.0)) : vec3d2;
        this.h = entity.getId();
        this.E = minecraftClient.world;
        this.A = box.getLengthX() / 2.0;
        this.Q = box.getLengthZ() / 2.0;
        this.w = box.getLengthY();
        this.G += ((double)(this.B() > 0 ? 1 : 0) - this.G) * (1.0 - Math.exp(-d2 * 10.0));
        Vec3d vec3d3 = entity.getLerpedPos(f);
        this.v = EffectCurve.smooth((vec3d3.distanceTo(this.t) - 0.05) / 0.45);
        if (((Boolean)this.O.ghostModel.getValue()).booleanValue() && this.v > 0.01) {
            entityRenderState = ModelVisualRenderer.snapshot(entity, f);
            entityRenderState.x = this.t.x;
            entityRenderState.y = this.t.y;
            entityRenderState.z = this.t.z;
            entityRenderState.displayName = null;
            if (entityRenderState instanceof PlayerEntityRenderState) {
                PlayerEntityRenderState playerState = (PlayerEntityRenderState)entityRenderState;
                playerState.playerName = null;
            }
            entityRenderState.leashDatas = null;
            entityRenderState.onFire = false;
            entityRenderState.shadowPieces.clear();
            entityRenderState.outlineColor = 0;
            this.s = entityRenderState;
        }
        if (((Boolean)this.O.tether.getValue()).booleanValue() && this.v > 0.01) {
            Vec3d tetherStart = vec3d3.add(0.0, this.w * 0.55, 0.0);
            vec3d = this.t.add(0.0, this.w * 0.55, 0.0);
            double d3 = Math.min(0.3, tetherStart.distanceTo(vec3d) * 0.12);
            for (int i = 0; i <= 24; ++i) {
                double d4 = (double)i / 24.0;
                double d5 = Math.pow(0.5 + 0.5 * Math.cos((d4 * 2.5 - d * 1.6) * Math.PI * 2.0), 6.0);
                double d6 = EffectCurve.smooth(d4 / 0.12) * EffectCurve.smooth((1.0 - d4) / 0.12);
                this.F.add(tetherStart.lerp(vec3d, d4).add(0.0, Math.sin(Math.PI * d4) * d3, 0.0), 0.03 * (1.0 + 0.7 * d5) * (0.35 + 0.65 * d6), ColorUtil.fade(ColorUtil.mix(this.n, this.y, d4), this.v * (0.3 + 0.7 * d5)));
            }
            this.F.join(cameraRenderState.pos);
        }
        this.P = true;
    }

    @Override
    public void render(Render3D render3D, boolean bl) {
        if (!this.P || bl && !this.Y) {
            return;
        }
        long l = RenderProfiler.begin();
        double d = VisualClock.time();
        if (this.t != null) {
            double d2 = 0.65 + 0.35 * this.G;
            Box box = new Box(this.t.x - this.A, this.t.y, this.t.z - this.Q, this.t.x + this.A, this.t.y + this.w, this.t.z + this.Q).expand(0.03);
            if (this.s != null) {
                render3D.model(this.s, ModelVisualRenderer.Material.HOLOGRAM, ColorUtil.mix(this.n, this.y, 0.4), 0.55 * this.v * (bl ? 0.5 : 1.0));
            }
            render3D.blend(ParticleEmitter.Blend.ADDITIVE);
            if (!this.O.esp.is("Fill")) {
                this.J(render3D, box, d, d2);
            }
            if (!this.O.esp.is("Wireframe")) {
                this.X(render3D, box, d, d2);
            }
            this.b(render3D, box, d, d2);
            this.v(render3D, box, d, d2, bl);
            if (this.F.size() > 1) {
                render3D.joinedRibbon(this.F, true);
            }
            render3D.blend(ParticleEmitter.Blend.ALPHA);
            if (!bl && !this.O.esp.is("Wireframe")) {
                this.o(render3D, box, d2);
            }
        }
        if (this.a >= 0.0) {
            render3D.blend(ParticleEmitter.Blend.ADDITIVE);
            this.p(render3D, this.a);
            render3D.blend(ParticleEmitter.Blend.ALPHA);
        }
        RenderProfiler.end("Backtrack ESP", l);
    }

    private static Vec3d W(Box box, int n) {
        return new Vec3d((n & 1) == 0 ? box.minX : box.maxX, (n & 2) == 0 ? box.minY : box.maxY, (n & 4) == 0 ? box.minZ : box.maxZ);
    }

    private void J(Render3D render3D, Box box, double d, double d2) {
        Vec3d vec3d = box.getCenter();
        for (int[] nArray : T) {
            Vec3d vec3d2 = BacktrackEsp.W(box, nArray[0]);
            Vec3d vec3d3 = BacktrackEsp.W(box, nArray[1]);
            for (int i = 0; i < 6; ++i) {
                Vec3d vec3d4 = vec3d2.lerp(vec3d3, (double)i / 6.0);
                Vec3d vec3d5 = vec3d2.lerp(vec3d3, (double)(i + 1) / 6.0);
                render3D.layeredRibbon(vec3d4.x, vec3d4.y, vec3d4.z, vec3d5.x, vec3d5.y, vec3d5.z, 0.045, 0.045, this.Q(box, vec3d, vec3d4, d, d2), this.Q(box, vec3d, vec3d5, d, d2));
            }
        }
    }

    private int Q(Box box, Vec3d vec3d, Vec3d vec3d2, double d, double d2) {
        double d3 = Math.clamp((vec3d2.y - box.minY) / Math.max(1.0E-6, box.getLengthY()), 0.0, 1.0);
        double d4 = Math.atan2(vec3d2.z - vec3d.z, vec3d2.x - vec3d.x);
        double d5 = Math.pow(0.5 + 0.5 * Math.cos(d4 * 2.0 + d3 * 4.0 - d * 3.2), 10.0);
        int n = ColorUtil.mix(this.n, this.y, d3);
        return ColorUtil.fade(ColorUtil.mix(n, n | 0xFFFFFF, d5 * 0.6), d2 * (0.6 + 0.4 * d5));
    }

    private void X(Render3D render3D, Box box, double d, double d2) {
        double d3 = d * 1.6;
        double d4 = 0.5 - 0.5 * Math.cos(d3);
        double d5 = Math.sin(d3);
        for (int i = 0; i < 3; ++i) {
            double d6 = Math.clamp(d4 - Math.signum(d5) * (double)i * 0.07, 0.0, 1.0);
            double d7 = i == 0 ? 0.85 : 0.4 / (double)i * Math.abs(d5);
            int n = ColorUtil.fade(ColorUtil.mix(this.n, this.y, d6), d7 * d2);
            double d8 = box.minY + box.getLengthY() * d6;
            double d9 = i == 0 ? 0.04 : 0.025;
            render3D.layeredRibbon(box.minX, d8, box.minZ, box.maxX, d8, box.minZ, d9, d9, n, n);
            render3D.layeredRibbon(box.maxX, d8, box.minZ, box.maxX, d8, box.maxZ, d9, d9, n, n);
            render3D.layeredRibbon(box.maxX, d8, box.maxZ, box.minX, d8, box.maxZ, d9, d9, n, n);
            render3D.layeredRibbon(box.minX, d8, box.maxZ, box.minX, d8, box.minZ, d9, d9, n, n);
        }
    }

    private void b(Render3D render3D, Box box, double d, double d2) {
        Vec3d vec3d = box.getCenter();
        double d3 = Math.max(box.getLengthX(), box.getLengthZ()) * 0.75;
        double d4 = box.minY + 0.02;
        double d5 = d / 1.3 - Math.floor(d / 1.3);
        render3D.softRing(vec3d.x, d4, vec3d.z, d3 * (1.0 + 0.04 * Math.sin(d * 3.0)), 0.14, ColorUtil.fade(this.y, 0.7 * d2));
        render3D.softRing(vec3d.x, d4, vec3d.z, d3 * (1.0 + d5 * 1.1), 0.1, ColorUtil.fade(this.n, 0.5 * d2 * (1.0 - d5) * (1.0 - d5)));
    }

    private void v(Render3D render3D, Box box, double d, double d2, boolean bl) {
        for (int i = 0; i < 8; ++i) {
            Vec3d vec3d = BacktrackEsp.W(box, i);
            double d3 = 0.5 + 0.5 * Math.sin(d * 4.5 + (double)i * 1.9);
            int n = ColorUtil.mix((i & 2) == 0 ? this.n : this.y, -1, 0.45);
            render3D.particle(vec3d.x, vec3d.y, vec3d.z, bl ? 0.22 : 0.16, 0.0, ColorUtil.fade(n, (bl ? 0.35 : 0.2) * d2), ParticleEngine.Style.Glow, 0.0, 0.0, 0.0);
            if (bl) continue;
            render3D.sprite(vec3d.x, vec3d.y, vec3d.z, 0.05 + 0.035 * d3, d * 0.8 + (double)i, ColorUtil.fade(n, d2 * (0.55 + 0.45 * d3)));
        }
    }

    private void o(Render3D render3D, Box box, double d) {
        double[][] dArrayArray;
        double d2 = this.O.esp.is("Fill") ? 1.8 : 1.0;
        int n = ColorUtil.fade(this.n, 0.16 * d2 * d);
        int n2 = ColorUtil.fade(this.y, 0.035 * d2 * d);
        for (double[] dArray : dArrayArray = new double[][]{{box.minX, box.minZ, box.maxX, box.minZ}, {box.maxX, box.minZ, box.maxX, box.maxZ}, {box.maxX, box.maxZ, box.minX, box.maxZ}, {box.minX, box.maxZ, box.minX, box.minZ}}) {
            render3D.vertex(dArray[0], box.minY, dArray[1], n);
            render3D.vertex(dArray[2], box.minY, dArray[3], n);
            render3D.vertex(dArray[2], box.maxY, dArray[3], n2);
            render3D.vertex(dArray[0], box.maxY, dArray[1], n2);
        }
        render3D.vertex(box.minX, box.maxY, box.minZ, n2);
        render3D.vertex(box.maxX, box.maxY, box.minZ, n2);
        render3D.vertex(box.maxX, box.maxY, box.maxZ, n2);
        render3D.vertex(box.minX, box.maxY, box.maxZ, n2);
    }

    private void p(Render3D render3D, double d) {
        double d2 = 1.0 - Math.pow(1.0 - d, 3.0);
        double d3 = Math.pow(1.0 - d, 1.5);
        Vec3d vec3d = this.X;
        double d4 = this.d * 1.5 * (1.0 + d2 * 2.2);
        double d5 = vec3d.y + 0.03;
        render3D.softRing(vec3d.x, d5, vec3d.z, d4, 0.05 + 0.22 * (1.0 - d), ColorUtil.fade(this.n, 0.9 * d3));
        render3D.softRing(vec3d.x, d5, vec3d.z, d4 * 0.7, 0.12, ColorUtil.fade(this.y, 0.6 * d3));
        Box box = new Box(vec3d.x - this.d, vec3d.y, vec3d.z - this.d, vec3d.x + this.d, vec3d.y + this.m, vec3d.z + this.d).expand(0.35 * d2);
        int n = ColorUtil.fade(ColorUtil.mix(this.n, this.y, 0.5), d3 * d3);
        int[][] nArray = T;
        int n2 = nArray.length;
        for (int i = 0; i < n2; ++i) {
            int[] nArray2 = nArray[i];
            Vec3d vec3d2 = BacktrackEsp.W(box, nArray2[0]);
            Vec3d vec3d3 = BacktrackEsp.W(box, nArray2[1]);
            render3D.layeredRibbon(vec3d2.x, vec3d2.y, vec3d2.z, vec3d3.x, vec3d3.y, vec3d3.z, 0.05, 0.05, n, n);
        }
        int n3 = ColorUtil.fade(ColorUtil.mix(this.y, -1, 0.5), d3);
        for (n2 = 0; n2 < 12; ++n2) {
            double d6 = (double)n2 * Math.PI / 6.0 + d;
            double d7 = Math.cos(d6);
            double d8 = Math.sin(d6);
            render3D.particle(vec3d.x + d7 * d4, d5 + 0.1 + (double)(n2 % 2) * d2 * 0.4, vec3d.z + d8 * d4, 0.02 + 0.06 * (1.0 - d), d6, n3, ParticleEngine.Style.Spark, d7, 0.0, d8);
        }
    }
}


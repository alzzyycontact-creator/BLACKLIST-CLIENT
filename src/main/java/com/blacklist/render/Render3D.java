/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.render.RenderSetup
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumer
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.render;

import com.blacklist.module.modules.render.JumpFX;
import com.blacklist.render.CashMesh;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GeometrySink;
import com.blacklist.render.Gpu;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.PreparedRenderType;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.ShardMesh;
import com.blacklist.render.SoftParticles;
import com.blacklist.render.TrailGeometry;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.util.Locale;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class Render3D
implements GeometrySink {
    public static final RenderLayer EFFECTS = RenderLayer.of((String)"blacklist_effects", (RenderSetup)RenderSetup.builder((RenderPipeline)ShaderManager.WORLD).translucent().build());
    private static final RenderLayer[][] u = new RenderLayer[ParticleEmitter.SpriteSet.values().length][3];
    private static final RenderLayer[][] W = new RenderLayer[ParticleEmitter.SpriteSet.values().length][3];
    private static final RenderLayer w;
    private static final RenderLayer blacklistPaper;
    private static final double[] C;
    private final double[] B = new double[18];
    private static final RenderLayer[] a;
    private static final RenderLayer V;
    private boolean o;
    private ParticleEmitter.Blend S = ParticleEmitter.Blend.ALPHA;
    private boolean i;
    private final RenderBatch r;
    private final MatrixStack X;
    private final Vector3f l;
    private final Vector3f s;
    private final Matrix4f K;
    private final Vec3d N;
    private static final double[] A;
    private static final double[] k;

    public void jumpCircle(Vec3d vec3d, double d, float f, float f2, int n, int n2, boolean bl, float f3) {
        RenderLayer renderLayer = JumpFX.circleType(n2, bl);
        if (renderLayer == null) {
            return;
        }
        VertexConsumer vertexConsumer = this.r.getBuffer(renderLayer);
        int n3 = Float.floatToRawIntBits(f);
        int n4 = Float.floatToRawIntBits(f2);
        int n5 = Math.clamp((long)Math.round(f3 * 255.0f), 0, 255) << 24 | n & 0xFFFFFF;
        for (int i = 0; i < 4; ++i) {
            float f4 = i == 0 || i == 3 ? -1.25f : 1.25f;
            float f5 = i < 2 ? -1.25f : 1.25f;
            vertexConsumer.vertex((Matrix4fc)this.K, (float)(vec3d.x + (double)f4 * d - this.N.x), (float)(vec3d.y + 0.02 - this.N.y), (float)(vec3d.z + (double)f5 * d - this.N.z)).color(n5).texture(f4, f5).overlay(n3 & 0xFFFF, n3 >>> 16).light(n4 & 0xFFFF, n4 >>> 16).normal(0.0f, 1.0f, 0.0f);
        }
    }

    public void softParticles(boolean bl) {
        this.o = bl && SoftParticles.available();
    }

    public void flush() {
        this.r.draw();
    }

    @Override
    public void blend(ParticleEmitter.Blend blend) {
        this.S = blend;
    }

    @Override
    public void solid(boolean bl) {
        this.i = bl;
    }

    public static RenderLayer geometry(ParticleEmitter.Blend blend) {
        return a[blend.ordinal()];
    }

    public static RenderLayer solidGeometry() {
        return V;
    }

    public static void checkSprites() {
        for (RenderLayer renderLayer : u[ParticleEmitter.SpriteSet.DEFAULT.ordinal()]) {
            ShaderManager.check(renderLayer.getRenderPipeline());
        }
        for (RenderLayer renderLayer : a) {
            ShaderManager.check(renderLayer.getRenderPipeline());
        }
        ShaderManager.check(V.getRenderPipeline());
        ShaderManager.check(w.getRenderPipeline());
    }

    static PreparedRenderType ordinaryParticle(PreparedRenderType preparedRenderType) {
        for (int i = 0; i < 3; ++i) {
            if (preparedRenderType.pipeline() != W[0][i].getRenderPipeline()) continue;
            return Gpu.withPipeline(preparedRenderType, u[0][i].getRenderPipeline());
        }
        throw new IllegalArgumentException("Unknown soft particle pipeline");
    }

    public static void checkSoftSprites() {
        for (RenderLayer renderLayer : W[ParticleEmitter.SpriteSet.DEFAULT.ordinal()]) {
            ShaderManager.check(renderLayer.getRenderPipeline());
        }
    }

    public static Render3D menu(MatrixStack matrices, RenderBatch batch) {
        return new Render3D(matrices,batch,Vec3d.ZERO,new org.joml.Quaternionf());
    }

    public Render3D(MatrixStack matrixStack, RenderBatch renderBatch) {
        this(matrixStack, renderBatch, MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos(), (Quaternionfc)MinecraftClient.getInstance().gameRenderer.getCamera().getRotation());
    }

    public Render3D(MatrixStack matrixStack, RenderBatch renderBatch, CameraRenderState cameraRenderState) {
        this(matrixStack, renderBatch, cameraRenderState.pos, (Quaternionfc)cameraRenderState.orientation);
    }

    private Render3D(MatrixStack matrixStack, RenderBatch renderBatch, Vec3d vec3d, Quaternionfc quaternionfc) {
        this.r = renderBatch;
        this.X = matrixStack;
        this.l = new Vector3f(1.0f, 0.0f, 0.0f).rotate(quaternionfc);
        this.s = new Vector3f(0.0f, 1.0f, 0.0f).rotate(quaternionfc);
        this.K = matrixStack.peek().getPositionMatrix();
        this.N = vec3d;
    }

    public MatrixStack poses() {
        return this.X;
    }

    public RenderBatch batch() {
        return this.r;
    }

    /** Copy: adapters cannot mutate the native world matrix. */
    public Matrix4f worldViewMatrix() { return new Matrix4f(this.K); }

    public Vec3d cameraPosition() {
        return this.N;
    }

    public Matrix4f cameraRelative(Matrix4f matrix4f) {
        return new Matrix4f((Matrix4fc)this.K).invert().mul((Matrix4fc)matrix4f);
    }

    public void flame(RenderLayer renderLayer, double d, double d2, double d3, double d4, double d5, double d6, int n) {
        VertexConsumer vertexConsumer = this.r.getBuffer(renderLayer);
        double d7 = Math.cos(d6);
        double d8 = Math.sin(d6);
        for (int i = 0; i < 4; ++i) {
            double d9 = i == 0 || i == 3 ? -1.0 : 1.0;
            double d10 = i < 2 ? -1.0 : 1.0;
            double d11 = (d9 * d7 - d10 * d5 * d8) * d4;
            double d12 = (d9 * d8 + d10 * d5 * d7) * d4;
            vertexConsumer.vertex((Matrix4fc)this.K, (float)(d - this.N.x + (double)this.l.x * d11 + (double)this.s.x * d12), (float)(d2 - this.N.y + (double)this.l.y * d11 + (double)this.s.y * d12), (float)(d3 - this.N.z + (double)this.l.z * d11 + (double)this.s.z * d12)).texture((float)((d9 + 1.0) * 0.5), (float)((d10 + 1.0) * 0.5)).color(n);
        }
    }

    public void texturedModel(RenderLayer renderLayer, Matrix4f matrix4f, float[] fArray, int[] nArray) {
        Render3D.texturedModel(this.r, renderLayer, matrix4f, fArray, nArray);
    }

    public void model(EntityRenderState entityRenderState, ModelVisualRenderer.Material material, int n, double d) {
        ModelVisualRenderer.draw(entityRenderState, this.X, this.r, material, n, d, false);
    }

    @Override
    public Vector3f viewer(Matrix4f matrix4f, Vector3f vector3f) {
        return new Matrix4f((Matrix4fc)matrix4f).invert().transformPosition(vector3f.set(0.0f, 0.0f, 0.0f));
    }

    @Override
    public void modelVertex(Matrix4f matrix4f, float f, float f2, float f3, int n) {
        this.r.getBuffer(this.i ? V : a[this.S.ordinal()]).vertex((Matrix4fc)matrix4f, f, f2, f3).color(n);
    }

    public void texturedModel(RenderLayer renderLayer, Vec3d vec3d, Quaternionfc quaternionfc, float f, float[] fArray, int[] nArray) {
        Matrix4f matrix4f = new Matrix4f((Matrix4fc)this.K).translate((float)(vec3d.x - this.N.x), (float)(vec3d.y - this.N.y), (float)(vec3d.z - this.N.z)).rotate(quaternionfc).scale(f);
        Render3D.texturedModel(this.r, renderLayer, matrix4f, fArray, nArray);
    }

    public static void texturedModel(RenderBatch renderBatch, RenderLayer renderLayer, Matrix4f matrix4f, float[] fArray, int[] nArray) {
        VertexConsumer vertexConsumer = renderBatch.getBuffer(renderLayer);
        for (int i = 0; i < nArray.length; ++i) {
            int n = i * 5;
            vertexConsumer.vertex((Matrix4fc)matrix4f, fArray[n], fArray[n + 1], fArray[n + 2]).texture(fArray[n + 3], fArray[n + 4]).color(nArray[i]);
        }
    }

    @Override
    public void vertex(double d, double d2, double d3, int n) {
        this.r.getBuffer(a[this.S.ordinal()]).vertex((Matrix4fc)this.K, (float)(d - this.N.x), (float)(d2 - this.N.y), (float)(d3 - this.N.z)).color(this.S == ParticleEmitter.Blend.PREMULTIPLIED_ALPHA ? Render3D.E(n) : n);
    }

    private void A(VertexConsumer vertexConsumer, double d, double d2, double d3, int n) {
        vertexConsumer.vertex((Matrix4fc)this.K, (float)(d - this.N.x), (float)(d2 - this.N.y), (float)(d3 - this.N.z)).color(n);
    }

    @Override
    public void ribbon(Vec3d vec3d, Vec3d vec3d2, double d, int n, int n2) {
        this.ribbon(vec3d.x, vec3d.y, vec3d.z, vec3d2.x, vec3d2.y, vec3d2.z, d, d, n, n2);
    }

    public void ribbon(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, int n, int n2) {
        double d9 = d4 - d;
        double d10 = d5 - d2;
        double d11 = d6 - d3;
        if (d9 * d9 + d10 * d10 + d11 * d11 < 1.0E-10) {
            return;
        }
        double d12 = this.N.z - d3;
        double d13 = this.N.y - d2;
        double d14 = d10 * d12 - d11 * d13;
        double d15 = this.N.x - d;
        double d16 = d11 * d15 - d9 * d12;
        double d17 = d9 * d13 - d10 * d15;
        double d18 = Math.sqrt(d14 * d14 + d16 * d16 + d17 * d17);
        if (d18 < 1.0E-8) {
            d14 = this.l.x;
            d16 = this.l.y;
            d17 = this.l.z;
            d18 = 1.0;
        }
        this.vertex(d + (d14 /= d18 * 2.0) * d7, d2 + (d16 /= d18 * 2.0) * d7, d3 + (d17 /= d18 * 2.0) * d7, n);
        this.vertex(d4 + d14 * d8, d5 + d16 * d8, d6 + d17 * d8, n2);
        this.vertex(d4 - d14 * d8, d5 - d16 * d8, d6 - d17 * d8, n2);
        this.vertex(d - d14 * d7, d2 - d16 * d7, d3 - d17 * d7, n);
    }

    public void layeredRibbon(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, int n, int n2) {
        this.ribbon(d, d2, d3, d4, d5, d6, d7 * 2.5, d8 * 2.5, ColorUtil.fade(n, 0.07), ColorUtil.fade(n2, 0.07));
        this.ribbon(d, d2, d3, d4, d5, d6, d7 * 1.25, d8 * 1.25, ColorUtil.fade(n, 0.3), ColorUtil.fade(n2, 0.3));
        this.ribbon(d, d2, d3, d4, d5, d6, d7 * 0.23, d8 * 0.23, ColorUtil.mix(n, n & 0xFF000000 | 0xFFFFFF, 0.48), ColorUtil.mix(n2, n2 & 0xFF000000 | 0xFFFFFF, 0.48));
    }

    public void joinedRibbon(TrailGeometry.Path path, boolean bl) {
        for (int i = 0; i < (bl ? 3 : 1); ++i) {
            double d = !bl ? 1.0 : (i == 0 ? 2.5 : (i == 1 ? 1.25 : 0.23));
            for (int j = 1; j < path.size; ++j) {
                Vec3d vec3d = path.points[j - 1];
                Vec3d vec3d2 = path.points[j];
                if (vec3d.squaredDistanceTo(this.N) > path.maximumDistanceSquared || vec3d.squaredDistanceTo(vec3d2) < 1.0E-10) continue;
                Vec3d vec3d3 = path.offsets[j - 1];
                Vec3d vec3d4 = path.offsets[j];
                double d2 = vec3d3.x * d;
                double d3 = vec3d3.y * d;
                double d4 = vec3d3.z * d;
                double d5 = vec3d4.x * d;
                double d6 = vec3d4.y * d;
                double d7 = vec3d4.z * d;
                int n = Render3D.I(path.colors[j - 1], i, bl);
                int n2 = Render3D.I(path.colors[j], i, bl);
                this.vertex(vec3d.x + d2, vec3d.y + d3, vec3d.z + d4, n);
                this.vertex(vec3d2.x + d5, vec3d2.y + d6, vec3d2.z + d7, n2);
                this.vertex(vec3d2.x - d5, vec3d2.y - d6, vec3d2.z - d7, n2);
                this.vertex(vec3d.x - d2, vec3d.y - d3, vec3d.z - d4, n);
            }
        }
    }

    public void softRibbon(TrailGeometry.Path path, double d) {
        d = Math.clamp(d, 0.0, 0.95);
        for (int i = 1; i < path.size; ++i) {
            Vec3d vec3d = path.points[i - 1];
            Vec3d vec3d2 = path.points[i];
            if (vec3d.squaredDistanceTo(this.N) > path.maximumDistanceSquared || vec3d.squaredDistanceTo(vec3d2) < 1.0E-10) continue;
            Vec3d vec3d3 = path.offsets[i - 1];
            Vec3d vec3d4 = path.offsets[i];
            int n = path.colors[i - 1];
            int n2 = path.colors[i];
            if (n >>> 24 == 0 && n2 >>> 24 == 0) continue;
            int n3 = n & 0xFFFFFF;
            int n4 = n2 & 0xFFFFFF;
            if (d > 0.0) {
                this.vertex(vec3d.x + vec3d3.x * d, vec3d.y + vec3d3.y * d, vec3d.z + vec3d3.z * d, n);
                this.vertex(vec3d2.x + vec3d4.x * d, vec3d2.y + vec3d4.y * d, vec3d2.z + vec3d4.z * d, n2);
                this.vertex(vec3d2.x - vec3d4.x * d, vec3d2.y - vec3d4.y * d, vec3d2.z - vec3d4.z * d, n2);
                this.vertex(vec3d.x - vec3d3.x * d, vec3d.y - vec3d3.y * d, vec3d.z - vec3d3.z * d, n);
            }
            for (int j = -1; j <= 1; j += 2) {
                double d2 = d * (double)j;
                this.vertex(vec3d.x + vec3d3.x * d2, vec3d.y + vec3d3.y * d2, vec3d.z + vec3d3.z * d2, n);
                this.vertex(vec3d2.x + vec3d4.x * d2, vec3d2.y + vec3d4.y * d2, vec3d2.z + vec3d4.z * d2, n2);
                this.vertex(vec3d2.x + vec3d4.x * (double)j, vec3d2.y + vec3d4.y * (double)j, vec3d2.z + vec3d4.z * (double)j, n4);
                this.vertex(vec3d.x + vec3d3.x * (double)j, vec3d.y + vec3d3.y * (double)j, vec3d.z + vec3d3.z * (double)j, n3);
            }
        }
    }

    private static int I(int n, int n2, boolean bl) {
        if (!bl) {
            return n;
        }
        return n2 < 2 ? ColorUtil.fade(n, n2 == 0 ? 0.07 : 0.3) : ColorUtil.mix(n, n & 0xFF000000 | 0xFFFFFF, 0.48);
    }

    public void softRing(Vec3d vec3d, double d, double d2, int n) {
        this.softRing(vec3d.x, vec3d.y, vec3d.z, d, d2, n);
    }

    public void softRing(double d, double d2, double d3, double d4, double d5, int n) {
        this.softRing(d, d2, d3, d4, d5, n, 0.0, 1.0, 0.0);
    }

    public void softRing(double d, double d2, double d3, double d4, double d5, int n, double d6, double d7, double d8) {
        double d9 = Math.sqrt(d6 * d6 + d7 * d7 + d8 * d8);
        if (d9 < 1.0E-8) {
            d6 = 0.0;
            d7 = 1.0;
            d8 = 0.0;
        } else {
            d6 /= d9;
            d7 /= d9;
            d8 /= d9;
        }
        double d10 = Math.abs(d7) > 0.95 ? 1.0 : -d8;
        double d11 = 0.0;
        double d12 = Math.abs(d7) > 0.95 ? 0.0 : d6;
        double d13 = d10 * d6 + d11 * d7 + d12 * d8;
        double d14 = Math.sqrt((d10 -= d6 * d13) * d10 + (d11 -= d7 * d13) * d11 + (d12 -= d8 * d13) * d12);
        double d15 = (d11 /= d14) * d8 - (d12 /= d14) * d7;
        double d16 = d12 * d6 - (d10 /= d14) * d8;
        double d17 = d10 * d7 - d11 * d6;
        VertexConsumer vertexConsumer = this.r.getBuffer(a[this.S.ordinal()]);
        boolean bl = this.S == ParticleEmitter.Blend.PREMULTIPLIED_ALPHA;
        for (int i = 0; i < 4; ++i) {
            double d18 = 0.0d;
            double d19 = Math.max(0.0, d4 + ((double)i / 2.0 - 1.0) * d5);
            double d20 = Math.max(0.0, d4 + ((double)(i + 1) / 2.0 - 1.0) * d5);
            double d21 = i == 0 ? 0.0 : (d18 = i == 2 ? 1.0 : 0.22);
            double d22 = i == 3 ? 0.0 : (i == 1 ? 1.0 : 0.22);
            int n2 = ColorUtil.fade(n, d18);
            int n3 = ColorUtil.fade(n, d22);
            if (bl) {
                n2 = Render3D.E(n2);
                n3 = Render3D.E(n3);
            }
            for (int j = 0; j < 64; ++j) {
                double d23 = d10 * A[j] + d15 * k[j];
                double d24 = d11 * A[j] + d16 * k[j];
                double d25 = d12 * A[j] + d17 * k[j];
                double d26 = d10 * A[j + 1] + d15 * k[j + 1];
                double d27 = d11 * A[j + 1] + d16 * k[j + 1];
                double d28 = d12 * A[j + 1] + d17 * k[j + 1];
                this.A(vertexConsumer, d + d23 * d19, d2 + d24 * d19, d3 + d25 * d19, n2);
                this.A(vertexConsumer, d + d26 * d19, d2 + d27 * d19, d3 + d28 * d19, n2);
                this.A(vertexConsumer, d + d26 * d20, d2 + d27 * d20, d3 + d28 * d20, n3);
                this.A(vertexConsumer, d + d23 * d20, d2 + d24 * d20, d3 + d25 * d20, n3);
            }
        }
    }

    public void shard(double d, double d2, double d3, double d4, double d5, double d6, double d7, int n) {
        ShardMesh.coordinates(this.B, d4, d5, d6, d7);
        for (int i = 0; i < ShardMesh.faces(); ++i) {
            int n2 = ShardMesh.color(this.B, i, n);
            for (int j = 0; j < 4; ++j) {
                int n3 = ShardMesh.vertex(i, j) * 3;
                this.vertex(d + this.B[n3], d2 + this.B[n3 + 1], d3 + this.B[n3 + 2], n2);
            }
        }
    }

    public void billboard(double d, double d2, double d3, double d4, double d5, int n, int n2, boolean bl) {
        int n3 = bl ? n2 * 2 : n2;
        for (int i = 0; i < n3; ++i) {
            double d6 = d5 + (double)i * Math.PI * 2.0 / (double)n3;
            double d7 = d5 + (double)(i + 1) * Math.PI * 2.0 / (double)n3;
            double d8 = d4 * (bl && i % 2 == 1 ? 0.4 : 1.0);
            double d9 = d4 * (bl && (i + 1) % 2 == 1 ? 0.4 : 1.0);
            this.vertex(d, d2, d3, n);
            this.vertex(d + (double)this.l.x * Math.cos(d6) * d8 + (double)this.s.x * Math.sin(d6) * d8, d2 + (double)this.l.y * Math.cos(d6) * d8 + (double)this.s.y * Math.sin(d6) * d8, d3 + (double)this.l.z * Math.cos(d6) * d8 + (double)this.s.z * Math.sin(d6) * d8, n);
            this.vertex(d + (double)this.l.x * Math.cos(d7) * d9 + (double)this.s.x * Math.sin(d7) * d9, d2 + (double)this.l.y * Math.cos(d7) * d9 + (double)this.s.y * Math.sin(d7) * d9, d3 + (double)this.l.z * Math.cos(d7) * d9 + (double)this.s.z * Math.sin(d7) * d9, n);
            this.vertex(d, d2, d3, n);
        }
    }

    private static int E(int n) {
        double d = (double)(n >>> 24) / 255.0;
        return n & 0xFF000000 | (int)((double)(n >> 16 & 0xFF) * d) << 16 | (int)((double)(n >> 8 & 0xFF) * d) << 8 | (int)((double)(n & 0xFF) * d);
    }

    public void texturedBillboard(RenderLayer renderLayer, double d, double d2, double d3, double d4, double d5, int n) {
        VertexConsumer vertexConsumer = this.r.getBuffer(renderLayer);
        double d6 = Math.cos(d5);
        double d7 = Math.sin(d5);
        for (int i = 0; i < 4; ++i) {
            double d8 = i == 0 || i == 3 ? -1.0 : 1.0;
            double d9 = i < 2 ? -1.0 : 1.0;
            double d10 = (d8 * d6 - d9 * d7) * d4;
            double d11 = (d8 * d7 + d9 * d6) * d4;
            vertexConsumer.vertex((Matrix4fc)this.K, (float)(d - this.N.x + (double)this.l.x * d10 + (double)this.s.x * d11), (float)(d2 - this.N.y + (double)this.l.y * d10 + (double)this.s.y * d11), (float)(d3 - this.N.z + (double)this.l.z * d10 + (double)this.s.z * d11)).texture((float)((d8 + 1.0) * 0.5), (float)((d9 + 1.0) * 0.5)).color(n);
        }
    }

    public void sprite(double d, double d2, double d3, double d4, double d5, int n) {
        this.particle(d, d2, d3, d4, d5, n, ParticleEngine.Style.Star, 0.0, 0.0, 0.0);
    }

    public void particle(double d, double d2, double d3, double d4, double d5, int n, ParticleEngine.Style style, double d6, double d7, double d8) {
        this.particle(d, d2, d3, d4, d5, n, style, d6, d7, d8, ParticleEmitter.SpriteSet.DEFAULT);
    }

    public void orientedParticle(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, int n, ParticleEngine.Style style) {
        int n2 = Render3D.x(style);
        VertexConsumer vertexConsumer = this.r.getBuffer(u[ParticleEmitter.SpriteSet.DEFAULT.ordinal()][this.S.ordinal()]);
        for (int i = 0; i < 4; ++i) {
            double d10 = i == 0 || i == 3 ? -1.0 : 1.0;
            double d11 = i < 2 ? -1.0 : 1.0;
            vertexConsumer.vertex((Matrix4fc)this.K, (float)(d - this.N.x + d4 * d10 + d7 * d11), (float)(d2 - this.N.y + d5 * d10 + d8 * d11), (float)(d3 - this.N.z + d6 * d10 + d9 * d11)).texture((float)(((double)n2 + (d10 + 1.0) * 0.5) / 9.0), (float)((d11 + 1.0) * 0.5)).color(n);
        }
    }

    private static int x(ParticleEngine.Style style) {
        return switch (style) {
            case Glow -> 0;
            case Circle -> 1;
            case Spark -> 2;
            case Star, Textured -> 3;
            case Diamond -> 4;
            case Shard, Triangle -> 5;
            case Petal -> 6;
            case Smoke -> 7;
            default -> 8;
        };
    }

    public void particle(double d, double d2, double d3, double d4, double d5, int n, ParticleEngine.Style style, double d6, double d7, double d8, ParticleEmitter.SpriteSet spriteSet) {
        int n2 = Render3D.x(style);
        double d9 = 1.0;
        if (style == ParticleEngine.Style.Streak || style == ParticleEngine.Style.Spark) {
            d5 = Math.atan2(d6 * (double)this.s.x + d7 * (double)this.s.y + d8 * (double)this.s.z, d6 * (double)this.l.x + d7 * (double)this.l.y + d8 * (double)this.l.z);
            d9 = style == ParticleEngine.Style.Streak ? 3.0 : 1.6;
        }
        VertexConsumer vertexConsumer = this.r.getBuffer((this.o ? W : u)[spriteSet.ordinal()][this.S.ordinal()]);
        double d10 = Math.cos(d5);
        double d11 = Math.sin(d5);
        for (int i = 0; i < 4; ++i) {
            double d12 = i == 0 || i == 3 ? -1.0 : 1.0;
            double d13 = i < 2 ? -1.0 : 1.0;
            double d14 = (d12 * d9 * d10 - d13 * d11) * d4;
            double d15 = (d12 * d9 * d11 + d13 * d10) * d4;
            vertexConsumer.vertex((Matrix4fc)this.K, (float)(d - this.N.x + (double)this.l.x * d14 + (double)this.s.x * d15), (float)(d2 - this.N.y + (double)this.l.y * d14 + (double)this.s.y * d15), (float)(d3 - this.N.z + (double)this.l.z * d14 + (double)this.s.z * d15)).texture((float)(((double)n2 + (d12 + 1.0) * 0.5) / 9.0), (float)((d13 + 1.0) * 0.5)).color(n);
        }
    }

    public void cash(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, int n) {
        paperMesh(d, d2, d3, d4, d5, d6, d7, d8, n, false);
    }

    public void paperMesh(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, int n, boolean paper) {
        CashMesh.coordinates(C, d4, d5, d6, d7, d8);
        VertexConsumer vertexConsumer = this.r.getBuffer(paper ? blacklistPaper : w);
        for (int i = 0; i < 18; ++i) {
            int n2 = CashMesh.color(C, i, n);
            for (int j = 0; j < 4; ++j) {
                int n3 = CashMesh.vertex(i, j) * 3;
                vertexConsumer.vertex((Matrix4fc)this.K, (float)(d - this.N.x + C[n3]), (float)(d2 - this.N.y + C[n3 + 1]), (float)(d3 - this.N.z + C[n3 + 2])).texture((float)CashMesh.u(i, j), (float)CashMesh.v(i, j)).color(n2);
            }
        }
    }

    public void arc(Vec3d vec3d, double d, double d2, double d3, double d4, int n, int n2, double d5) {
        int n3 = Math.clamp((long)((int)Math.ceil(Math.abs(d4 - d3) * 12.0)), 4, 96);
        for (int i = 0; i < n3; ++i) {
            double d6 = (double)i / (double)n3;
            double d7 = (double)(i + 1) / (double)n3;
            double d8 = d3 + (d4 - d3) * d6;
            double d9 = d3 + (d4 - d3) * d7;
            int n4 = ColorUtil.mix(n, n2, d6);
            int n5 = ColorUtil.mix(n, n2, d7);
            double d10 = vec3d.y + Math.sin(d8 * 2.0) * d5;
            double d11 = vec3d.y + Math.sin(d9 * 2.0) * d5;
            this.vertex(vec3d.x + Math.cos(d8) * d, d10, vec3d.z + Math.sin(d8) * d, n4);
            this.vertex(vec3d.x + Math.cos(d9) * d, d11, vec3d.z + Math.sin(d9) * d, n5);
            this.vertex(vec3d.x + Math.cos(d9) * (d + d2), d11, vec3d.z + Math.sin(d9) * (d + d2), ColorUtil.fade(n5, 0.15));
            this.vertex(vec3d.x + Math.cos(d8) * (d + d2), d10, vec3d.z + Math.sin(d8) * (d + d2), ColorUtil.fade(n4, 0.15));
        }
    }

    public void ring(Vec3d vec3d, double d, double d2, int n) {
        for (int i = 0; i < 40; ++i) {
            double d3 = (double)i * Math.PI / 20.0;
            double d4 = (double)(i + 1) * Math.PI / 20.0;
            this.vertex(vec3d.x + Math.cos(d3) * d, vec3d.y, vec3d.z + Math.sin(d3) * d, n);
            this.vertex(vec3d.x + Math.cos(d4) * d, vec3d.y, vec3d.z + Math.sin(d4) * d, n);
            this.vertex(vec3d.x + Math.cos(d4) * (d + d2), vec3d.y, vec3d.z + Math.sin(d4) * (d + d2), n);
            this.vertex(vec3d.x + Math.cos(d3) * (d + d2), vec3d.y, vec3d.z + Math.sin(d3) * (d + d2), n);
        }
    }

    static {
        C = new double[60];
        a = new RenderLayer[3];
        V = RenderLayer.of((String)"blacklist_geometry_solid", (RenderSetup)RenderSetup.builder((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)"geometry_solid")).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(true).withoutBlend().withCull(false).build()).build());
        RenderPipeline renderPipeline = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)"cash")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"particle/sprite")).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(false).withBlend(BlendFunction.TRANSLUCENT).withCull(true).build();
        w = RenderLayer.of((String)"blacklist_cash", (RenderSetup)RenderSetup.builder((RenderPipeline)renderPipeline).texture("Sampler0", Identifier.of((String)"blacklist-client", (String)"textures/particles/cash.png")).translucent().build());
        blacklistPaper = RenderLayer.of("blacklist_paper", RenderSetup.builder(renderPipeline).texture("Sampler0", Identifier.of("blacklist-client", "textures/particles/bl-paper.png")).translucent().build());
        for (ParticleEmitter.Blend blend : ParticleEmitter.Blend.values()) {
            BlendFunction blendFunction = switch (blend) {
                default -> throw new MatchException(null, null);
                case ALPHA -> BlendFunction.TRANSLUCENT;
                case ADDITIVE -> BlendFunction.LIGHTNING;
                case PREMULTIPLIED_ALPHA -> BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA;
            };
            RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)("sprites_" + blend.name().toLowerCase(Locale.ROOT)))).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"particle/sprite")).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(false).withBlend(blendFunction).withCull(false);
            if (blend == ParticleEmitter.Blend.PREMULTIPLIED_ALPHA) {
                builder.withShaderDefine("PREMULTIPLIED");
            }
            RenderPipeline renderPipeline2 = builder.build();
            SoftParticles.layout(builder);
            RenderPipeline renderPipeline3 = builder.withLocation(Identifier.of((String)"blacklist-client", (String)("soft_sprites_" + blend.name().toLowerCase(Locale.ROOT)))).build();
            for (ParticleEmitter.SpriteSet spriteSet : ParticleEmitter.SpriteSet.values()) {
                Render3D.u[spriteSet.ordinal()][blend.ordinal()] = RenderLayer.of((String)("blacklist_sprites_" + String.valueOf((Object)spriteSet) + "_" + String.valueOf((Object)blend)), (RenderSetup)RenderSetup.builder((RenderPipeline)renderPipeline2).texture("Sampler0", Identifier.of((String)"blacklist-client", (String)("textures/particles/" + spriteSet.texture))).translucent().build());
            }
            for (ParticleEmitter.SpriteSet spriteSet : ParticleEmitter.SpriteSet.values()) {
                Render3D.W[spriteSet.ordinal()][blend.ordinal()] = RenderLayer.of((String)("blacklist_soft_sprites_" + String.valueOf((Object)spriteSet) + "_" + String.valueOf((Object)blend)), (RenderSetup)RenderSetup.builder((RenderPipeline)renderPipeline3).texture("Sampler0", Identifier.of((String)"blacklist-client", (String)("textures/particles/" + spriteSet.texture))).translucent().build());
            }
            Render3D.a[blend.ordinal()] = RenderLayer.of((String)("blacklist_geometry_" + String.valueOf((Object)blend)), (RenderSetup)RenderSetup.builder((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)("geometry_" + blend.name().toLowerCase(Locale.ROOT)))).withBlend(blendFunction).withCull(false).build()).translucent().build());
        }
        A = new double[65];
        k = new double[65];
        for (int i = 0; i <= 64; ++i) {
            Render3D.A[i] = Math.cos((double)i * Math.PI / 32.0);
            Render3D.k[i] = Math.sin((double)i * Math.PI / 32.0);
        }
    }
}


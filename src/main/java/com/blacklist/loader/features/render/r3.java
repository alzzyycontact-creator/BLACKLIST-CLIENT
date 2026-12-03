/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.HandFlames
 *  com.blacklist.loader.HandFlames$Parameters
 *  com.blacklist.module.modules.render.FlameHands
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.ShaderManager
 *  com.blacklist.render.VisualClock
 *  org.joml.Matrix4f
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.HandFlames;
import com.blacklist.module.modules.render.FlameHands;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.VisualClock;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Random;
import java.util.random.RandomGenerator;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Arm;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class r3
implements HandFlames {
    public static final int c = 768;
    private static final Identifier r = Identifier.of("blacklist-client", "textures/particles/flame.png");
    private static final Identifier W = Identifier.of("blacklist-client", "textures/particles/flame_glow.png");
    private final l[] f = new l[]{new l(new Random()), new l(new Random())};
    private Object E;
    private Object d;
    private int m = -1;
    private boolean X;
    private Vec3d H;

    public void clear() {
        for (l l5 : this.f) {
            l5.clear();
        }
        this.d = null;
        this.E = null;
        this.H = null;
        this.X = false;
    }

    public void checkContext() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.E != minecraftClient.world || this.d != minecraftClient.player || this.m != PostEffects.resourceGeneration) {
            this.clear();
            this.E = minecraftClient.world;
            this.d = minecraftClient.player;
            this.m = PostEffects.resourceGeneration;
        }
        if (minecraftClient.player != null) {
            l[] lArray = minecraftClient.player.getEntityPos();
            if (this.H != null && this.H.squaredDistanceTo((Vec3d)lArray) > 64.0) {
                l[] lArray2 = this.f;
                int n2 = lArray2.length;
                for (int i2 = 0; i2 < n2; ++i2) {
                    l l5 = lArray2[i2];
                    l5.clear();
                }
                BlacklistLog.debug((String)"FlameHands", (String)"Cleared histories after player relocation", (Object[])new Object[0]);
            }
            this.H = lArray;
        }
        if (minecraftClient.player == null || minecraftClient.world == null || !minecraftClient.options.getPerspective().isFirstPerson()) {
            for (l l9 : this.f) {
                l9.clear();
            }
        }
    }

    public void capture(FlameHands flameHands, Arm arm, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, boolean bl) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.checkContext();
        l l5 = this.f[arm == Arm.field_6183 ? 0 : 1];
        if (!flameHands.includes(arm == minecraftClient.player.getMainArm(), bl)) {
            l5.clear();
            return;
        }
        if (this.X) {
            return;
        }
        try {
            u.b();
            Camera camera = minecraftClient.gameRenderer.getCamera();
            Vec3d vec3d = minecraftClient.player.getVelocity();
            Vector3f vector3f = new Vector3f((float)vec3d.x, (float)vec3d.y, (float)vec3d.z).rotate((Quaternionfc)new Quaternionf((Quaternionfc)camera.getRotation()).conjugate());
            HandFlames.Parameters parameters = flameHands.parameters();
            l5.m(VisualClock.time(), camera.getYaw(), camera.getPitch(), vector3f.x, vector3f.y, vector3f.z, bl, parameters);
            double[] dArray = l5.Q(matrixStack.peek().getPositionMatrix(), parameters);
            if (dArray.length == 0) {
                return;
            }
            orderedRenderCommandQueue.getBatchingQueue(2).submitCustom(new MatrixStack(), u.y(flameHands.renderMode.is("Glow")), (entry, vertexConsumer) -> r3.W(dArray, entry, vertexConsumer));
            RenderProfiler.count((String)"Flame hand particles", (long)(dArray.length / 6));
        }
        catch (RuntimeException runtimeException) {
            for (l l9 : this.f) {
                l9.clear();
            }
            this.X = true;
            BlacklistLog.error((String)"FlameHands", (String)"Hand particle submission failed; suspended until disable or resource reload", (Throwable)runtimeException);
        }
    }

    private static void W(double[] dArray, MatrixStack$Entry entry, VertexConsumer vertexConsumer) {
        for (int i2 = 0; i2 < dArray.length; i2 += 6) {
            float f2 = (float)dArray[i2];
            float f3 = (float)dArray[i2 + 1];
            float f4 = (float)dArray[i2 + 2];
            float f5 = (float)dArray[i2 + 3] * 0.5f;
            float f6 = (float)dArray[i2 + 4];
            float f7 = (float)Math.cos(f6) * f5;
            float f8 = (float)Math.sin(f6) * f5;
            int n2 = (int)dArray[i2 + 5];
            r3.H(vertexConsumer, entry, f2 - f7 - f8, f3 + f7 - f8, f4, n2, 0.0f, 1.0f);
            r3.H(vertexConsumer, entry, f2 + f7 - f8, f3 + f7 + f8, f4, n2, 1.0f, 1.0f);
            r3.H(vertexConsumer, entry, f2 + f7 + f8, f3 - f7 + f8, f4, n2, 1.0f, 0.0f);
            r3.H(vertexConsumer, entry, f2 - f7 + f8, f3 - f7 - f8, f4, n2, 0.0f, 0.0f);
        }
    }

    private static void H(VertexConsumer vertexConsumer, MatrixStack$Entry entry, float f2, float f3, float f4, int n2, float f5, float f6) {
        vertexConsumer.vertex(entry, f2, f3, f4).color(n2).texture(f5, f6);
    }

    public static float I(float f2) {
        float f3 = f2 % 360.0f;
        return f3 >= 180.0f ? f3 - 360.0f : (f3 < -180.0f ? f3 + 360.0f : f3);
    }

    public static int q(double d2, HandFlames.Parameters parameters) {
        return switch (parameters.colorMode()) {
            case "Gradient" -> r3.x(parameters.primary(), parameters.secondary(), (float)(Math.sin(d2 * 3.0) * 0.5 + 0.5));
            case "Rainbow" -> Color.HSBtoRGB((float)(d2 % 4.0 / 4.0), 1.0f, 1.0f);
            default -> parameters.primary();
        };
    }

    public static int x(int n2, int n3, float f2) {
        float f3 = Math.clamp(f2, 0.0f, 1.0f);
        int n4 = 0;
        for (int i2 = 0; i2 <= 24; i2 += 8) {
            n4 |= Math.round((float)(n2 >>> i2 & 0xFF) * (1.0f - f3) + (float)(n3 >>> i2 & 0xFF) * f3) << i2;
        }
        return n4;
    }

    public static final class l {
        private final RandomGenerator P;
        private final ArrayList<p> A = new ArrayList();
        private double z = Double.NaN;
        private double j;
        private float C;
        private float h;

        public l(RandomGenerator randomGenerator) {
            this.P = randomGenerator;
        }

        public int l() {
            return this.A.size();
        }

        public void clear() {
            this.A.clear();
            this.z = Double.NaN;
            this.j = 0.0;
        }

        public void m(double d2, float f2, float f3, float f4, float f5, float f6, boolean bl, HandFlames.Parameters parameters) {
            if (!Double.isFinite(d2)) {
                this.clear();
                return;
            }
            if (!Double.isFinite(this.z) || d2 < this.z || d2 - this.z > 0.25) {
                this.clear();
                this.z = d2;
                this.C = f2;
                this.h = f3;
                return;
            }
            float f7 = (float)Math.clamp(d2 - this.z, 0.0, 0.05);
            if (f7 <= 0.0f) {
                return;
            }
            this.z = d2;
            float f8 = r3.I(f2 - this.C);
            float f9 = f3 - this.h;
            this.C = f2;
            this.h = f3;
            float f10 = parameters.inertia();
            float f11 = -f8 * f10 * 0.008f - f4 * f10 * 0.15f;
            float f12 = f9 * f10 * 0.008f - f5 * f10 * 0.15f + parameters.buoyancy() * 0.012f;
            float f13 = -f6 * f10 * 0.15f;
            float f14 = f7 * 60.0f;
            float f15 = (float)Math.pow(0.86, f14);
            float f16 = parameters.turbulence() * 0.008f;
            for (int i2 = 0; i2 < this.A.size(); ++i2) {
                p p2 = this.A.get(i2);
                if (d2 - p2.e >= (double)p2.I) {
                    this.A.remove(i2--);
                    continue;
                }
                p2.c += p2.B * f14;
                p2.Q += p2.W * f14;
                p2.H += p2.k * f14;
                p2.B = (p2.B + (f11 + this.c(-f16, f16)) * f14) * f15;
                p2.W = (p2.W + (f12 + this.c(-f16, f16) * 0.5f) * f14) * f15;
                p2.k = (p2.k + (f13 + this.c(-f16, f16)) * f14) * f15;
                p2.w += p2.y * f7;
            }
            this.j += (double)f7;
            double d3 = 1.0 / (double)parameters.density();
            while (this.j + 1.0E-8 >= d3) {
                this.j = Math.max(0.0, this.j - d3);
                float f17 = this.P.nextFloat();
                float f18 = bl ? 0.45f : 0.15f;
                float f19 = bl ? 0.06f : 0.04f;
                p p3 = new p();
                p3.c = this.c(-f19, f19);
                p3.Q = f17 * f18 + this.c(-0.015f, 0.015f);
                p3.H = -f17 * f18 * 0.35f + this.c(-0.015f, 0.015f);
                p3.B = this.c(-0.001f, 0.001f);
                p3.W = this.c(0.003f, 0.008f);
                p3.k = this.c(-0.001f, 0.001f);
                p3.l = parameters.size() * this.c(0.7f, 1.3f) * (1.0f - f17 * 0.4f);
                p3.I = Math.max(0.1f, parameters.lifetime() * this.c(0.8f, 1.2f));
                p3.e = d2;
                p3.t = r3.q(d2, parameters);
                p3.w = this.c(0.0f, 360.0f);
                p3.y = this.c(-90.0f, 90.0f);
                if (this.A.size() >= 768) {
                    this.A.removeFirst();
                }
                this.A.add(p3);
            }
        }

        private float c(float f2, float f3) {
            return f2 + (f3 - f2) * this.P.nextFloat();
        }

        public double[] Q(Matrix4f matrix4f, HandFlames.Parameters parameters) {
            double[] dArray = new double[this.A.size() * 6];
            int n2 = 0;
            for (p p2 : this.A) {
                Vector3f vector3f = new Vector3f(p2.c, p2.Q, p2.H);
                matrix4f.transformPosition(vector3f);
                float f2 = (float)Math.clamp((this.z - p2.e) / (double)p2.I, 0.0, 1.0);
                int n3 = parameters.colorMode().equals("Gradient") ? r3.x(p2.t, parameters.secondary(), f2) : p2.t;
                int n4 = Math.round((float)(n3 >>> 24) * (1.0f - f2));
                dArray[n2++] = vector3f.x;
                dArray[n2++] = vector3f.y;
                dArray[n2++] = vector3f.z;
                dArray[n2++] = p2.l;
                dArray[n2++] = (float)Math.toRadians(p2.w);
                dArray[n2++] = n3 & 0xFFFFFF | n4 << 24;
            }
            return dArray;
        }
    }

    private static final class u {
        private static final RenderPipeline R = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET).withLocation(Identifier.of("blacklist-client", "flame_hands")).withFragmentShader(Identifier.of("blacklist-client", "particle/sprite")).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(false).withBlend(BlendFunction.LIGHTNING).withCull(false).build();
        private static int j = -1;
        private static final RenderLayer u = com.blacklist.loader.features.render.r3.u.l("bloom", r);
        private static final RenderLayer A = com.blacklist.loader.features.render.r3.u.l("glow", W);

        private u() {
        }

        private static RenderLayer l(String string, Identifier identifier) {
            return RenderLayer.of("blacklist_flame_hand_" + string, RenderSetup.builder(R).texture("Sampler0", identifier).build());
        }

        private static RenderLayer y(boolean bl) {
            return bl ? A : u;
        }

        private static void b() {
            if (j == PostEffects.resourceGeneration) {
                return;
            }
            ShaderManager.check((RenderPipeline)R);
            j = PostEffects.resourceGeneration;
            BlacklistLog.debug((String)"FlameHands", (String)"Reference additive sprite material validated for resource generation {}", (Object[])new Object[]{j});
        }
    }

    private static final class p {
        float c;
        float Q;
        float H;
        float B;
        float W;
        float k;
        float l;
        float I;
        float w;
        float y;
        double e;
        int t;

        private p() {
        }
    }
}


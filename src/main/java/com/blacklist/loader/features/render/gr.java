/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.FontManager
 *  com.blacklist.render.Gpu
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.PreparedRenderType
 *  com.blacklist.render.RenderBatch
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.ShaderManager
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.b7;
import com.blacklist.loader.features.render.b_;
import com.blacklist.loader.features.render.g3;
import com.blacklist.loader.features.render.g6;
import com.blacklist.loader.features.render.n;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.PreparedRenderType;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.font.TextDrawable;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class gr
implements AutoCloseable,
TextRenderer.GlyphDrawer {
    private static final double o = 0.55;
    private static final int j = 0xF000F0;
    private static final int M = 256;
    private static final Comparator<o> X = Comparator.comparingDouble((o o2) -> o2.e).reversed();
    private final o[] S = new o[256];
    private final o[] d = new o[256];
    private int n;
    private static final double T = 0.01890625;
    private final LinkedHashMap<String, l> A = new LinkedHashMap(64, 0.75f, true);
    private final Matrix4f u = new Matrix4f();
    private final Matrix4f m = new Matrix4f();
    private q v;
    private int x;
    private int P;
    private float y;
    private boolean O;
    private final Quaternionf k = new Quaternionf();
    private final Vector3f r = new Vector3f();
    private final g3 h = new g3();
    private final b_[] p = new b_[96];
    private final double[] s = new double[96];
    private final RenderPipeline[][] w = new RenderPipeline[3][2];
    private RenderBatch L;
    private TextRenderer f;
    private int q = -1;
    private int Z = -1;
    private int K;
    private boolean g;
    private int R;

    public void d(g6 g62, CameraRenderState cameraRenderState) {
        this.R = this.y(g62, cameraRenderState);
    }

    public void J(List<s> list, CameraRenderState cameraRenderState) {
        this.l();
        if (this.g && this.Z == PostEffects.resourceGeneration) {
            return;
        }
        try {
            this.u();
            this.r(list, cameraRenderState);
        }
        catch (RuntimeException runtimeException) {
            this.f(runtimeException);
        }
    }

    private void r(List<s> list, CameraRenderState cameraRenderState) {
        for (s s10 : list) {
            if (this.n == 256) break;
            if (s10 == null || s10.Y() == null || s10.Y().isBlank() || !Double.isFinite(s10.I()) || !Double.isFinite(s10.N()) || !Double.isFinite(s10.W()) || !Double.isFinite(s10.B()) || s10.B() <= 0.0 || s10.c() >>> 24 == 0 || s10.r() && (!Float.isFinite(s10.V()) || !Float.isFinite(s10.o()) || !Float.isFinite(s10.U()) || !Float.isFinite(s10.C()) || s10.V() * s10.V() + s10.o() * s10.o() + s10.U() * s10.U() + s10.C() * s10.C() < 1.0E-4f)) continue;
            l l5 = this.P(s10.Y());
            o o2 = this.S[this.n];
            if (o2 == null) {
                this.S[this.n] = o2 = new o();
            }
            o2.h = s10;
            o2.K = l5;
            double d2 = s10.I() - cameraRenderState.pos.x;
            double d3 = s10.N() - cameraRenderState.pos.y;
            double d4 = s10.W() - cameraRenderState.pos.z;
            o2.e = d2 * d2 + d3 * d3 + d4 * d4;
            this.d[this.n++] = o2;
        }
        Arrays.sort(this.d, 0, this.n, X);
    }

    private void l() {
        for (int i2 = 0; i2 < this.n; ++i2) {
            this.d[i2].h = null;
            this.d[i2].K = null;
            this.d[i2] = null;
        }
        this.n = 0;
    }

    public void L(MatrixStack matrixStack, CameraRenderState cameraRenderState, boolean bl) {
        this.r(matrixStack, cameraRenderState, bl, true, 1.0);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void r(MatrixStack matrixStack, CameraRenderState cameraRenderState, boolean bl, boolean bl2, double d2) {
        if (this.n == 0 || this.g || this.L == null) {
            return;
        }
        try {
            this.K = bl ? 1 : 0;
            this.r.set(0.0f, 0.0f, -1.0f).rotate((Quaternionfc)cameraRenderState.orientation);
            for (int i2 = 0; i2 < this.n; ++i2) {
                double d3;
                double d4;
                double d5;
                o o2 = this.d[i2];
                s s10 = o2.h;
                l l5 = o2.K;
                double d6 = s10.I() - cameraRenderState.pos.x;
                if (d6 * (double)this.r.x + (d5 = s10.N() - cameraRenderState.pos.y) * (double)this.r.y + (d4 = s10.W() - cameraRenderState.pos.z) * (double)this.r.z < -(d3 = Math.hypot(l5.u + 12, l5.D + 8) * 0.01890625 * s10.B())) continue;
                this.u.set((Matrix4fc)matrixStack.peek().getPositionMatrix()).translate((float)d6, (float)d5, (float)d4);
                this.i(s10, (Quaternionfc)cameraRenderState.orientation);
                float f2 = (float)(0.01890625 * Math.min(32.0, s10.B()));
                this.u.scale(f2, -f2, f2).translate(0.0f, -l5.X, 0.0f);
                this.v = s10.P();
                this.P = l5.u;
                this.y = (float)l5.D / 9.0f;
                if (bl2) {
                    this.u.translate(1.0f, 1.0f, -0.03f);
                    this.h.V = this.x = ColorUtil.alpha((int)-15724520, (double)((double)(s10.c() >>> 24) / 255.0 * 0.65 * d2));
                    this.O = true;
                    l5.a.draw(this);
                    this.u.translate(-1.0f, -1.0f, 0.03f);
                }
                this.h.V = this.x = ColorUtil.alpha((int)s10.c(), (double)((double)(s10.c() >>> 24) / 255.0 * d2));
                this.O = false;
                l5.a.draw(this);
            }
            this.L.draw(this::H);
        }
        catch (RuntimeException runtimeException) {
            this.f(runtimeException);
        }
        finally {
            this.h.M = null;
            this.v = null;
        }
    }

    private boolean A(TextDrawable textDrawable) {
        double d2;
        q q2 = this.v;
        float f2 = (textDrawable.getEffectiveMinX() + textDrawable.getEffectiveMaxX()) * 0.5f;
        float f3 = (textDrawable.getEffectiveMinY() + textDrawable.getEffectiveMaxY()) * 0.5f;
        double d3 = this.P <= 0 ? 0.0 : Math.clamp(((double)f2 + (double)this.P * 0.5) / (double)this.P, 0.0, 1.0);
        double d4 = 1.0;
        double d5 = 0.0;
        double d6 = 0.0;
        double d7 = 0.0;
        double d8 = 0.0;
        double d9 = 1.0;
        double d10 = this.y;
        if (q2.c() != 0) {
            d4 = Math.clamp((q2.o() - d3 * 0.55) / 0.44999999999999996, 0.0, 1.0);
            d5 = Math.clamp((q2.A() - d3 * 0.4) / 0.6, 0.0, 1.0);
            d2 = 1.0 - Math.pow(1.0 - d4, 3.0);
            if (q2.c() == 3) {
                double var23_14 = gr.q(d4);
                double d11 = Math.sin(d3 * 91.7 + 1.3) * 0.55;
                d7 = d10 * 9.0 * (-12.0 * (1.0 - var23_14) + 14.0 * d5 * d5);
                d8 = d11 * (1.0 - var23_14) + d11 * 1.6 * d5;
            } else if (q2.c() == 1) {
                double var23_14 = 1.0 + 2.2 * Math.pow(d4 - 1.0, 3.0) + 1.2 * Math.pow(d4 - 1.0, 2.0);
                d7 = d10 * (7.0 * (1.0 - d2) + 0.7 * Math.sin(q2.Q() * 2.4 - d3 * 6.0) * d2 - 10.0 * d5 * d5);
                d6 = d10 * (d3 - 0.5) * 8.0 * d5 * d5;
                d8 = (d3 - 0.5) * 0.6 * d5;
                d9 = (0.4 + 0.6 * var23_14) * (1.0 - 0.3 * d5);
            } else {
                d6 = d10 * -6.0 * (1.0 - d2);
                d7 = d10 * (1.4 * Math.sin(q2.Q() * 3.0 - d3 * 7.0) * d2 + 7.0 * d5 * d5);
            }
        }
        double d12 = q2.c() == 3 ? (d4 <= 0.0 ? 0.0 : com.blacklist.loader.features.render.n.T(d4 * 5.0)) * (1.0 - com.blacklist.loader.features.render.n.T(d5 * 1.15)) : (d2 = com.blacklist.loader.features.render.n.T(d4) * (1.0 - com.blacklist.loader.features.render.n.T(d5)));
        if (d2 < 0.00392156862745098) {
            return false;
        }
        int n2 = this.x;
        if (!this.O && q2.U() >>> 24 != 0) {
            double d13 = 0.5 - 0.5 * Math.cos(d3 * 2.4 - q2.Q() * 1.2);
            n2 = ColorUtil.mix((int)n2, (int)(q2.U() & 0xFFFFFF | n2 & 0xFF000000), (double)(d13 * 0.85));
        }
        this.h.V = ColorUtil.fade((int)n2, (double)d2);
        this.m.set((Matrix4fc)this.u).translate(f2 + (float)d6, f3 + (float)d7, 0.0f).rotateZ((float)d8).scale((float)d9).translate(-f2, -f3, 0.0f);
        return true;
    }

    public static double q(double d2) {
        d2 = Math.clamp(d2, 0.0, 1.0);
        double d3 = 7.5625;
        double d4 = 2.75;
        if (d2 < 1.0 / d4) {
            return d3 * d2 * d2;
        }
        if (d2 < 2.0 / d4) {
            return d3 * (d2 -= 1.5 / d4) * d2 + 0.75;
        }
        if (d2 < 2.5 / d4) {
            return d3 * (d2 -= 2.25 / d4) * d2 + 0.9375;
        }
        return d3 * (d2 -= 2.625 / d4) * d2 + 0.984375;
    }

    private void i(s s10, Quaternionfc quaternionfc) {
        this.u.rotate((Quaternionfc)(s10.r() ? this.k.set(s10.V(), s10.o(), s10.U(), s10.C()).normalize() : quaternionfc));
    }

    private void f(RuntimeException runtimeException) {
        this.g = true;
        this.l();
        this.A.clear();
        if (this.L != null) {
            this.L.close();
            this.L = null;
        }
        BlacklistLog.error((String)"WorldText", (String)"World label stage failed; isolated until resource reload or re-enable", (Throwable)runtimeException);
    }

    private void u() {
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        if (this.f != textRenderer || this.q != FontManager.layoutGeneration()) {
            this.A.clear();
            this.f = textRenderer;
            this.q = FontManager.layoutGeneration();
        }
        if (this.Z != PostEffects.resourceGeneration) {
            this.A.clear();
            this.g = false;
            this.Z = PostEffects.resourceGeneration;
            for (int i2 = 0; i2 < 3; ++i2) {
                for (int i3 = 0; i3 < 2; ++i3) {
                    RenderPipeline.Builder builder = ShaderManager.copy((RenderPipeline)(i3 == 1 ? RenderPipelines.RENDERTYPE_TEXT_INTENSITY : RenderPipelines.RENDERTYPE_TEXT)).withLocation(Identifier.of("blacklist-client", "world_text_" + i2 + "_" + i3)).withVertexShader(Gpu.vertexShader((RenderPipeline)RenderPipelines.RENDERTYPE_TEXT)).withFragmentShader(Identifier.of("blacklist-client", "world_text")).withCull(false).withDepthBias(0.0f, 0.0f).withDepthTestFunction(i2 == 1 ? DepthTestFunction.NO_DEPTH_TEST : (i2 == 2 ? DepthTestFunction.GREATER_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST)).withDepthWrite(false);
                    if (i3 == 1) {
                        builder.withShaderDefine("IS_GRAYSCALE");
                    }
                    this.w[i2][i3] = builder.build();
                    ShaderManager.check((RenderPipeline)this.w[i2][i3]);
                }
            }
            BlacklistLog.info((String)"WorldText", (String)"World glyph pipelines ready: normal, through walls, soft occlusion", (Object[])new Object[0]);
        }
        if (this.L == null) {
            this.L = new RenderBatch();
        }
    }

    private l P(String string) {
        TextRenderer.GlyphDrawable glyphDrawable;
        l l5 = this.A.get(string);
        if (l5 != null) {
            return l5;
        }
        Text text2 = FontManager.worldText((String)string);
        int n2 = this.f.getWidth(text2);
        ScreenRect screenRect = (glyphDrawable = this.f.prepare(text2.asOrderedText(), (float)(-n2) / 2.0f, 0.0f, -1, false, false, 0)).getScreenRect();
        l l9 = new l(glyphDrawable, n2, screenRect == null ? 32 : screenRect.height(), screenRect == null ? 16.0f : (float)screenRect.getTop() + (float)screenRect.height() / 2.0f);
        if (this.A.size() >= 256) {
            this.A.remove(this.A.keySet().iterator().next());
        }
        this.A.put(string, l9);
        return l9;
    }

    public boolean i() {
        return !this.g;
    }

    public int m(String string) {
        if (string.isEmpty()) {
            return 0;
        }
        this.u();
        return this.P((String)string).u;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void R(MatrixStack matrixStack, CameraRenderState cameraRenderState, g6 g62, b7 b72, boolean bl) {
        if (this.g && this.Z == PostEffects.resourceGeneration) {
            return;
        }
        if (bl && (!b72.z || b72.L <= 0.0)) {
            return;
        }
        long l5 = RenderProfiler.begin();
        try {
            this.u();
            int n2 = this.R;
            if (b72.G == b7.s.C) {
                this.K = 2;
                this.K(matrixStack, cameraRenderState, g62, b72, bl, n2, 0.18);
            }
            this.K = b72.G == b7.s.z ? 1 : 0;
            this.K(matrixStack, cameraRenderState, g62, b72, bl, n2, 1.0);
        }
        catch (RuntimeException runtimeException) {
            this.g = true;
            if (this.L != null) {
                this.L.close();
                this.L = null;
            }
            this.A.clear();
            BlacklistLog.error((String)"WorldText", (String)"World text render failed; isolated until resource reload or re-enable", (Throwable)runtimeException);
        }
        finally {
            this.h.M = null;
            RenderProfiler.end((String)"WorldText", (long)l5);
        }
    }

    private int y(g6 g62, CameraRenderState cameraRenderState) {
        int n2 = 0;
        double d2 = Math.sin(g62.N);
        double d3 = Math.cos(g62.N);
        Vec3d vec3d = cameraRenderState.pos;
        for (b_ b_2 : g62.G()) {
            if (!b_2.T || b_2.j < 0.00392156862745098) continue;
            double d4 = b_2.i + b_2.J;
            double d5 = b_2.A + b_2.P;
            double d6 = g62.c + d4 * d3 + d5 * d2 - vec3d.x;
            double d7 = g62.Y + b_2.z + b_2.G - vec3d.y;
            double d8 = g62.Q + d5 * d3 - d4 * d2 - vec3d.z;
            double d9 = d6 * d6 + d7 * d7 + d8 * d8;
            int i2;
            for (i2 = n2++; i2 > 0 && this.s[i2 - 1] < d9; --i2) {
                this.s[i2] = this.s[i2 - 1];
                this.p[i2] = this.p[i2 - 1];
            }
            this.s[i2] = d9;
            this.p[i2] = b_2;
        }
        return n2;
    }

    private void K(MatrixStack matrixStack, CameraRenderState cameraRenderState, g6 g62, b7 b72, boolean bl, int n2, double d2) {
        double d3 = Math.sin(g62.N);
        double d4 = Math.cos(g62.N);
        Vec3d vec3d = cameraRenderState.pos;
        this.r.set(0.0f, 0.0f, -1.0f).rotate((Quaternionfc)cameraRenderState.orientation);
        for (int i2 = 0; i2 < n2; ++i2) {
            b_ b_2 = this.p[i2];
            double d5 = Math.sqrt(this.s[i2]);
            if (d5 >= b72.R) continue;
            double d6 = b_2.j * b72.r * d2;
            if (b72.c) {
                double d7 = Math.min(b72.jV, b72.R - 0.1);
                d6 *= 1.0 - com.blacklist.loader.features.render.n.T((d5 - d7) / (b72.R - d7));
            }
            d6 *= com.blacklist.loader.features.render.n.T(d5 / 0.8);
            if (bl) {
                d6 *= b72.L;
            }
            int n3 = switch (b72.sV) {
                default -> throw new MatchException(null, null);
                case h -> b72.C;
                case k -> ColorUtil.mix((int)b72.C, (int)b72.H, (double)((Math.sin(b_2.V) + 1.0) * 0.5));
                case t -> ColorUtil.hsv((float)((float)((g62.W() * 0.035 + b_2.V / (Math.PI * 2)) % 1.0)), (float)0.45f, (float)1.0f);
            };
            n3 = ColorUtil.fade((int)n3, (double)d6);
            if (n3 >>> 24 < 1) continue;
            l l5 = this.P(b_2.d);
            double d8 = b_2.i + b_2.J;
            double d9 = b_2.A + b_2.P;
            double d10 = g62.c + d8 * d4 + d9 * d3 - vec3d.x;
            double d11 = g62.Y + b_2.z + b_2.G - vec3d.y;
            double d12 = g62.Q + d9 * d4 - d8 * d3 - vec3d.z;
            double d13 = Math.hypot(l5.u + 12, l5.D + 8) * 0.01890625 * b72.gV * (1.0 + b_2.c * b72.A) * b_2.X * 0.5;
            if (d10 * (double)this.r.x + d11 * (double)this.r.y + d12 * (double)this.r.z < -d13) continue;
            this.u.set((Matrix4fc)matrixStack.peek().getPositionMatrix()).translate((float)d10, (float)d11, (float)d12);
            switch (b72.q) {
                case a: {
                    this.u.rotate((Quaternionfc)cameraRenderState.orientation);
                    break;
                }
                case F: {
                    this.u.rotateY((float)Math.atan2(-d10, -d12));
                    break;
                }
                case l: {
                    this.u.rotateY((float)b_2.Q).rotateX((float)b_2.I);
                }
            }
            double d14 = b72.o == b7.f.W ? 0.0 : b_2.r;
            this.u.rotateZ((float)(b_2.u + d14));
            float f2 = (float)(0.01890625 * b72.gV * (1.0 + b_2.c * b72.A) * b_2.X);
            this.u.scale(f2, -f2, f2).translate(0.0f, -l5.X, 0.0f);
            if (b72.P && !bl) {
                this.u.translate(2.0f, 2.0f, -0.03f);
                this.h.V = ColorUtil.alpha((int)-15724520, (double)((double)(n3 >>> 24) / 255.0 * 0.5));
                l5.a.draw(this);
                this.u.translate(-2.0f, -2.0f, 0.03f);
            }
            this.h.V = n3;
            l5.a.draw(this);
        }
        this.L.draw(this::H);
    }

    private PreparedRenderType H(PreparedRenderType preparedRenderType) {
        int n2 = preparedRenderType.pipeline() == RenderPipelines.RENDERTYPE_TEXT_INTENSITY ? 1 : 0;
        return Gpu.withPipeline((PreparedRenderType)preparedRenderType, (RenderPipeline)this.w[this.K][n2]);
    }

    @Override
    public void drawGlyph(TextDrawable.DrawnGlyphRect drawnGlyphRect) {
        this.q(drawnGlyphRect);
    }

    @Override
    public void drawRectangle(TextDrawable textDrawable) {
        this.q(textDrawable);
    }

    private void q(TextDrawable textDrawable) {
        this.h.M = this.L.getBuffer(textDrawable.getRenderLayer(TextRenderer.TextLayerType.NORMAL));
        if (this.v == null) {
            textDrawable.render(this.u, this.h, 0xF000F0, false);
        } else if (this.A(textDrawable)) {
            textDrawable.render(this.m, this.h, 0xF000F0, false);
        }
    }

    public void endFrame() {
        if (this.L != null) {
            this.L.endFrame();
        }
    }

    @Override
    public void close() {
        this.A.clear();
        this.l();
        Arrays.fill(this.p, null);
        if (this.L != null) {
            this.L.close();
            this.L = null;
        }
        this.g = false;
        this.Z = -1;
    }

    private static final class o {
        s h;
        l K;
        double e;

        private o() {
        }
    }

    public static final class s {
        private final String B;
        private final double h;
        private final double Y;
        private final double t;
        private final double b;
        private final int g;
        private final float q;
        private final float W;
        private final float l;
        private final float a;
        private final boolean c;
        private final q e;

        public s(String string, double d2, double d3, double d4, double d5, int n2) {
            this(string, d2, d3, d4, d5, n2, 0.0f, 0.0f, 0.0f, 1.0f, false);
        }

        public s(String string, double d2, double d3, double d4, double d5, int n2, float f2, float f3, float f4, float f5, boolean bl) {
            this(string, d2, d3, d4, d5, n2, f2, f3, f4, f5, bl, null);
        }

        public s(String string, double d2, double d3, double d4, double d5, int n2, float f2, float f3, float f4, float f5, boolean bl, q q2) {
            this.B = string;
            this.h = d2;
            this.Y = d3;
            this.t = d4;
            this.b = d5;
            this.g = n2;
            this.q = f2;
            this.W = f3;
            this.l = f4;
            this.a = f5;
            this.c = bl;
            this.e = q2;
        }




        public String Y() {
            return this.B;
        }

        public double I() {
            return this.h;
        }

        public double N() {
            return this.Y;
        }

        public double W() {
            return this.t;
        }

        public double B() {
            return this.b;
        }

        public int c() {
            return this.g;
        }

        public float V() {
            return this.q;
        }

        public float o() {
            return this.W;
        }

        public float U() {
            return this.l;
        }

        public float C() {
            return this.a;
        }

        public boolean r() {
            return this.c;
        }

        public q P() {
            return this.e;
        }
    }

    private static final class l {
        private final TextRenderer.GlyphDrawable a;
        private final int u;
        private final int D;
        private final float X;

        private l(TextRenderer.GlyphDrawable glyphDrawable, int n2, int n3, float f2) {
            this.a = glyphDrawable;
            this.u = n2;
            this.D = n3;
            this.X = f2;
        }




        public TextRenderer.GlyphDrawable x() {
            return this.a;
        }

        public int D() {
            return this.u;
        }

        public int e() {
            return this.D;
        }

        public float o() {
            return this.X;
        }
    }

    public static final class q {
        private final int L;
        private final double F;
        private final double k;
        private final double z;
        private final int i;
        public static final int W = 0;
        public static final int h = 1;
        public static final int f = 2;
        public static final int T = 3;
        public static final double a = 12.0;

        public q(int n2, double d2, double d3, double d4, int n3) {
            this.L = n2;
            this.F = d2;
            this.k = d3;
            this.z = d4;
            this.i = n3;
        }




        public int c() {
            return this.L;
        }

        public double o() {
            return this.F;
        }

        public double A() {
            return this.k;
        }

        public double Q() {
            return this.z;
        }

        public int U() {
            return this.i;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$DrawMode
 *  com.mojang.blaze3d.vertex.VertexFormatElement
 *  net.minecraft.client.util.Window
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.texture.TextureSetup
 *  net.minecraft.client.gui.render.state.SimpleGuiElementRenderState
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.gl.SimpleFramebuffer
 *  net.minecraft.client.gui.ScreenRect
 */
package com.blacklist.gui;

import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.streamproof.StreamProofRuntime;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.util.Window;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.ScreenRect;

public final class ClickGuiExit {
    private static final VertexFormat K = VertexFormat.builder().add("Position", VertexFormatElement.POSITION).add("UV0", VertexFormatElement.UV0).add("Color", VertexFormatElement.COLOR).add("UV1", VertexFormatElement.UV1).add("UV2", VertexFormatElement.UV2).build();
    private static final RenderPipeline O = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.GUI_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)"gui_exit_snapshot")).withVertexShader(Identifier.of((String)"blacklist-client", (String)"gui/snapshot")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"gui/snapshot")).withSampler("Sampler0").withVertexFormat(K, VertexFormat.DrawMode.QUADS).build();
    static final double DURATION_FACTOR = 2.0;
    static final double CRT_FACTOR = 1.6;
    private static SimpleFramebuffer S;
    private static boolean F;
    private static int Y;
    private final String N;
    private final long w;
    private final double z;
    private final List<Window> q;
    private final List<Piece> D = new ArrayList<Piece>();
    private boolean c;

    private ClickGuiExit(String string, List<Window> list, int n) {
        this.N = string;
        this.q = List.copyOf(list);
        this.w = System.nanoTime();
        this.z = (double)n * (string.equals("CRT") ? 1.6 : 2.0) * 1000000.0;
        Random random = new Random(this.w);
        for (int i = 0; i < list.size(); ++i) {
            this.o(i, list.get(i), random);
        }
    }

    static ClickGuiExit begin(String string, List<Window> list, int n) {
        if (list.isEmpty() || !ClickGuiExit.t()) {
            return null;
        }
        BlacklistLog.info("GUI", "{} close effect over {} window(s), {} ms", string, list.size(), Math.round((double)n * (string.equals("CRT") ? 1.6 : 2.0)));
        return new ClickGuiExit(string, list, n);
    }

    private static boolean t() {
        if (Y != PostEffects.resourceGeneration) {
            ClickGuiExit.close();
            Y = PostEffects.resourceGeneration;
            F = false;
        }
        if (F) {
            return false;
        }
        try {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (S == null || ClickGuiExit.S.textureWidth != framebuffer.textureWidth || ClickGuiExit.S.textureHeight != framebuffer.textureHeight) {
                ClickGuiExit.close();
                ShaderManager.check(O);
                S = new SimpleFramebuffer("Blacklist ClickGUI exit", framebuffer.textureWidth, framebuffer.textureHeight, false);
            }
            if (!StreamProofRuntime.copyInterfaceTo((Framebuffer)S)) {
                PostEffects.copyScene((Framebuffer)S);
            }
            return true;
        }
        catch (RuntimeException runtimeException) {
            F = true;
            ClickGuiExit.close();
            BlacklistLog.error("GUI", "Close effect unavailable; ClickGUI plays its reverse motion until resource reload", runtimeException);
            return false;
        }
    }

    double progress() {
        return Math.clamp((double)(System.nanoTime() - this.w) / this.z, 0.0, 1.0);
    }

    boolean done() {
        return this.progress() >= 1.0;
    }

    public static void close() {
        if (S != null) {
            S.delete();
            S = null;
        }
    }

    void draw(DrawContext drawContext) {
        Object object;
        if (S == null) {
            return;
        }
        double d = this.progress();
        net.minecraft.client.util.Window window2 = MinecraftClient.getInstance().getWindow();
        float f = window2.getScaleFactor();
        float f2 = ClickGuiExit.S.textureWidth;
        float f3 = ClickGuiExit.S.textureHeight;
        TextureSetup textureSetup2 = TextureSetup.of((GpuTextureView)S.getColorAttachmentView(), (GpuSampler)RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
        ArrayList<Quad> arrayList = new ArrayList<Quad>();
        float f4 = Float.MAX_VALUE;
        float f5 = Float.MAX_VALUE;
        float f6 = -3.4028235E38f;
        float f7 = -3.4028235E38f;
        for (Piece piece : this.D) {
            float[] pts = piece.at(this, d);
            if (pts == null) continue;
            Window window = this.q.get(piece.window);
            float f8 = window.x + window.width / 2.0f;
            float f9 = window.y + window.height / 2.0f;
            Quad quad = new Quad(new float[16], pts[8], window);
            for (int i = 0; i < 4; ++i) {
                quad.data[i * 4] = pts[i * 2];
                quad.data[i * 4 + 1] = pts[i * 2 + 1];
                quad.data[i * 4 + 2] = piece.xs[i] - f8;
                quad.data[i * 4 + 3] = piece.ys[i] - f9;
                f4 = Math.min(f4, pts[i * 2]);
                f5 = Math.min(f5, pts[i * 2 + 1]);
                f6 = Math.max(f6, pts[i * 2]);
                f7 = Math.max(f7, pts[i * 2 + 1]);
            }
            arrayList.add(quad);
        }
        if (!this.c) {
            this.c = true;
            BlacklistLog.debug("GUI", "{} close effect drawing {} of {} pieces at {}", this.N, arrayList.size(), this.D.size(), String.format(Locale.ROOT, "%.2f", d));
        }
        if (!arrayList.isEmpty()) {
            int n = (int)Math.floor(f4);
            int n2 = (int)Math.floor(f5);
            object = new ScreenRect(n, n2, (int)Math.ceil(f6) - n + 1, (int)Math.ceil(f7) - n2 + 1);
            drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Shards(textureSetup2, List.copyOf(arrayList), f, f2, f3, (ScreenRect)object));
        }
        if (this.N.equals("CRT")) {
            this.l(drawContext, d);
        }
    }

    private void l(DrawContext drawContext, double d) {
        double d2 = Math.min(1.0, d / 0.55);
        double d3 = 0.9 * d2 * (1.0 - ClickGuiExit.a(0.85, 1.0, d));
        if (d3 < 0.01) {
            return;
        }
        for (Window window : this.q) {
            float[] fArray = ClickGuiExit.H(d);
            float f = window.x + window.width / 2.0f;
            float f2 = window.y + window.height / 2.0f;
            float f3 = window.width * fArray[0];
            float f4 = Math.max(1.0f, window.height * fArray[1]);
            RoundedUi.round(drawContext, f - f3 / 2.0f, f2 - f4 / 2.0f, f3, f4, Math.min(window.radius, Math.min(f3, f4) / 2.0f), ColorUtil.alpha(-1, d3));
        }
    }

    private static float[] H(double d) {
        double d2 = Math.min(1.0, d / 0.55);
        float f = (float)(1.0 - Animation.Ease.CUBIC_IN.apply(d2) * 0.99);
        float f2 = d < 0.55 ? 1.0f : (float)Math.max(0.003, 1.0 - Animation.Ease.CUBIC_IN.apply((d - 0.55) / 0.45));
        return new float[]{f2, f};
    }

    private static double a(double d, double d2, double d3) {
        double d4 = Math.clamp((d3 - d) / (d2 - d), 0.0, 1.0);
        return d4 * d4 * (3.0 - 2.0 * d4);
    }

    private void o(int n, Window window, Random random) {
        switch (this.N) {
            case "Shatter": {
                this.P(n, window, random);
                break;
            }
            case "Slice": {
                int n2 = 7;
                for (int i = 0; i < n2; ++i) {
                    float f = window.y + window.height * (float)i / (float)n2;
                    float f2 = window.y + window.height * (float)(i + 1) / (float)n2;
                    this.D.add(new Piece(n, new float[]{window.x, window.x, window.x + window.width, window.x + window.width}, new float[]{f, f2, f2, f}, i % 2 == 0 ? -1.0f : 1.0f, (float)i - (float)(n2 - 1) / 2.0f, 0.0f, 0.06f * (float)i, random.nextFloat()));
                }
                break;
            }
            case "Crumble": 
            case "Implode": {
                float f = Math.max(18.0f, Math.min(window.width, window.height) / (float)(this.N.equals("Crumble") ? 9 : 6));
                int n3 = Math.max(2, Math.round(window.width / f));
                int n4 = Math.max(2, Math.round(window.height / f));
                for (int i = 0; i < n4; ++i) {
                    for (int j = 0; j < n3; ++j) {
                        float f3 = window.x + window.width * (float)j / (float)n3;
                        float f4 = window.x + window.width * (float)(j + 1) / (float)n3;
                        float f5 = window.y + window.height * (float)i / (float)n4;
                        float f6 = window.y + window.height * (float)(i + 1) / (float)n4;
                        float f7 = this.N.equals("Crumble") ? 0.42f * (1.0f - ((float)i + 0.5f) / (float)n4) + 0.12f * random.nextFloat() : 0.22f * random.nextFloat();
                        this.D.add(new Piece(n, new float[]{f3, f3, f4, f4}, new float[]{f5, f6, f6, f5}, random.nextFloat() - 0.5f, random.nextFloat() - 0.5f, random.nextFloat() * 2.0f - 1.0f, f7, random.nextFloat()));
                    }
                }
                break;
            }
            default: {
                this.D.add(new Piece(n, new float[]{window.x, window.x, window.x + window.width, window.x + window.width}, new float[]{window.y, window.y + window.height, window.y + window.height, window.y}, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
            }
        }
    }

    private void P(int n, Window window, Random random) {
        int n2 = Math.clamp((long)Math.round(5.0f * window.width / Math.max(1.0f, window.height)), 3, 9);
        int n3 = 5;
        float[][] fArray = new float[n3 + 1][n2 + 1];
        float[][] fArray2 = new float[n3 + 1][n2 + 1];
        float f = window.width / (float)n2;
        float f2 = window.height / (float)n3;
        for (int i = 0; i <= n3; ++i) {
            for (int j = 0; j <= n2; ++j) {
                boolean bl = i > 0 && i < n3 && j > 0 && j < n2;
                fArray[i][j] = window.x + (float)j * f + (bl ? (random.nextFloat() - 0.5f) * 0.64f * f : 0.0f);
                fArray2[i][j] = window.y + (float)i * f2 + (bl ? (random.nextFloat() - 0.5f) * 0.64f * f2 : 0.0f);
            }
        }
        float f3 = window.x + window.width * (0.4f + 0.2f * random.nextFloat());
        float f4 = window.y + window.height * (0.4f + 0.2f * random.nextFloat());
        float f5 = (float)Math.hypot(window.width, window.height) / 2.0f;
        for (int i = 0; i < n3; ++i) {
            for (int j = 0; j < n2; ++j) {
                int[][] nArrayArray;
                int[][] nArrayArray2;
                float[][] fArrayArray = new float[][]{{fArray[i][j], fArray2[i][j]}, {fArray[i + 1][j], fArray2[i + 1][j]}, {fArray[i + 1][j + 1], fArray2[i + 1][j + 1]}, {fArray[i][j + 1], fArray2[i][j + 1]}};
                if (random.nextBoolean()) {
                    int[][] nArrayArray3 = new int[2][];
                    nArrayArray3[0] = new int[]{0, 1, 2};
                    nArrayArray2 = nArrayArray3;
                    nArrayArray3[1] = new int[]{0, 2, 3};
                } else {
                    int[][] nArrayArray4 = new int[2][];
                    nArrayArray4[0] = new int[]{0, 1, 3};
                    nArrayArray2 = nArrayArray4;
                    nArrayArray4[1] = new int[]{1, 2, 3};
                }
                for (int[] nArray : nArrayArray = nArrayArray2) {
                    float[] fArray3 = new float[]{fArrayArray[nArray[0]][0], fArrayArray[nArray[1]][0], fArrayArray[nArray[2]][0], fArrayArray[nArray[2]][0]};
                    float[] fArray4 = new float[]{fArrayArray[nArray[0]][1], fArrayArray[nArray[1]][1], fArrayArray[nArray[2]][1], fArrayArray[nArray[2]][1]};
                    float f6 = (fArray3[0] + fArray3[1] + fArray3[2]) / 3.0f;
                    float f7 = f6 - f3;
                    float[] fArray5 = fArray4;
                    float f8 = (fArray5[0] + fArray5[1] + fArray5[2]) / 3.0f;
                    float f9 = f8 - f4;
                    float f10 = (float)Math.hypot(f7, f9);
                    if (f10 < 0.001f) {
                        f7 = random.nextFloat() - 0.5f;
                        f9 = -0.5f;
                        f10 = (float)Math.hypot(f7, f9);
                    }
                    this.D.add(new Piece(n, fArray3, fArray5, f7 / f10, f9 / f10, random.nextFloat() * 2.0f - 1.0f, 0.18f * Math.min(1.0f, f10 / f5), random.nextFloat()));
                }
            }
        }
    }

    static {
        Y = -1;
    }

    record Window(float x, float y, float width, float height, float radius) {
    }

    private record Piece(int window, float[] xs, float[] ys, float dirX, float dirY, float spin, float delay, float speed) {
        float[] at(ClickGuiExit clickGuiExit, double d) {
            float f;
            float f2;
            double d2 = Math.clamp((d - (double)this.delay) / Math.max(0.001, (double)(1.0f - this.delay)), 0.0, 1.0);
            Window window = clickGuiExit.q.get(this.window);
            float f3 = 0.0f;
            float f4 = 0.0f;
            int n = this.xs[2] == this.xs[3] && this.ys[2] == this.ys[3] ? 3 : 4;
            for (int i = 0; i < n; ++i) {
                f3 += this.xs[i] / (float)n;
                f4 += this.ys[i] / (float)n;
            }
            float f5 = 0.0f;
            float f6 = 0.0f;
            float f7 = 0.0f;
            float f8 = 1.0f;
            double d3 = 1.0;
            float f9 = Math.max(window.width, window.height);
            switch (clickGuiExit.N) {
                case "Shatter": {
                    float f10 = (float)(Animation.Ease.CUBIC_OUT.apply(d2) * (0.35 + 0.45 * (double)this.speed) * (double)f9 * 0.9);
                    f5 = this.dirX * f10;
                    f6 = this.dirY * f10 + (float)(d2 * d2 * (double)window.height * 0.9);
                    f7 = (float)((double)this.spin * 2.4 * d2);
                    f8 = (float)(1.0 - 0.25 * d2);
                    d3 = 1.0 - ClickGuiExit.a(0.55, 1.0, d2);
                    break;
                }
                case "Crumble": {
                    double d4 = d2 * d2;
                    f5 = (float)((double)this.dirX * 1.2 * (double)(this.xs[3] - this.xs[0]) * d2);
                    f6 = (float)(d4 * ((double)window.height * 0.9 + 60.0));
                    f7 = (float)((double)this.spin * 1.4 * d2);
                    d3 = 1.0 - ClickGuiExit.a(0.6, 1.0, d2);
                    break;
                }
                case "Slice": {
                    f5 = (float)((double)this.dirX * Animation.Ease.CUBIC_IN.apply(d2) * (double)window.width * 0.75);
                    f6 = (float)((double)(this.dirY * 4.0f) * d2);
                    d3 = 1.0 - ClickGuiExit.a(0.35, 1.0, d2);
                    break;
                }
                case "Implode": {
                    double d5 = Animation.Ease.CUBIC_IN.apply(d2);
                    f2 = window.x + window.width / 2.0f;
                    f = window.y + window.height / 2.0f;
                    double d6 = d5 * 1.6;
                    float f11 = (float)((double)(f3 - f2) * (1.0 - d5));
                    float f12 = (float)((double)(f4 - f) * (1.0 - d5));
                    float f13 = (float)((double)f11 * Math.cos(d6) - (double)f12 * Math.sin(d6));
                    float f14 = (float)((double)f11 * Math.sin(d6) + (double)f12 * Math.cos(d6));
                    f5 = f2 + f13 - f3;
                    f6 = f + f14 - f4;
                    f7 = (float)(d6 + (double)this.spin * 0.6 * d5);
                    f8 = (float)(1.0 - d5);
                    d3 = 1.0 - ClickGuiExit.a(0.5, 1.0, d2);
                    break;
                }
                default: {
                    float[] fArray = ClickGuiExit.H(d);
                    float f15 = window.x + window.width / 2.0f;
                    float f16 = window.y + window.height / 2.0f;
                    float[] fArray2 = new float[9];
                    for (int i = 0; i < 4; ++i) {
                        fArray2[i * 2] = f15 + (this.xs[i] - f15) * fArray[0];
                        fArray2[i * 2 + 1] = f16 + (this.ys[i] - f16) * fArray[1];
                    }
                    fArray2[8] = (float)(1.0 - ClickGuiExit.a(0.85, 1.0, d));
                    return fArray2[8] <= 0.002f ? null : fArray2;
                }
            }
            if (d3 <= 0.002 || f8 <= 0.002f) {
                return null;
            }
            float f17 = (float)Math.cos(f7);
            float f18 = (float)Math.sin(f7);
            float[] fArray = new float[9];
            for (int i = 0; i < 4; ++i) {
                f2 = (this.xs[i] - f3) * f8;
                f = (this.ys[i] - f4) * f8;
                fArray[i * 2] = f3 + f5 + f2 * f17 - f * f18;
                fArray[i * 2 + 1] = f4 + f6 + f2 * f18 + f * f17;
            }
            fArray[8] = (float)d3;
            return fArray;
        }
    }

    private record Quad(float[] data, float alpha, Window window) {
    }

    private static final class Shards
   
    implements SimpleGuiElementRenderState {
        private final TextureSetup textureSetup;
        private final List<Quad> quads;
        private final float guiScale;
        private final float textureWidth;
        private final float textureHeight;
        private final ScreenRect bounds;

        private Shards(TextureSetup textureSetup2, List<Quad> list, float f, float f2, float f3, ScreenRect screenRect) {
            this.textureSetup = textureSetup2;
            this.quads = list;
            this.guiScale = f;
            this.textureWidth = f2;
            this.textureHeight = f3;
            this.bounds = screenRect;
        }

        public RenderPipeline pipeline() {
            return O;
        }

        public ScreenRect scissorArea() {
            return null;
        }

        public void setupVertices(VertexConsumer vertexConsumer) {
            for (Quad quad : this.quads) {
                Window window = quad.window;
                float f = window.x() + window.width() / 2.0f;
                float f2 = window.y() + window.height() / 2.0f;
                int n = Math.clamp((long)Math.round(quad.alpha * 255.0f), 0, 255) << 24 | 0xFFFFFF;
                for (int i = 0; i < 4; ++i) {
                    float f3 = quad.data[i * 4 + 2];
                    float f4 = quad.data[i * 4 + 3];
                    float f5 = (f + f3) * this.guiScale / this.textureWidth;
                    float f6 = 1.0f - (f2 + f4) * this.guiScale / this.textureHeight;
                    vertexConsumer.vertex(quad.data[i * 4], quad.data[i * 4 + 1], window.radius()).texture(f5, f6).color(n).overlay(Shards.fixed(f3), Shards.fixed(f4)).light(Shards.fixed(window.width() / 2.0f), Shards.fixed(window.height() / 2.0f));
                }
            }
        }

        private static int fixed(float f) {
            return Math.clamp((long)Math.round(f * 16.0f), Short.MIN_VALUE, Short.MAX_VALUE);
        }




        public TextureSetup textureSetup() {
            return this.textureSetup;
        }

        public List<Quad> quads() {
            return this.quads;
        }

        public float guiScale() {
            return this.guiScale;
        }

        public float textureWidth() {
            return this.textureWidth;
        }

        public float textureHeight() {
            return this.textureHeight;
        }

        public ScreenRect bounds() {
            return this.bounds;
        }
    }
}


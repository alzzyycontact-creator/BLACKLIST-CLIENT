/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  com.mojang.blaze3d.vertex.VertexFormatElement
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.texture.TextureSetup
 *  net.minecraft.client.gui.render.state.SimpleGuiElementRenderState
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.gui.ScreenRect
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.GlassUi;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.UiOpacity;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

public final class RoundedUi {
    private static boolean o;
    private static boolean g;
    private static boolean P;
    private static boolean V;
    private static boolean O;
    private static boolean l;
    public static final int RING_PIXELS = 2;
    private static final VertexFormat d;
    private static final VertexFormat r;
    private static final VertexFormat T;
    private static boolean H;
    private static boolean M;
    private static boolean E;
    public static final float SIZE_UNIT = 64.0f;
    private static boolean D;
    private static boolean W;
    private static boolean S;
    private static boolean t;
    private static boolean b;

    private RoundedUi() {
    }

    public static boolean shape(RenderPipeline renderPipeline) {
        return renderPipeline == Pipeline.SHAPE || renderPipeline == Pipeline.RIM || renderPipeline == Pipeline.RING || renderPipeline == Pipeline.GLOW || renderPipeline == Pipeline.SWEEP || renderPipeline == Pipeline.RIPPLE;
    }

    public static RenderPipeline sized(RenderPipeline renderPipeline) {
        if (!RoundedUi.shape(renderPipeline) || renderPipeline == Pipeline.RIPPLE) {
            return null;
        }
        D = true;
        if (renderPipeline == Pipeline.SWEEP) {
            return t ? Pipeline.SWEEP_SIZED : null;
        }
        if (!W) {
            return null;
        }
        return renderPipeline == Pipeline.SHAPE ? Pipeline.SHAPE_SIZED : (renderPipeline == Pipeline.RIM ? Pipeline.RIM_SIZED : (renderPipeline == Pipeline.RING ? Pipeline.RING_SIZED : Pipeline.GLOW_SIZED));
    }

    public static void prepare() {
        if (o && !g && !P) {
            try {
                ShaderManager.check(Pipeline.SHAPE);
                ShaderManager.check(Pipeline.RIM);
                ShaderManager.check(Pipeline.RING);
                ShaderManager.check(Pipeline.GLOW);
                g = true;
                BlacklistLog.info("UI", "Smooth GUI/HUD fills, one-pixel rims, focus rings and soft glows ready; native batching and clipping retained", new Object[0]);
            }
            catch (RuntimeException runtimeException) {
                P = true;
                BlacklistLog.error("UI", "Rounded shape pipeline unavailable; smooth texture fallback until resource reload", runtimeException);
            }
        }
        if (V && g && !O && !l) {
            try {
                ShaderManager.check(Pipeline.SWEEP);
                O = true;
                BlacklistLog.info("UI", "Selected-card contour light ready", new Object[0]);
            }
            catch (RuntimeException runtimeException) {
                l = true;
                BlacklistLog.error("UI", "Contour light pipeline unavailable; the selected card keeps its accent contour until resource reload", runtimeException);
            }
        }
        if (H && g && !M && !E) {
            try {
                ShaderManager.check(Pipeline.RIPPLE);
                M = true;
                BlacklistLog.info("UI", "Rounded click ripples ready", new Object[0]);
            }
            catch (RuntimeException runtimeException) {
                E = true;
                BlacklistLog.error("UI", "Ripple pipeline unavailable; module cards show no click ripple until resource reload", runtimeException);
            }
        }
        if (D && g && !W && !S) {
            try {
                ShaderManager.check(Pipeline.SHAPE_SIZED);
                ShaderManager.check(Pipeline.RIM_SIZED);
                ShaderManager.check(Pipeline.RING_SIZED);
                ShaderManager.check(Pipeline.GLOW_SIZED);
                W = true;
                BlacklistLog.info("UI", "World Menu rounded shapes ready: split and clipped exactly on the panel", new Object[0]);
            }
            catch (RuntimeException runtimeException) {
                S = true;
                BlacklistLog.error("UI", "World Menu shape pipeline unavailable; panel shapes keep their four corners until resource reload", runtimeException);
            }
        }
        if (D && W && O && !t && !b) {
            try {
                ShaderManager.check(Pipeline.SWEEP_SIZED);
                t = true;
            }
            catch (RuntimeException runtimeException) {
                b = true;
                BlacklistLog.error("UI", "World Menu contour light pipeline unavailable; it keeps its four corners until resource reload", runtimeException);
            }
        }
    }

    public static void reload() {
        E = false;
        M = false;
        l = false;
        O = false;
        P = false;
        g = false;
        b = false;
        t = false;
        S = false;
        W = false;
    }

    public static void round(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, int n) {
        if (f3 <= 0.0f || f4 <= 0.0f) {
            return;
        }
        float f6 = Math.clamp(f5, 0.0f, Math.min(f3, f4) * 0.5f);
        if (f6 == 0.0f && f == (float)((int)f) && f2 == (float)((int)f2) && f3 == (float)((int)f3) && f4 == (float)((int)f4)) {
            Render2D.rect(drawContext, (int)f, (int)f2, (int)f3, (int)f4, n);
            return;
        }
        o = true;
        if (!g) {
            GlassUi.mask(drawContext, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), Math.max(1, Math.round(f6)), n);
            return;
        }
        int n2 = UiOpacity.color(n);
        if (n2 >>> 24 == 0) {
            return;
        }
        drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Shape((Matrix3x2fc)drawContext.getMatrices(), f, f2, f3, f4, RoundedUi.c(f6, f3, f4), n2, drawContext.scissorStack.peekLast()));
    }

    private static float c(float f, float f2, float f3) {
        return Math.min(Math.max(f, Math.max(0.5f, Math.max(f2, f3) / 1000.0f)), Math.min(f2, f3) * 0.5f);
    }

    public static void gradient(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, int n, int n2) {
        if (f3 <= 0.0f || f4 <= 0.0f) {
            return;
        }
        if (n == n2) {
            RoundedUi.round(drawContext, f, f2, f3, f4, f5, n);
            return;
        }
        float f6 = Math.clamp(f5, 0.0f, Math.min(f3, f4) * 0.5f);
        if (f6 == 0.0f && f == (float)((int)f) && f2 == (float)((int)f2) && f3 == (float)((int)f3) && f4 == (float)((int)f4)) {
            Render2D.gradient(drawContext, (int)f, (int)f2, (int)f3, (int)f4, n, n2);
            return;
        }
        f6 = RoundedUi.c(f6, f3, f4);
        o = true;
        if (!g) {
            GlassUi.mask(drawContext, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), Math.max(1, Math.round(f6)), ColorUtil.mix(n, n2, 0.5));
            return;
        }
        n = UiOpacity.color(n);
        n2 = UiOpacity.color(n2);
        if (n >>> 24 == 0 && n2 >>> 24 == 0) {
            return;
        }
        drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Shape((Matrix3x2fc)drawContext.getMatrices(), f, f2, f3, f4, f6, n, n2, drawContext.scissorStack.peekLast()));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void horizontalGradient(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, int n, int n2) {
        if (f3 <= 0.0f || f4 <= 0.0f) {
            return;
        }
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f, f2 + f4).rotate(-1.5707964f);
            RoundedUi.gradient(drawContext, 0.0f, 0.0f, f4, f3, f5, n, n2);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    public static void rim(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, int n, int n2) {
        if (f3 <= 0.0f || f4 <= 0.0f) {
            return;
        }
        float f6 = Math.clamp(f5, 0.5f, Math.max(0.5f, Math.min(f3, f4) * 0.5f));
        o = true;
        if (!g) {
            GlassUi.maskRim(drawContext, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), Math.max(1, Math.round(f6)), n);
            return;
        }
        n = UiOpacity.color(n);
        n2 = UiOpacity.color(n2);
        if (n >>> 24 == 0 && n2 >>> 24 == 0) {
            return;
        }
        drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Shape((Matrix3x2fc)drawContext.getMatrices(), f, f2, f3, f4, f6, n, n2, true, drawContext.scissorStack.peekLast()));
    }

    public static void ring(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, int n) {
        if (f3 <= 0.0f || f4 <= 0.0f) {
            return;
        }
        float f6 = Math.clamp(f5, 0.5f, Math.max(0.5f, Math.min(f3, f4) * 0.5f));
        o = true;
        if (!g) {
            GlassUi.maskRim(drawContext, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), Math.max(1, Math.round(f6)), n);
            return;
        }
        if ((n = UiOpacity.color(n)) >>> 24 == 0) {
            return;
        }
        drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Shape((Matrix3x2fc)new Matrix3x2f((Matrix3x2fc)drawContext.getMatrices()), f, f2, f3, f4, f6, n, n, true, true, drawContext.scissorStack.peekLast(), Shape.bounds((Matrix3x2fc)drawContext.getMatrices(), f, f2, f3, f4, drawContext.scissorStack.peekLast())));
    }

    public static void glow(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, float f6, int n, int n2) {
        if (f3 <= 0.0f || f4 <= 0.0f || f6 <= 0.0f) {
            return;
        }
        float f7 = Math.clamp(f5, 0.5f, Math.max(0.5f, Math.min(f3, f4) * 0.5f));
        o = true;
        if (!g) {
            return;
        }
        n = UiOpacity.color(n);
        n2 = UiOpacity.color(n2);
        if (n >>> 24 == 0 && n2 >>> 24 == 0) {
            return;
        }
        float f8 = f6 + 1.0f;
        drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Shape((Matrix3x2fc)new Matrix3x2f((Matrix3x2fc)drawContext.getMatrices()), f, f2, f3, f4, f7, n, n2, false, false, f8, drawContext.scissorStack.peekLast(), Shape.bounds((Matrix3x2fc)drawContext.getMatrices(), f, f2, f3, f4, f8, drawContext.scissorStack.peekLast())));
    }

    public static void sweep(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, float f6, double d, int n) {
        if (f3 <= 0.0f || f4 <= 0.0f) {
            return;
        }
        float f7 = Math.clamp(f5, 0.5f, Math.max(0.5f, Math.min(f3, f4) * 0.5f));
        o = true;
        V = true;
        if (!O) {
            return;
        }
        if ((n = UiOpacity.color(n)) >>> 24 == 0) {
            return;
        }
        float f8 = Math.max(0.0f, f6) + 1.0f;
        drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Shape((Matrix3x2fc)new Matrix3x2f((Matrix3x2fc)drawContext.getMatrices()), f, f2, f3, f4, f7, n, n, false, false, f8, (float)(d - Math.floor(d)), drawContext.scissorStack.peekLast(), Shape.bounds((Matrix3x2fc)drawContext.getMatrices(), f, f2, f3, f4, f8, drawContext.scissorStack.peekLast())));
    }

    public static void ripple(DrawContext drawContext, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int n) {
        if (f3 <= 0.0f || f4 <= 0.0f || f8 <= 0.0f) {
            return;
        }
        float f9 = RoundedUi.c(Math.clamp(f5, 0.0f, Math.min(f3, f4) * 0.5f), f3, f4);
        o = true;
        H = true;
        if (!M) {
            return;
        }
        if ((n = UiOpacity.color(n)) >>> 24 == 0) {
            return;
        }
        drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Ripple((Matrix3x2fc)new Matrix3x2f((Matrix3x2fc)drawContext.getMatrices()), f, f2, f3, f4, f9, (f6 - f - f3 / 2.0f) / f9, (f7 - f2 - f4 / 2.0f) / f9, f8 / f9, n, drawContext.scissorStack.peekLast(), Shape.bounds((Matrix3x2fc)drawContext.getMatrices(), f, f2, f3, f4, drawContext.scissorStack.peekLast())));
    }

    static {
        d = VertexFormat.builder().add("Position", VertexFormatElement.POSITION).add("UV0", VertexFormatElement.UV0).add("Color", VertexFormatElement.COLOR).add("UV1", VertexFormatElement.UV1).build();
        r = VertexFormat.builder().add("Position", VertexFormatElement.POSITION).add("Color", VertexFormatElement.COLOR).add("UV0", VertexFormatElement.UV0).add("UV2", VertexFormatElement.UV2).add("UV1", VertexFormatElement.UV1).build();
        T = VertexFormat.builder().add("Position", VertexFormatElement.POSITION).add("UV0", VertexFormatElement.UV0).add("Color", VertexFormatElement.COLOR).add("UV1", VertexFormatElement.UV1).add("UV2", VertexFormatElement.UV2).build();
    }

    private static final class Pipeline {
        static final RenderPipeline SHAPE = Pipeline.b(0, false);
        static final RenderPipeline RIM = Pipeline.b(1, false);
        static final RenderPipeline RING = Pipeline.b(2, false);
        static final RenderPipeline GLOW = Pipeline.b(-1, false);
        static final RenderPipeline SWEEP = Pipeline.M(false);
        static final RenderPipeline RIPPLE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.GUI_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)"gui_rounded_ripple")).withVertexShader(Identifier.of((String)"blacklist-client", (String)"gui/rounded")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"gui/rounded")).withVertexFormat(T, VertexFormat.class_5596.field_27382).withShaderDefine("BLACKLIST_UI_RIPPLE").build();
        static final RenderPipeline SHAPE_SIZED = Pipeline.b(0, true);
        static final RenderPipeline RIM_SIZED = Pipeline.b(1, true);
        static final RenderPipeline RING_SIZED = Pipeline.b(2, true);
        static final RenderPipeline GLOW_SIZED = Pipeline.b(-1, true);
        static final RenderPipeline SWEEP_SIZED = Pipeline.M(true);

        private Pipeline() {
        }

        private static RenderPipeline M(boolean bl) {
            RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.GUI_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)(bl ? "gui_rounded_sweep_sized" : "gui_rounded_sweep"))).withVertexShader(Identifier.of((String)"blacklist-client", (String)"gui/rounded")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"gui/rounded")).withVertexFormat(bl ? r : VertexFormats.POSITION_COLOR_TEXTURE_LIGHT, VertexFormat.class_5596.field_27382).withShaderDefine("BLACKLIST_UI_SWEEP");
            if (bl) {
                builder.withShaderDefine("BLACKLIST_UI_SIZED");
            }
            return builder.build();
        }

        private static RenderPipeline b(int n, boolean bl) {
            String string = n < 0 ? "gui_rounded_glow" : (n == 0 ? "gui_rounded" : (n == 1 ? "gui_rounded_rim" : "gui_rounded_ring"));
            RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.GUI_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)(bl ? string + "_sized" : string))).withVertexShader(Identifier.of((String)"blacklist-client", (String)"gui/rounded")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"gui/rounded")).withVertexFormat(bl ? d : VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.class_5596.field_27382);
            if (n < 0) {
                builder.withShaderDefine("BLACKLIST_UI_GLOW");
            }
            if (n > 0) {
                builder.withShaderDefine("BLACKLIST_UI_RIM");
            }
            if (n > 1) {
                builder.withShaderDefine("BLACKLIST_UI_RIM_WIDTH", (float)n);
            }
            if (bl) {
                builder.withShaderDefine("BLACKLIST_UI_SIZED");
            }
            return builder.build();
        }
    }

    public static final class Shape
   
    implements SimpleGuiElementRenderState {
        private final Matrix3x2fc pose;
        private final float x;
        private final float y;
        private final float width;
        private final float height;
        private final float radius;
        private final int color;
        private final int bottomColor;
        private final boolean rim;
        private final boolean ring;
        private final float padding;
        private final float sweep;
        private final ScreenRect scissorArea;
        private final ScreenRect bounds;

        public Shape(Matrix3x2fc matrix3x2fc, float f, float f2, float f3, float f4, float f5, int n, int n2, boolean bl, boolean bl2, float f6, ScreenRect screenRect, ScreenRect screenRect2) {
            this(matrix3x2fc, f, f2, f3, f4, f5, n, n2, bl, bl2, f6, -1.0f, screenRect, screenRect2);
        }

        public Shape(Matrix3x2fc matrix3x2fc, float f, float f2, float f3, float f4, float f5, int n, int n2, boolean bl, boolean bl2, ScreenRect screenRect, ScreenRect screenRect2) {
            this(matrix3x2fc, f, f2, f3, f4, f5, n, n2, bl, bl2, 1.0f, screenRect, screenRect2);
        }

        public Shape(Matrix3x2fc matrix3x2fc, float f, float f2, float f3, float f4, float f5, int n, ScreenRect screenRect) {
            this(matrix3x2fc, f, f2, f3, f4, f5, n, n, screenRect);
        }

        public Shape(Matrix3x2fc matrix3x2fc, float f, float f2, float f3, float f4, float f5, int n, int n2, ScreenRect screenRect) {
            this(matrix3x2fc, f, f2, f3, f4, f5, n, n2, false, screenRect);
        }

        public Shape(Matrix3x2fc matrix3x2fc, float f, float f2, float f3, float f4, float f5, int n, int n2, boolean bl, ScreenRect screenRect) {
            this((Matrix3x2fc)new Matrix3x2f(matrix3x2fc), f, f2, f3, f4, f5, n, n2, bl, false, screenRect, Shape.bounds(matrix3x2fc, f, f2, f3, f4, screenRect));
        }

        public Shape(Matrix3x2fc matrix3x2fc, float f, float f2, float f3, float f4, float f5, int n, int n2, boolean bl, boolean bl2, float f6, float f7, ScreenRect screenRect, ScreenRect screenRect2) {
            this.pose = matrix3x2fc;
            this.x = f;
            this.y = f2;
            this.width = f3;
            this.height = f4;
            this.radius = f5;
            this.color = n;
            this.bottomColor = n2;
            this.rim = bl;
            this.ring = bl2;
            this.padding = f6;
            this.sweep = f7;
            this.scissorArea = screenRect;
            this.bounds = screenRect2;
        }

        static ScreenRect bounds(Matrix3x2fc matrix3x2fc, float f, float f2, float f3, float f4, ScreenRect screenRect) {
            return Shape.bounds(matrix3x2fc, f, f2, f3, f4, 1.0f, screenRect);
        }

        static ScreenRect bounds(Matrix3x2fc matrix3x2fc, float f, float f2, float f3, float f4, float f5, ScreenRect screenRect) {
            int n = (int)Math.floor(f - f5);
            int n2 = (int)Math.floor(f2 - f5);
            int n3 = (int)Math.ceil(f + f3 + f5);
            int n4 = (int)Math.ceil(f2 + f4 + f5);
            ScreenRect screenRect2 = new ScreenRect(n, n2, n3 - n, n4 - n2).transformEachVertex(matrix3x2fc);
            return screenRect == null ? screenRect2 : screenRect.intersection(screenRect2);
        }

        public boolean glow() {
            return this.padding > 1.0f;
        }

        public boolean contourLight() {
            return this.sweep >= 0.0f;
        }

        public RenderPipeline comp_4055() {
            return this.contourLight() ? Pipeline.SWEEP : (this.glow() ? Pipeline.GLOW : (this.ring ? Pipeline.RING : (this.rim ? Pipeline.RIM : Pipeline.SHAPE)));
        }

        public TextureSetup comp_4056() {
            return TextureSetup.empty();
        }

        public void setupVertices(VertexConsumer vertexConsumer) {
            float f = this.padding;
            float f2 = (this.width * 0.5f + f) / this.radius;
            float f3 = (this.height * 0.5f + f) / this.radius;
            this.vertex(vertexConsumer, this.x - f, this.y - f, -f2, -f3, this.color);
            this.vertex(vertexConsumer, this.x - f, this.y + this.height + f, -f2, f3, this.bottomColor);
            this.vertex(vertexConsumer, this.x + this.width + f, this.y + this.height + f, f2, f3, this.bottomColor);
            this.vertex(vertexConsumer, this.x + this.width + f, this.y - f, f2, -f3, this.color);
        }

        private void vertex(VertexConsumer vertexConsumer, float f, float f2, float f3, float f4, int n) {
            VertexConsumer vertexConsumer2 = vertexConsumer.vertex(this.pose.m00() * f + this.pose.m10() * f2 + this.pose.m20(), this.pose.m01() * f + this.pose.m11() * f2 + this.pose.m21(), this.padding / this.radius).texture(f3, f4).color(n);
            if (this.contourLight()) {
                vertexConsumer2.light(Math.round(this.sweep * 32768.0f) & Short.MAX_VALUE, this.glow() ? 1 : 0);
            }
        }




        public Matrix3x2fc pose() {
            return this.pose;
        }

        public float x() {
            return this.x;
        }

        public float y() {
            return this.y;
        }

        public float width() {
            return this.width;
        }

        public float height() {
            return this.height;
        }

        public float radius() {
            return this.radius;
        }

        public int color() {
            return this.color;
        }

        public int bottomColor() {
            return this.bottomColor;
        }

        public boolean rim() {
            return this.rim;
        }

        public boolean ring() {
            return this.ring;
        }

        public float padding() {
            return this.padding;
        }

        public float sweep() {
            return this.sweep;
        }

        public ScreenRect comp_4069() {
            return this.scissorArea;
        }

        public ScreenRect comp_4274() {
            return this.bounds;
        }
    }

    public static final class Ripple
   
    implements SimpleGuiElementRenderState {
        private final Matrix3x2fc pose;
        private final float x;
        private final float y;
        private final float width;
        private final float height;
        private final float radius;
        private final float circleX;
        private final float circleY;
        private final float circle;
        private final int color;
        private final ScreenRect scissorArea;
        private final ScreenRect bounds;

        public Ripple(Matrix3x2fc matrix3x2fc, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int n, ScreenRect screenRect, ScreenRect screenRect2) {
            this.pose = matrix3x2fc;
            this.x = f;
            this.y = f2;
            this.width = f3;
            this.height = f4;
            this.radius = f5;
            this.circleX = f6;
            this.circleY = f7;
            this.circle = f8;
            this.color = n;
            this.scissorArea = screenRect;
            this.bounds = screenRect2;
        }

        public RenderPipeline comp_4055() {
            return Pipeline.RIPPLE;
        }

        public TextureSetup comp_4056() {
            return TextureSetup.empty();
        }

        public void setupVertices(VertexConsumer vertexConsumer) {
            float f = 1.0f;
            float f2 = (this.width * 0.5f + f) / this.radius;
            float f3 = (this.height * 0.5f + f) / this.radius;
            this.vertex(vertexConsumer, this.x - f, this.y - f, -f2, -f3);
            this.vertex(vertexConsumer, this.x - f, this.y + this.height + f, -f2, f3);
            this.vertex(vertexConsumer, this.x + this.width + f, this.y + this.height + f, f2, f3);
            this.vertex(vertexConsumer, this.x + this.width + f, this.y - f, f2, -f3);
        }

        private void vertex(VertexConsumer vertexConsumer, float f, float f2, float f3, float f4) {
            vertexConsumer.vertex(this.pose.m00() * f + this.pose.m10() * f2 + this.pose.m20(), this.pose.m01() * f + this.pose.m11() * f2 + this.pose.m21(), 1.0f / this.radius).texture(f3, f4).color(this.color).overlay(Ripple.fixed(this.circleX), Ripple.fixed(this.circleY)).light(Ripple.fixed(this.circle), 0);
        }

        private static int fixed(float f) {
            return Math.clamp((long)Math.round(f * 64.0f), Short.MIN_VALUE, Short.MAX_VALUE);
        }




        public Matrix3x2fc pose() {
            return this.pose;
        }

        public float x() {
            return this.x;
        }

        public float y() {
            return this.y;
        }

        public float width() {
            return this.width;
        }

        public float height() {
            return this.height;
        }

        public float radius() {
            return this.radius;
        }

        public float circleX() {
            return this.circleX;
        }

        public float circleY() {
            return this.circleY;
        }

        public float circle() {
            return this.circle;
        }

        public int color() {
            return this.color;
        }

        public ScreenRect comp_4069() {
            return this.scissorArea;
        }

        public ScreenRect comp_4274() {
            return this.bounds;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$DrawMode
 *  com.mojang.blaze3d.vertex.VertexFormatElement
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.texture.NativeImage$Format
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.texture.TextureSetup
 *  net.minecraft.client.gui.render.state.SimpleGuiElementRenderState
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.gui.ScreenRect
 *  org.joml.Matrix3x2fStack
 *  org.joml.Matrix3x2fc
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.UiFont;
import com.blacklist.render.UiOpacity;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix3x2fc;

public final class UiGoo {
    public static final float TEXELS = 5.0f;
    public static final float FIELD_MIN = -2.0f;
    public static final float FIELD_MAX = 14.0f;
    static final float PAD = 10.0f;
    public static final float DROP = 4.6f;
    public static final float MERGE = 5.0f;
    public static final float HALO = 5.2f;
    private static final int y = 24;
    private static boolean n;
    private static boolean U;
    private static boolean W;
    private static int F;
    private static final LinkedHashMap<String, Field> j;
    private static final double M = 1.0E20;

    private UiGoo() {
    }

    public static void prepare() {
        if (!n || U || W) {
            return;
        }
        try {
            ShaderManager.check(Pipeline.GOO);
            U = true;
            BlacklistLog.info("UI", "Menu label goo ready: letter distance fields with a pointer droplet; soft glow remains the fallback", new Object[0]);
        }
        catch (RuntimeException runtimeException) {
            W = true;
            BlacklistLog.error("UI", "Menu label goo pipeline unavailable; labels keep the soft glow until resource reload", runtimeException);
        }
    }

    public static void reload() {
        W = false;
        U = false;
    }

    public static void close() {
        for (Field field : j.values()) {
            field.close();
        }
        j.clear();
    }

    public static boolean draw(DrawContext drawContext, String string, FontManager.Weight weight, float f, float f2, double d, double d2, double d3, int n, double d4, float f3) {
        int n2;
        Field field;
        UiGoo.n = true;
        if (!U || string.isBlank()) {
            return false;
        }
        int n3 = UiOpacity.color(ColorUtil.alpha(n | 0xFF000000, d4));
        if (n3 >>> 24 == 0 || Math.max(d, d3) <= 0.004) {
            return true;
        }
        try {
            field = UiGoo.Z(string, weight);
        }
        catch (RuntimeException runtimeException) {
            W = true;
            UiGoo.close();
            BlacklistLog.error("UI", "Menu label goo field failed; labels keep the soft glow until resource reload", runtimeException);
            return false;
        }
        if (field == null) {
            return false;
        }
        float f4 = field.originX;
        float f5 = field.originY;
        float f6 = f4 + (float)field.width / field.perUnit;
        float f7 = f5 + (float)field.height / field.perUnit;
        if (d2 > 0.0) {
            float f8 = (float)((double)4.6f * d2) + 5.0f + 5.2f;
            f4 = Math.min(f4, f - f8);
            f5 = Math.min(f5, f2 - f8);
            f6 = Math.max(f6, f + f8);
            f7 = Math.max(f7, f2 + f8);
        }
        Matrix3x2fStack matrix3x2fStack = drawContext.getMatrices();
        float[] fArray = new float[8];
        float[] fArray2 = new float[8];
        float[][] fArrayArray = new float[][]{{f4, f5}, {f4, f7}, {f6, f7}, {f6, f5}};
        for (n2 = 0; n2 < 4; ++n2) {
            float f9 = fArrayArray[n2][0];
            float f10 = fArrayArray[n2][1];
            fArray[n2 * 2] = matrix3x2fStack.m00() * f9 + matrix3x2fStack.m10() * f10 + matrix3x2fStack.m20();
            fArray[n2 * 2 + 1] = matrix3x2fStack.m01() * f9 + matrix3x2fStack.m11() * f10 + matrix3x2fStack.m21();
            fArray2[n2 * 2] = (f9 - field.originX) * field.perUnit;
            fArray2[n2 * 2 + 1] = (f10 - field.originY) * field.perUnit;
        }
        n2 = Math.round((float)Math.clamp(d, 0.0, 1.0) * 255.0f) | Math.round((float)Math.clamp(d3, 0.0, 1.0) * 127.0f) << 8;
        ScreenRect screenRect = drawContext.scissorStack.peekLast();
        ScreenRect screenRect2 = new ScreenRect((int)Math.floor(f4), (int)Math.floor(f5), (int)Math.ceil(f6 - f4) + 1, (int)Math.ceil(f7 - f5) + 1).transformEachVertex((Matrix3x2fc)matrix3x2fStack);
        GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Goo(TextureSetup.of((GpuTextureView)field.view, (GpuSampler)gpuSampler), fArray, fArray2, n3, UiGoo.T((f - field.originX) * field.perUnit), UiGoo.T((f2 - field.originY) * field.perUnit), Math.round((float)Math.clamp(d2, 0.0, 1.0) * 32767.0f), n2, f3, screenRect, screenRect == null ? screenRect2 : screenRect.intersection(screenRect2)));
        return true;
    }

    private static int T(float f) {
        return Math.clamp((long)Math.round(f * 4.0f), Short.MIN_VALUE, Short.MAX_VALUE);
    }

    private static Field Z(String string, FontManager.Weight weight) {
        GpuTextureView gpuTextureView;
        Object object;
        String string2;
        Field field;
        if (F != PostEffects.resourceGeneration) {
            UiGoo.close();
            F = PostEffects.resourceGeneration;
        }
        if ((field = j.get(string2 = weight.name() + "\n" + string)) != null) {
            return field;
        }
        long l = System.nanoTime();
        UiFont.Coverage coverage = UiFont.coverage(string, weight, 5.0f, (int)Math.ceil(50.0));
        if (coverage == null) {
            return null;
        }
        int n = coverage.width();
        int n2 = coverage.height();
        float[] fArray = UiGoo.signedDistance(coverage.alpha(), n, n2);
        GpuDevice gpuDevice = RenderSystem.getDevice();
        GpuTexture gpuTexture = gpuDevice.createTexture(() -> "Blacklist menu goo field", 5, TextureFormat.RGBA8, n, n2, 1, 1);
        try {
            NativeImage image = new NativeImage(NativeImage.Format.RGBA, n, n2, false);
            try {
                for (int i = 0; i < n2; ++i) {
                    for (int j = 0; j < n; ++j) {
                        image.setColorArgb(j, i, UiGoo.encode(fArray[i * n + j] / coverage.perUnit()));
                    }
                }
                gpuDevice.createCommandEncoder().writeToTexture(gpuTexture, image, 0, 0, 0, 0, n, n2, 0, 0);
                gpuTextureView = gpuDevice.createTextureView(gpuTexture);
            }
            finally {
                image.close();
            }
        }
        catch (RuntimeException runtimeException) {
            gpuTexture.close();
            throw runtimeException;
        }
        Field created = new Field(gpuTexture, gpuTextureView, n, n2, coverage.originX(), coverage.originY(), coverage.perUnit());
        j.put(string2, created);
        if (j.size() > 24) {
            Map.Entry<String, Field> entry = j.entrySet().iterator().next();
            entry.getValue().close();
            j.remove(entry.getKey());
        }
        BlacklistLog.debug("UI", "Goo field for \"{}\": {}x{} texels in {} ms", string, n, n2, (double)Math.round((double)(System.nanoTime() - l) / 100000.0) / 10.0);
        return created;
    }

    public static int encode(float f) {
        float f2 = Math.clamp((f - -2.0f) / 16.0f, 0.0f, 1.0f);
        int n = Math.round(f2 * 65535.0f);
        return 0xFF000000 | n >>> 8 << 16 | (n & 0xFF) << 8;
    }

    public static float decode(int n) {
        float f = (float)(n >>> 16 & 0xFF) / 255.0f;
        float f2 = (float)(n >>> 8 & 0xFF) / 255.0f;
        float f3 = f * 0.99610895f + f2 * 0.0038910506f;
        return -2.0f + f3 * 16.0f;
    }

    public static float[] signedDistance(int[] nArray, int n, int n2) {
        int n3 = n * n2;
        double[] dArray = new double[n3];
        double[] dArray2 = new double[n3];
        for (int i = 0; i < n3; ++i) {
            double d = (double)nArray[i] / 255.0;
            if (d >= 1.0) {
                dArray[i] = 0.0;
                dArray2[i] = 1.0E20;
                continue;
            }
            if (d <= 0.0) {
                dArray[i] = 1.0E20;
                dArray2[i] = 0.0;
                continue;
            }
            double d2 = 0.5 - d;
            dArray[i] = d2 > 0.0 ? d2 * d2 : 0.0;
            dArray2[i] = d2 < 0.0 ? d2 * d2 : 0.0;
        }
        UiGoo.s(dArray, n, n2);
        UiGoo.s(dArray2, n, n2);
        float[] fArray = new float[n3];
        for (int i = 0; i < n3; ++i) {
            fArray[i] = (float)(Math.sqrt(dArray[i]) - Math.sqrt(dArray2[i]));
        }
        return fArray;
    }

    private static void s(double[] dArray, int n, int n2) {
        int n3;
        int n4 = Math.max(n, n2);
        double[] dArray2 = new double[n4];
        double[] dArray3 = new double[n4 + 1];
        int[] nArray = new int[n4];
        for (n3 = 0; n3 < n; ++n3) {
            UiGoo.R(dArray, n3, n, n2, dArray2, nArray, dArray3);
        }
        for (n3 = 0; n3 < n2; ++n3) {
            UiGoo.R(dArray, n3 * n, 1, n, dArray2, nArray, dArray3);
        }
    }

    private static void R(double[] dArray, int n, int n2, int n3, double[] dArray2, int[] nArray, double[] dArray3) {
        int n4;
        for (n4 = 0; n4 < n3; ++n4) {
            dArray2[n4] = dArray[n + n4 * n2];
        }
        n4 = 0;
        nArray[0] = 0;
        dArray3[0] = -1.0E20;
        dArray3[1] = 1.0E20;
        int n5 = 1;
        while (n5 < n3) {
            int n6;
            double d;
            while ((d = (dArray2[n5] - dArray2[n6 = nArray[n4]] + (double)n5 * (double)n5 - (double)n6 * (double)n6) / (2.0 * (double)(n5 - n6))) <= dArray3[n4] && --n4 > -1) {
            }
            nArray[++n4] = n5++;
            dArray3[n4] = d;
            dArray3[n4 + 1] = 1.0E20;
        }
        n4 = 0;
        for (n5 = 0; n5 < n3; ++n5) {
            while (dArray3[n4 + 1] < (double)n5) {
                ++n4;
            }
            int n7 = nArray[n4];
            dArray[n + n5 * n2] = dArray2[n7] + (double)(n5 - n7) * (double)(n5 - n7);
        }
    }

    static {
        F = -1;
        j = new LinkedHashMap(16, 0.75f, true);
    }

    private static final class Pipeline {
        static final VertexFormat FORMAT = VertexFormat.builder().add("Position", VertexFormatElement.POSITION).add("UV0", VertexFormatElement.UV0).add("Color", VertexFormatElement.COLOR).add("UV1", VertexFormatElement.UV1).add("UV2", VertexFormatElement.UV2).build();
        static final RenderPipeline GOO = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)"gui_goo")).withVertexShader(Identifier.of((String)"blacklist-client", (String)"gui/goo")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"gui/goo")).withVertexFormat(FORMAT, VertexFormat.DrawMode.QUADS).build();

        private Pipeline() {
        }
    }

    private record Field(GpuTexture texture, GpuTextureView view, int width, int height, float originX, float originY, float perUnit) {
        void close() {
            this.view.close();
            this.texture.close();
        }
    }

    private static final class Goo
   
    implements SimpleGuiElementRenderState {
        private final TextureSetup textureSetup;
        private final float[] corners;
        private final float[] texels;
        private final int color;
        private final int dropX;
        private final int dropY;
        private final int drop;
        private final int amounts;
        private final float clock;
        private final ScreenRect scissorArea;
        private final ScreenRect bounds;

        private Goo(TextureSetup textureSetup2, float[] fArray, float[] fArray2, int n, int n2, int n3, int n4, int n5, float f, ScreenRect screenRect, ScreenRect screenRect2) {
            this.textureSetup = textureSetup2;
            this.corners = fArray;
            this.texels = fArray2;
            this.color = n;
            this.dropX = n2;
            this.dropY = n3;
            this.drop = n4;
            this.amounts = n5;
            this.clock = f;
            this.scissorArea = screenRect;
            this.bounds = screenRect2;
        }

        public RenderPipeline pipeline() {
            return Pipeline.GOO;
        }

        public void setupVertices(VertexConsumer vertexConsumer) {
            for (int i = 0; i < 4; ++i) {
                vertexConsumer.vertex(this.corners[i * 2], this.corners[i * 2 + 1], this.clock).texture(this.texels[i * 2], this.texels[i * 2 + 1]).color(this.color).overlay(this.dropX, this.dropY).light(this.drop, this.amounts);
            }
        }




        public TextureSetup textureSetup() {
            return this.textureSetup;
        }

        public float[] corners() {
            return this.corners;
        }

        public float[] texels() {
            return this.texels;
        }

        public int color() {
            return this.color;
        }

        public int dropX() {
            return this.dropX;
        }

        public int dropY() {
            return this.dropY;
        }

        public int drop() {
            return this.drop;
        }

        public int amounts() {
            return this.amounts;
        }

        public float clock() {
            return this.clock;
        }

        public ScreenRect scissorArea() {
            return this.scissorArea;
        }

        public ScreenRect bounds() {
            return this.bounds;
        }
    }
}


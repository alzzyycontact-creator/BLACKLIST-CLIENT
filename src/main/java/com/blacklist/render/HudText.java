/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  it.unimi.dsi.fastutil.floats.Float2ObjectOpenHashMap
 *  net.minecraft.client.texture.AbstractTexture
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.texture.TextureSetup
 *  net.minecraft.client.gui.render.state.SimpleGuiElementRenderState
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.gui.ScreenRect
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 */
package com.blacklist.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.render.FontManager;
import com.blacklist.render.HudFont;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ShaderManager;
import com.blacklist.render.UiOpacity;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import it.unimi.dsi.fastutil.floats.Float2ObjectOpenHashMap;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

public final class HudText {
    public static final Identifier TEXTURE = HudText.o("textures/gui/hud_sdf.png");
    public static final Identifier DATA = HudText.o("textures/gui/hud_sdf.json");
    public static final float BASELINE = 0.72727275f;
    public static final float CAP_HEIGHT = 0.729f;
    public static final float X_HEIGHT = 0.5625f;
    private static final int S = 8704;
    private static boolean x;
    private static boolean a;
    private static boolean A;
    private static Atlas D;
    private static final int w = 512;
    private static final float[] Q;
    private static final Float2ObjectOpenHashMap<HashMap<String, float[]>> X;
    private static int W;

    private HudText() {
    }

    private static Identifier o(String string) {
        return Identifier.of((String)"blacklist-client", (String)string);
    }

    public static void prepare() {
        if (!x || a || A) {
            return;
        }
        try {
            ShaderManager.check(Pipeline.SDF);
            if (MinecraftClient.getInstance().getResourceManager().getResource(TEXTURE).isEmpty()) {
                throw new IllegalStateException("Missing " + String.valueOf(TEXTURE));
            }
            try (InputStreamReader inputStreamReader = new InputStreamReader(MinecraftClient.getInstance().getResourceManager().open(DATA), StandardCharsets.UTF_8);){
                D = Atlas.parse(JsonParser.parseReader((Reader)inputStreamReader).getAsJsonObject());
            }
            a = true;
            FontManager.invalidateLayout();
            BlacklistLog.info("HUD", "Distance-field HUD text and icons ready; native Inter remains the fallback", new Object[0]);
        }
        catch (Exception exception) {
            A = true;
            D = null;
            BlacklistLog.error("HUD", "Distance-field HUD text unavailable; native Inter text and icon textures until resource reload", exception);
        }
    }

    public static void reload() {
        boolean bl = a;
        A = false;
        a = false;
        D = null;
        X.clear();
        W = 0;
        if (bl) {
            FontManager.invalidateLayout();
        }
    }

    private static Atlas f() {
        x = true;
        return a && HudFont.weight() == FontManager.Weight.MEDIUM ? D : null;
    }

    public static double centered(double d, double d2, double d3) {
        return d + d2 / 2.0 - 0.36277276277542114 * d3;
    }

    public static double lowercaseCentered(double d, double d2, double d3) {
        return d + d2 / 2.0 - 0.44602274894714355 * d3;
    }

    public static float width(String string, double d) {
        int n;
        Atlas atlas = HudText.f();
        if (atlas == null) {
            return HudFont.width(string, d);
        }
        float f = 0.0f;
        int n2 = -1;
        for (int i = 0; i < string.length(); i += Character.charCount(n)) {
            n = string.codePointAt(i);
            Glyph glyph = atlas.glyph(n);
            if (glyph == null) {
                if (n2 >= 0) continue;
                n2 = i;
                continue;
            }
            if (n2 >= 0) {
                f += HudText.X(string.substring(n2, i)) * (float)(d / 11.0);
                n2 = -1;
            }
            f += glyph.advance() * (float)d;
        }
        if (n2 >= 0) {
            f += HudText.X(string.substring(n2)) * (float)(d / 11.0);
        }
        return f;
    }

    private static float X(String string) {
        return FontManager.width(string, FontManager.Weight.MEDIUM);
    }

    public static String ellipsis(String string, double d, double d2) {
        if ((double)HudText.width(string, d2) <= d) {
            return string;
        }
        int n = string.length();
        while (n > 0 && (double)HudText.width(string.substring(0, n) + "\u2026", d2) > d) {
            n = string.offsetByCodePoints(n, -1);
        }
        return n == 0 ? "" : string.substring(0, n) + "\u2026";
    }

    public static void draw(DrawContext drawContext, String string2, double d, double d2, double d3, int n) {
        if ((n = UiOpacity.color(n)) >>> 24 < 4 || string2.isEmpty()) {
            return;
        }
        Atlas atlas = HudText.f();
        if (atlas == null) {
            HudText.i(drawContext, string2, d, d2, d3, n);
            return;
        }
        float[] fArray = HudText.cachedLayout(atlas, string2, (float)d3);
        if (fArray != null) {
            HudText.Z(drawContext, fArray, (float)d, (float)d2, n);
            return;
        }
        int n2 = n;
        float[] fArray2 = new float[string2.length() * 16];
        int n3 = HudText.layout(atlas, string2, (float)d, (float)d2, (float)d3, fArray2, (string, f) -> {
            HudText.i(drawContext, string, f, d2, d3, n2);
            return HudText.X(string) * (float)(d3 / 11.0);
        });
        HudText.D(drawContext, fArray2, n3, n);
    }

    static float[] cachedLayout(Atlas atlas, String string2, float f2) {
        float[] fArray;
        HashMap<String, float[]> hashMap = (HashMap<String, float[]>)X.get(f2);
        if (hashMap == null) {
            hashMap = new HashMap<String, float[]>();
            X.put(f2, hashMap);
        }
        if ((fArray = (float[])hashMap.get(string2)) == null) {
            if (W >= 512) {
                X.clear();
                W = 0;
                hashMap = new HashMap();
                X.put(f2, hashMap);
            }
            float[] fArray2 = new float[string2.length() * 16];
            boolean[] blArray = new boolean[1];
            int n = HudText.layout(atlas, string2, 0.0f, 0.0f, f2, fArray2, (string, f) -> {
                blArray[0] = true;
                return 0.0f;
            });
            fArray = blArray[0] ? Q : Arrays.copyOf(fArray2, n * 16);
            hashMap.put(string2, fArray);
            ++W;
        }
        return fArray == Q ? null : fArray;
    }

    public static int layout(Atlas atlas, String string, float f, float f2, float f3, float[] fArray, MissingRun missingRun) {
        int n;
        int n2 = 0;
        int n3 = -1;
        float f4 = f;
        float f5 = f2 + f3 * 0.72727275f;
        for (int i = 0; i < string.length(); i += Character.charCount(n)) {
            n = string.codePointAt(i);
            Glyph glyph = atlas.glyph(n);
            if (glyph == null) {
                if (n3 >= 0) continue;
                n3 = i;
                continue;
            }
            if (n3 >= 0) {
                f4 += missingRun.draw(string.substring(n3, i), f4);
                n3 = -1;
            }
            if (glyph.visible()) {
                n2 = HudText.r(fArray, n2, f4 + glyph.left() * f3, f5 - glyph.top() * f3, f4 + glyph.right() * f3, f5 - glyph.bottom() * f3, glyph);
            }
            f4 += glyph.advance() * f3;
        }
        if (n3 >= 0) {
            missingRun.draw(string.substring(n3), f4);
        }
        return n2;
    }

    private static void i(DrawContext drawContext, String string, double d, double d2, double d3, int n) {
        float f = (float)(d3 / HudFont.em());
        drawContext.getMatrices().pushMatrix();
        drawContext.getMatrices().translate((float)d, (float)d2).scale(f, f);
        FontManager.draw(drawContext, string, 0, 0, n, HudFont.weight());
        drawContext.getMatrices().popMatrix();
    }

    public static boolean icon(DrawContext drawContext, String string, double d, double d2, double d3, int n) {
        Glyph glyph;
        Atlas atlas = HudText.f();
        Glyph glyph2 = glyph = atlas == null ? null : atlas.icons().get(string);
        if (glyph == null) {
            return false;
        }
        if ((n = UiOpacity.color(n)) >>> 24 < 4) {
            return true;
        }
        float[] fArray = new float[16];
        HudText.D(drawContext, fArray, HudText.iconLayout(glyph, (float)d, (float)d2, (float)d3, fArray), n);
        return true;
    }

    public static int iconLayout(Glyph glyph, float f, float f2, float f3, float[] fArray) {
        return HudText.r(fArray, 0, f + glyph.left() * f3, f2 + glyph.top() * f3, f + glyph.right() * f3, f2 + glyph.bottom() * f3, glyph);
    }

    private static int r(float[] fArray, int n, float f, float f2, float f3, float f4, Glyph glyph) {
        int n2 = n * 16;
        fArray[n2] = f;
        fArray[n2 + 1] = f2;
        fArray[n2 + 2] = glyph.u0();
        fArray[n2 + 3] = glyph.v0();
        fArray[n2 + 4] = f;
        fArray[n2 + 5] = f4;
        fArray[n2 + 6] = glyph.u0();
        fArray[n2 + 7] = glyph.v1();
        fArray[n2 + 8] = f3;
        fArray[n2 + 9] = f4;
        fArray[n2 + 10] = glyph.u1();
        fArray[n2 + 11] = glyph.v1();
        fArray[n2 + 12] = f3;
        fArray[n2 + 13] = f2;
        fArray[n2 + 14] = glyph.u1();
        fArray[n2 + 15] = glyph.v0();
        return n + 1;
    }

    private static void D(DrawContext drawContext, float[] fArray, int n, int n2) {
        if (n != 0) {
            HudText.Z(drawContext, Arrays.copyOf(fArray, n * 16), 0.0f, 0.0f, n2);
        }
    }

    private static void Z(DrawContext drawContext, float[] fArray, float f, float f2, int n) {
        if (fArray.length == 0) {
            return;
        }
        AbstractTexture abstractTexture = MinecraftClient.getInstance().getTextureManager().getTexture(TEXTURE);
        TextureSetup textureSetup2 = TextureSetup.of((GpuTextureView)abstractTexture.getGlTextureView(), (GpuSampler)RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
        drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Quads((Matrix3x2fc)drawContext.getMatrices(), fArray, f, f2, n, textureSetup2, drawContext.scissorStack.peekLast()));
    }

    static {
        Q = new float[0];
        X = new Float2ObjectOpenHashMap();
    }

    private static final class Pipeline {
        static final RenderPipeline SDF = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET}).withLocation(HudText.o("gui_sdf")).withFragmentShader(HudText.o("gui/sdf")).build();

        private Pipeline() {
        }
    }

    public record Atlas(Glyph[] direct, Map<Integer, Glyph> extended, Map<String, Glyph> icons) {
        public Glyph glyph(int n) {
            return n >= 0 && n < this.direct.length ? this.direct[n] : this.extended.get(n);
        }

        public static Atlas parse(JsonObject jsonObject) {
            JsonObject jsonObject2 = jsonObject.getAsJsonObject("atlas");
            float f = jsonObject2.get("width").getAsFloat();
            float f2 = jsonObject2.get("height").getAsFloat();
            Glyph[] glyphArray = new Glyph[8704];
            HashMap<Integer, Glyph> hashMap = new HashMap<Integer, Glyph>();
            for (com.google.gson.JsonElement object : jsonObject.getAsJsonArray("glyphs")) {
                Glyph glyph = Atlas.glyph(object.getAsJsonObject(), f, f2);
                int n = object.getAsJsonObject().get("unicode").getAsInt();
                if (n < 8704) {
                    glyphArray[n] = glyph;
                    continue;
                }
                hashMap.put(n, glyph);
            }
            HashMap hashMap2 = new HashMap();
            for (com.google.gson.JsonElement glyph : jsonObject.getAsJsonArray("icons")) {
                hashMap2.put(glyph.getAsJsonObject().get("name").getAsString(), Atlas.glyph(glyph.getAsJsonObject(), f, f2));
            }
            return new Atlas(glyphArray, Map.copyOf(hashMap), Map.copyOf(hashMap2));
        }

        private static Glyph glyph(JsonObject jsonObject, float f, float f2) {
            float f3;
            float f4 = f3 = jsonObject.has("advance") ? jsonObject.get("advance").getAsFloat() : 0.0f;
            if (!jsonObject.has("plane")) {
                return new Glyph(f3, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
            }
            JsonArray jsonArray = jsonObject.getAsJsonArray("plane");
            JsonArray jsonArray2 = jsonObject.getAsJsonArray("atlas");
            float f5 = jsonArray2.get(0).getAsFloat();
            float f6 = jsonArray2.get(1).getAsFloat();
            return new Glyph(f3, jsonArray.get(0).getAsFloat(), jsonArray.get(1).getAsFloat(), jsonArray.get(2).getAsFloat(), jsonArray.get(3).getAsFloat(), f5 / f, f6 / f2, (f5 + jsonArray2.get(2).getAsFloat()) / f, (f6 + jsonArray2.get(3).getAsFloat()) / f2);
        }
    }

    public record Glyph(float advance, float left, float top, float right, float bottom, float u0, float v0, float u1, float v1) {
        boolean visible() {
            return this.u1 > this.u0;
        }
    }

    public static interface MissingRun {
        public float draw(String var1, float var2);
    }

    public static final class Quads
   
    implements SimpleGuiElementRenderState {
        private final Matrix3x2fc pose;
        private final float[] vertices;
        private final float offsetX;
        private final float offsetY;
        private final int color;
        private final TextureSetup textureSetup;
        private final ScreenRect scissorArea;
        private final ScreenRect bounds;

        public Quads(Matrix3x2fc matrix3x2fc, float[] fArray, float f, float f2, int n, TextureSetup textureSetup2, ScreenRect screenRect) {
            this((Matrix3x2fc)new Matrix3x2f(matrix3x2fc), fArray, f, f2, n, textureSetup2, screenRect, Quads.bounds(matrix3x2fc, fArray, f, f2, screenRect));
        }

        public Quads(Matrix3x2fc matrix3x2fc, float[] fArray, float f, float f2, int n, TextureSetup textureSetup2, ScreenRect screenRect, ScreenRect screenRect2) {
            this.pose = matrix3x2fc;
            this.vertices = fArray;
            this.offsetX = f;
            this.offsetY = f2;
            this.color = n;
            this.textureSetup = textureSetup2;
            this.scissorArea = screenRect;
            this.bounds = screenRect2;
        }

        public RenderPipeline pipeline() {
            return Pipeline.SDF;
        }

        public void setupVertices(VertexConsumer vertexConsumer) {
            for (int i = 0; i < this.vertices.length; i += 4) {
                float f = this.vertices[i] + this.offsetX;
                float f2 = this.vertices[i + 1] + this.offsetY;
                vertexConsumer.vertex(this.pose.m00() * f + this.pose.m10() * f2 + this.pose.m20(), this.pose.m01() * f + this.pose.m11() * f2 + this.pose.m21(), 0.0f).texture(this.vertices[i + 2], this.vertices[i + 3]).color(this.color);
            }
        }

        static ScreenRect bounds(Matrix3x2fc matrix3x2fc, float[] fArray, float f, float f2, ScreenRect screenRect) {
            int n;
            float f3 = Float.MAX_VALUE;
            float f4 = Float.MAX_VALUE;
            float f5 = -3.4028235E38f;
            float f6 = -3.4028235E38f;
            for (n = 0; n < fArray.length; n += 4) {
                f3 = Math.min(f3, fArray[n] + f);
                f5 = Math.max(f5, fArray[n] + f);
                f4 = Math.min(f4, fArray[n + 1] + f2);
                f6 = Math.max(f6, fArray[n + 1] + f2);
            }
            n = (int)Math.floor(f3);
            int n2 = (int)Math.floor(f4);
            ScreenRect screenRect2 = new ScreenRect(n, n2, (int)Math.ceil(f5) - n, (int)Math.ceil(f6) - n2).transformEachVertex(matrix3x2fc);
            return screenRect == null ? screenRect2 : screenRect.intersection(screenRect2);
        }




        public Matrix3x2fc pose() {
            return this.pose;
        }

        public float[] vertices() {
            return this.vertices;
        }

        public float offsetX() {
            return this.offsetX;
        }

        public float offsetY() {
            return this.offsetY;
        }

        public int color() {
            return this.color;
        }

        public TextureSetup textureSetup() {
            return this.textureSetup;
        }

        public ScreenRect scissorArea() {
            return this.scissorArea;
        }

        public ScreenRect bounds() {
            return this.bounds;
        }
    }
}


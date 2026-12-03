/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.texture.NativeImage$Format
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.texture.TextureSetup
 *  net.minecraft.client.gui.render.state.SimpleGuiElementRenderState
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.resource.Resource
 *  net.minecraft.resource.ResourceManager
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.gui.ScreenRect
 *  org.joml.Matrix3x2fStack
 *  org.joml.Matrix3x2fc
 *  org.lwjgl.CLongBuffer
 *  org.lwjgl.PointerBuffer
 *  org.lwjgl.system.MemoryStack
 *  org.lwjgl.system.MemoryUtil
 *  org.lwjgl.util.freetype.FT_Bitmap
 *  org.lwjgl.util.freetype.FT_Face
 *  org.lwjgl.util.freetype.FT_GlyphSlot
 *  org.lwjgl.util.freetype.FT_Vector
 *  org.lwjgl.util.freetype.FreeType
 */
package com.blacklist.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.gui.UiServices;
import com.blacklist.render.FontManager;
import com.blacklist.render.BlacklistLog;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix3x2fc;
import org.lwjgl.CLongBuffer;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Bitmap;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_GlyphSlot;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;

public final class UiFont {
    private static final int P = 65544;
    private static final int A = 512;
    private static final int f = 6;
    private static final int X = 4;
    private static final int U = 63;
    private static long d;
    private static final List<ByteBuffer> B;
    private static final Map<FontManager.Weight, Face> g;
    private static final Map<Long, Glyph> a;
    private static final Map<Long, Float> Z;
    private static final Map<Long, Boolean> v;
    private static final List<GpuTexture> O;
    private static final List<GpuTextureView> V;
    private static final List<GpuTexture> i;
    private static final List<GpuTextureView> Y;
    private static int y;
    private static int S;
    private static int L;
    private static final Map<Long, Integer> M;
    private static int Q;
    private static boolean E;
    private static boolean F;

    private UiFont() {
    }

    static boolean covers(FontManager.Weight weight, String string) {
        int n;
        if (!weight.name().startsWith("CLICK_") || MinecraftClient.getInstance() == null) {
            return false;
        }
        if (!UiFont.U() || string.isEmpty() || string.indexOf(167) >= 0) {
            return false;
        }
        Face face = g.get((Object)weight);
        if (face == null) {
            return false;
        }
        for (int i = 0; i < string.length(); i += Character.charCount(n)) {
            n = string.codePointAt(i);
            if (UiFont.d(face, n) != 0) continue;
            return false;
        }
        return true;
    }

    static int width(String string, FontManager.Weight weight) {
        return (int)Math.ceil(UiFont.advanceWidth(string, weight));
    }

    static float advanceWidth(String string, FontManager.Weight weight) {
        Face face = g.get((Object)weight);
        float f = 0.0f;
        int n = 0;
        while (n < string.length()) {
            int n2 = string.codePointAt(n);
            n += Character.charCount(n2);
            f += UiFont.h(face, n2);
        }
        return f;
    }

    static boolean draw(DrawContext drawContext, String string, int n, int n2, int n3, FontManager.Weight weight) {
        return UiFont.draw(drawContext, string, n, n2, n3, weight, 0, 0.0f);
    }

    static boolean draw(DrawContext drawContext, String string, int n, int n2, int n3, FontManager.Weight weight, int n4, float f) {
        if (!UiFont.covers(weight, string)) {
            return false;
        }
        try {
            Layout layout;
            Face face = g.get((Object)weight);
            if (n4 >>> 24 == 0 || f <= 0.0f) {
                Layout layout2 = UiFont.b(drawContext, string, n, n2, face, 0.0f, false);
                if (layout2 == null) {
                    return false;
                }
                layout2.emit(drawContext, n3);
                return true;
            }
            Layout layout3 = UiFont.b(drawContext, string, n, n2, face, f, false);
            Layout layout4 = layout = layout3 == null ? null : UiFont.b(drawContext, string, n, n2, face, 0.0f, false);
            if (layout3 == null || layout == null) {
                return false;
            }
            layout3.emit(drawContext, n4);
            layout.emit(drawContext, n3);
            return true;
        }
        catch (RuntimeException runtimeException) {
            UiFont.C("Exact-size ClickGUI text failed; native text until resource reload", runtimeException);
            return false;
        }
    }

    static boolean drawGlow(DrawContext drawContext, String string, int n, int n2, int n3, FontManager.Weight weight, float f) {
        if (n3 >>> 24 == 0 || f <= 0.0f || !UiFont.covers(weight, string)) {
            return false;
        }
        try {
            Layout layout = UiFont.b(drawContext, string, n, n2, g.get((Object)weight), f, true);
            if (layout == null) {
                return false;
            }
            layout.emit(drawContext, n3);
            return true;
        }
        catch (RuntimeException runtimeException) {
            UiFont.C("Exact-size ClickGUI text failed; native text until resource reload", runtimeException);
            return false;
        }
    }

    private static Layout b(DrawContext drawContext, String string, int n2, int n3, Face face, float f, boolean bl) {
        if (F) {
            UiFont.y();
        }
        Matrix3x2fStack matrix3x2fStack = drawContext.getMatrices();
        float f2 = MinecraftClient.getInstance().getWindow().getScaleFactor();
        boolean bl2 = matrix3x2fStack.m01() == 0.0f && matrix3x2fStack.m10() == 0.0f && matrix3x2fStack.m00() > 0.0f && Math.abs(matrix3x2fStack.m00() - matrix3x2fStack.m11()) < 1.0E-4f && !UiServices.extractingWarp();
        float f3 = bl2 ? matrix3x2fStack.m00() : (float)Math.sqrt(Math.abs(matrix3x2fStack.m00() * matrix3x2fStack.m11() - matrix3x2fStack.m01() * matrix3x2fStack.m10()));
        float f4 = f3 * f2;
        int n4 = Math.max(64, bl2 ? Math.round(face.size * f4 * 4.0f) * 16 : Math.round(face.size * f4) * 64);
        float f5 = (float)n4 / 64.0f / face.size;
        int n5 = Math.clamp((long)Math.round(f * f5 * 4.0f), 0, 63);
        if (f > 0.0f) {
            n5 = Math.max(1, n5);
        }
        HashMap<Integer, List<float[]>> hashMap = new HashMap<Integer, List<float[]>>();
        if (bl2) {
            float f6 = (matrix3x2fStack.m00() * ((float)n2 + face.shiftX) + matrix3x2fStack.m20()) * f2;
            float f7 = Math.round((matrix3x2fStack.m11() * ((float)(n3 + 7) + face.shiftY) + matrix3x2fStack.m21()) * f2);
            int n6 = 0;
            while (n6 < string.length()) {
                int n7 = string.codePointAt(n6);
                n6 += Character.charCount(n7);
                float f8 = (float)Math.floor(f6);
                int n8 = Math.min(3, (int)((f6 - f8) * 4.0f));
                Glyph glyph = UiFont.v(face, n4, n7, n8, n5, bl);
                if (glyph == null) {
                    return null;
                }
                if (!glyph.empty()) {
                    float f9 = (f8 + (float)glyph.left) / f2;
                    float f10 = (f7 - (float)glyph.top) / f2;
                    float f11 = f9 + (float)glyph.width / f2;
                    float f12 = f10 + (float)glyph.height / f2;
                    hashMap.computeIfAbsent(glyph.page, n -> new ArrayList()).add(UiFont.E(glyph, f9, f10, f9, f12, f11, f12, f11, f10));
                }
                f6 += UiFont.h(face, n7) * f5;
            }
        } else {
            float f13 = (float)n2 + face.shiftX;
            float f14 = (float)(n3 + 7) + face.shiftY;
            int n9 = 0;
            while (n9 < string.length()) {
                int n10 = string.codePointAt(n9);
                n9 += Character.charCount(n10);
                Glyph glyph = UiFont.v(face, n4, n10, 0, n5, bl);
                if (glyph == null) {
                    return null;
                }
                if (!glyph.empty()) {
                    float f15 = f13 + (float)glyph.left / f5;
                    float f16 = f14 - (float)glyph.top / f5;
                    float f17 = f15 + (float)glyph.width / f5;
                    float f18 = f16 + (float)glyph.height / f5;
                    hashMap.computeIfAbsent(glyph.page, n -> new ArrayList()).add(UiFont.E(glyph, UiFont.V((Matrix3x2fc)matrix3x2fStack, f15, f16), UiFont.C((Matrix3x2fc)matrix3x2fStack, f15, f16), UiFont.V((Matrix3x2fc)matrix3x2fStack, f15, f18), UiFont.C((Matrix3x2fc)matrix3x2fStack, f15, f18), UiFont.V((Matrix3x2fc)matrix3x2fStack, f17, f18), UiFont.C((Matrix3x2fc)matrix3x2fStack, f17, f18), UiFont.V((Matrix3x2fc)matrix3x2fStack, f17, f16), UiFont.C((Matrix3x2fc)matrix3x2fStack, f17, f16)));
                }
                f13 += UiFont.h(face, n10);
            }
        }
        return new Layout(hashMap, bl2);
    }

    private static float V(Matrix3x2fc matrix3x2fc, float f, float f2) {
        return matrix3x2fc.m00() * f + matrix3x2fc.m10() * f2 + matrix3x2fc.m20();
    }

    private static float C(Matrix3x2fc matrix3x2fc, float f, float f2) {
        return matrix3x2fc.m01() * f + matrix3x2fc.m11() * f2 + matrix3x2fc.m21();
    }

    private static float[] E(Glyph glyph, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        return new float[]{f, f2, f3, f4, f5, f6, f7, f8, (float)glyph.u / 512.0f, (float)glyph.v / 512.0f, (float)(glyph.u + glyph.width) / 512.0f, (float)(glyph.v + glyph.height) / 512.0f};
    }

    private static int d(Face face, int n) {
        long l = (long)face.index << 32 | (long)n;
        Boolean bl = v.get(l);
        if (bl != null) {
            return bl != false ? 1 : 0;
        }
        boolean bl2 = FreeType.FT_Get_Char_Index((FT_Face)face.face, (long)n) != 0;
        v.put(l, bl2);
        return bl2 ? 1 : 0;
    }

    private static float h(Face face, int n) {
        float f;
        long l = (long)face.index << 32 | (long)n;
        Float f2 = Z.get(l);
        if (f2 != null) {
            return f2.floatValue();
        }
        try (MemoryStack memoryStack = MemoryStack.stackPush();){
            CLongBuffer cLongBuffer = memoryStack.mallocCLong(1);
            int n2 = FreeType.FT_Get_Char_Index((FT_Face)face.face, (long)n);
            UiFont.s(FreeType.FT_Get_Advance((FT_Face)face.face, (int)n2, (int)1, (CLongBuffer)cLongBuffer), "advance");
            f = (float)cLongBuffer.get(0) * face.size / (float)face.unitsPerEm;
        }
        Z.put(l, Float.valueOf(f));
        return f;
    }

    private static Glyph v(Face face, int n, int n2, int n3, int n4, boolean bl) {
        Glyph glyph;
        long l = (long)face.index << 60 | (bl ? 0x10000000000000L : 0L) | (long)(n & 0xFFFFF) << 32 | (long)n4 << 26 | (long)n3 << 24 | (long)n2;
        Glyph glyph2 = a.get(l);
        if (glyph2 != null) {
            return glyph2;
        }
        Raster raster = UiFont.n(face, n, n2, n3);
        if (raster.width == 0 || raster.height == 0) {
            glyph = new Glyph(0, 0, 0, 0, 0, 0, 0);
        } else {
            int[] nArray;
            int[] nArray2 = raster.coverage;
            float f = (float)n4 / 4.0f;
            int n5 = n4 == 0 ? 0 : (int)Math.ceil(f) + 1;
            int n6 = raster.width + n5 * 2;
            int n7 = raster.height + n5 * 2;
            if (n5 > 0) {
                nArray2 = UiFont.dilate(nArray2, raster.width, raster.height, n5, f, bl);
            }
            if ((nArray = UiFont.R(n6 + 2, n7 + 2)) == null) {
                F = true;
                return null;
            }
            try (NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, n6 + 2, n7 + 2, true);){
                for (int i = 0; i < n7; ++i) {
                    for (int j = 0; j < n6; ++j) {
                        nativeImage.setColorArgb(j + 1, i + 1, nArray2[i * n6 + j] << 24 | 0xFFFFFF);
                    }
                }
                RenderSystem.getDevice().createCommandEncoder().writeToTexture(O.get(nArray[0]), nativeImage, 0, 0, nArray[1], nArray[2], nativeImage.getWidth(), nativeImage.getHeight(), 0, 0);
            }
            glyph = new Glyph(nArray[0], nArray[1] + 1, nArray[2] + 1, n6, n7, raster.left - n5, raster.top + n5);
        }
        a.put(l, glyph);
        return glyph;
    }

    private static Raster n(Face face, int n, int n2, int n3) {
        Integer n4 = M.get(face.face.address());
        if (n4 == null || n4 != n) {
            UiFont.s(FreeType.FT_Set_Char_Size((FT_Face)face.face, (long)0L, (long)n, (int)72, (int)72), "size");
            M.put(face.face.address(), n);
        }
        try (MemoryStack memoryStack = MemoryStack.stackPush();){
            FT_Vector fT_Vector = FT_Vector.malloc((MemoryStack)memoryStack).x((long)(n3 * 64 / 4)).y(0L);
            FreeType.FT_Set_Transform((FT_Face)face.face, null, (FT_Vector)fT_Vector);
            UiFont.s(FreeType.FT_Load_Glyph((FT_Face)face.face, (int)FreeType.FT_Get_Char_Index((FT_Face)face.face, (long)n2), (int)65544), "load");
            FT_GlyphSlot fT_GlyphSlot = face.face.glyph();
            UiFont.s(FreeType.FT_Render_Glyph((FT_GlyphSlot)fT_GlyphSlot, (int)1), "render");
            FT_Bitmap fT_Bitmap = fT_GlyphSlot.bitmap();
            int n5 = fT_Bitmap.width();
            int n6 = fT_Bitmap.rows();
            if (n5 == 0 || n6 == 0) {
                Raster raster = new Raster(new int[0], 0, 0, 0, 0);
                return raster;
            }
            int n7 = fT_Bitmap.pitch();
            ByteBuffer byteBuffer = fT_Bitmap.buffer(Math.abs(n7) * n6);
            int[] nArray = new int[n5 * n6];
            for (int i = 0; i < n6; ++i) {
                for (int j = 0; j < n5; ++j) {
                    nArray[i * n5 + j] = byteBuffer.get(i * n7 + j) & 0xFF;
                }
            }
            Raster raster = new Raster(nArray, n5, n6, fT_GlyphSlot.bitmap_left(), fT_GlyphSlot.bitmap_top());
            return raster;
        }
    }

    static Coverage coverage(String string, FontManager.Weight weight, float f, int n) {
        if (!UiFont.covers(weight, string)) {
            return null;
        }
        try {
            int n2;
            int n3;
            Raster raster;
            int n4;
            int n5;
            Face face = g.get((Object)weight);
            int n6 = Math.max(64, Math.round(face.size * f * 4.0f) * 16);
            float f2 = (float)n6 / 64.0f / face.size;
            float f3 = face.shiftX * f2;
            int n7 = Math.round((7.0f + face.shiftY) * f2);
            ArrayList<Raster> arrayList = new ArrayList<Raster>();
            ArrayList<int[]> arrayList2 = new ArrayList<int[]>();
            int n8 = Integer.MAX_VALUE;
            int n9 = Integer.MAX_VALUE;
            int n10 = Integer.MIN_VALUE;
            int n11 = Integer.MIN_VALUE;
            int n12 = 0;
            while (n12 < string.length()) {
                n5 = string.codePointAt(n12);
                n12 += Character.charCount(n5);
                float f4 = (float)Math.floor(f3);
                n4 = Math.min(3, (int)((f3 - f4) * 4.0f));
                raster = UiFont.n(face, n6, n5, n4);
                if (raster.width > 0 && raster.height > 0) {
                    n3 = (int)f4 + raster.left;
                    n2 = n7 - raster.top;
                    arrayList.add(raster);
                    arrayList2.add(new int[]{n3, n2});
                    n8 = Math.min(n8, n3);
                    n9 = Math.min(n9, n2);
                    n10 = Math.max(n10, n3 + raster.width);
                    n11 = Math.max(n11, n2 + raster.height);
                }
                f3 += UiFont.h(face, n5) * f2;
            }
            if (arrayList.isEmpty()) {
                return null;
            }
            n12 = n10 - n8 + n * 2;
            n5 = n11 - n9 + n * 2;
            int[] nArray = new int[n12 * n5];
            for (n4 = 0; n4 < arrayList.size(); ++n4) {
                raster = (Raster)arrayList.get(n4);
                n3 = ((int[])arrayList2.get(n4))[0] - n8 + n;
                n2 = ((int[])arrayList2.get(n4))[1] - n9 + n;
                for (int i = 0; i < raster.height; ++i) {
                    for (int j = 0; j < raster.width; ++j) {
                        int n13 = (n2 + i) * n12 + n3 + j;
                        nArray[n13] = Math.max(nArray[n13], raster.coverage[i * raster.width + j]);
                    }
                }
            }
            return new Coverage(nArray, n12, n5, (float)(n8 - n) / f2, (float)(n9 - n) / f2, f2);
        }
        catch (RuntimeException runtimeException) {
            UiFont.C("Exact-size ClickGUI text failed; native text until resource reload", runtimeException);
            return null;
        }
    }

    public static int[] dilate(int[] nArray, int n, int n2, int n3, float f) {
        return UiFont.dilate(nArray, n, n2, n3, f, false);
    }

    public static int[] dilate(int[] nArray, int n, int n2, int n3, float f, boolean bl) {
        int n4;
        int n5;
        int n6 = n + n3 * 2;
        int n7 = n2 + n3 * 2;
        int[] nArray2 = new int[n6 * n7];
        int n8 = (int)Math.ceil(f + 0.5f);
        float[] fArray = new float[(n8 * 2 + 1) * (n8 * 2 + 1)];
        for (n5 = -n8; n5 <= n8; ++n5) {
            for (n4 = -n8; n4 <= n8; ++n4) {
                fArray[(n5 + n8) * (n8 * 2 + 1) + n4 + n8] = bl ? (float)Math.pow(Math.clamp(1.0 - Math.sqrt(n4 * n4 + n5 * n5) / ((double)f + 0.5), 0.0, 1.0), 1.1) : Math.clamp(f + 0.5f - (float)Math.sqrt(n4 * n4 + n5 * n5), 0.0f, 1.0f);
            }
        }
        for (n5 = 0; n5 < n7; ++n5) {
            for (n4 = 0; n4 < n6; ++n4) {
                int n9 = n4 - n3;
                int n10 = n5 - n3;
                float f2 = 0.0f;
                for (int i = -n8; i <= n8 && f2 < 255.0f; ++i) {
                    int n11 = n10 + i;
                    if (n11 < 0 || n11 >= n2) continue;
                    for (int j = -n8; j <= n8; ++j) {
                        float f3;
                        int n12 = n9 + j;
                        if (n12 < 0 || n12 >= n || !((f3 = (float)nArray[n11 * n + n12] * fArray[(i + n8) * (n8 * 2 + 1) + j + n8]) > f2)) continue;
                        f2 = f3;
                    }
                }
                nArray2[n5 * n6 + n4] = Math.round(f2);
            }
        }
        return nArray2;
    }

    private static int[] R(int n, int n2) {
        if (O.isEmpty()) {
            UiFont.V();
        }
        if (L + n > 512) {
            y += S;
            L = 0;
            S = 0;
        }
        if (y + n2 > 512) {
            if (O.size() >= 6) {
                return null;
            }
            UiFont.V();
        }
        int[] nArray = new int[]{O.size() - 1, L, y};
        L += n;
        S = Math.max(S, n2);
        return nArray;
    }

    private static void V() {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        GpuTexture gpuTexture = gpuDevice.createTexture(() -> "Blacklist ClickGUI text " + O.size(), 5, TextureFormat.RGBA8, 512, 512, 1, 1);
        O.add(gpuTexture);
        V.add(gpuDevice.createTextureView(gpuTexture));
        S = 0;
        y = 0;
        L = 0;
        BlacklistLog.debug("Font", "Exact-size ClickGUI text page {} opened", O.size());
    }

    private static void y() {
        F = false;
        a.clear();
        int n = O.size();
        UiFont.B();
        BlacklistLog.info("Font", "Exact-size ClickGUI text pages full; {} page(s) released after this frame draws, glyphs rasterized again", n);
    }

    private static void B() {
        Y.addAll(V);
        i.addAll(O);
        V.clear();
        O.clear();
        S = 0;
        y = 0;
        L = 0;
    }

    public static void beginExtraction() {
        if (!Y.isEmpty() || !i.isEmpty()) {
            UiFont.j();
        }
    }

    private static void j() {
        for (GpuTextureView gpuTextureView : Y) {
            gpuTextureView.close();
        }
        for (GpuTexture gpuTexture : i) {
            gpuTexture.close();
        }
        BlacklistLog.debug("Font", "Released {} retired exact-size ClickGUI text page(s)", i.size());
        Y.clear();
        i.clear();
    }

    private static boolean U() {
        if (Q != UiServices.resourceGeneration()) {
            UiFont.l();
            Q = UiServices.resourceGeneration();
            E = false;
            try {
                UiFont.Z();
            }
            catch (IOException | RuntimeException exception) {
                UiFont.C("Exact-size ClickGUI text unavailable; native text until resource reload", exception);
            }
        }
        return !E && !g.isEmpty();
    }

    private static void Z() throws IOException {
        ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();
        try (Object object = MemoryStack.stackPush();){
            FontManager.Weight[] weightArray = object.mallocPointer(1);
            UiFont.s(FreeType.FT_Init_FreeType((PointerBuffer)weightArray), "init");
            d = weightArray.get(0);
        }
        object = new HashMap();
        for (FontManager.Weight weight : FontManager.Weight.values()) {
            Object object;
            JsonObject jsonObject;
            if (!weight.name().startsWith("CLICK_")) continue;
            String string = weight.name().toLowerCase(Locale.ROOT);
            Resource resource2 = resourceManager.getResourceOrThrow(Identifier.of((String)"blacklist-client", (String)("font/" + string + ".json")));
            try (InputStreamReader inputStreamReader = new InputStreamReader(resource2.getInputStream(), StandardCharsets.UTF_8);){
                jsonObject = JsonParser.parseReader((Reader)inputStreamReader).getAsJsonObject().getAsJsonArray("providers").get(0).getAsJsonObject();
            }
            inputStreamReader = Identifier.of((String)jsonObject.get("file").getAsString());
            FT_Face fT_Face = (FT_Face)((HashMap)object).get(inputStreamReader.toString());
            if (fT_Face == null) {
                try (Object object2 = resourceManager.getResourceOrThrow(inputStreamReader.withPrefixedPath("font/")).getInputStream();){
                    object = ((InputStream)object2).readAllBytes();
                }
                object2 = MemoryUtil.memAlloc((int)((JsonArray)object).length).put((byte[])object).flip();
                B.add((ByteBuffer)object2);
                try (MemoryStack memoryStack = MemoryStack.stackPush();){
                    PointerBuffer pointerBuffer = memoryStack.mallocPointer(1);
                    UiFont.s(FreeType.FT_New_Memory_Face((long)d, (ByteBuffer)object2, (long)0L, (PointerBuffer)pointerBuffer), "face " + String.valueOf(inputStreamReader));
                    fT_Face = FT_Face.create((long)pointerBuffer.get(0));
                }
                ((HashMap)object).put(inputStreamReader.toString(), fT_Face);
            }
            object = jsonObject.getAsJsonArray("shift");
            int n = g.size();
            g.put(weight, new Face(n, fT_Face, jsonObject.get("size").getAsFloat(), object == null ? 0.0f : object.get(0).getAsFloat(), object == null ? 0.0f : object.get(1).getAsFloat(), fT_Face.units_per_EM()));
        }
        BlacklistLog.info("Font", "Exact-size ClickGUI text ready: {} faces from {} files, rasterized by FreeType at the on-screen pixel size", g.size(), ((HashMap)object).size());
    }

    private static void s(int n, String string) {
        if (n != 0) {
            throw new IllegalStateException("FreeType " + string + " failed with error " + n);
        }
    }

    private static void C(String string, Exception exception) {
        E = true;
        BlacklistLog.error("Font", string, exception);
        UiFont.l();
    }

    public static void close() {
        UiFont.l();
        UiFont.j();
    }

    private static void l() {
        UiFont.B();
        a.clear();
        Z.clear();
        v.clear();
        M.clear();
        HashSet<Long> hashSet = new HashSet<Long>();
        for (Face object : g.values()) {
            if (!hashSet.add(object.face.address())) continue;
            FreeType.FT_Done_Face((FT_Face)object.face);
        }
        g.clear();
        if (d != 0L) {
            FreeType.FT_Done_FreeType((long)d);
            d = 0L;
        }
        for (ByteBuffer byteBuffer : B) {
            MemoryUtil.memFree((Buffer)byteBuffer);
        }
        B.clear();
    }

    static {
        B = new ArrayList<ByteBuffer>();
        g = new EnumMap<FontManager.Weight, Face>(FontManager.Weight.class);
        a = new HashMap<Long, Glyph>();
        Z = new HashMap<Long, Float>();
        v = new HashMap<Long, Boolean>();
        O = new ArrayList<GpuTexture>();
        V = new ArrayList<GpuTextureView>();
        i = new ArrayList<GpuTexture>();
        Y = new ArrayList<GpuTextureView>();
        M = new HashMap<Long, Integer>();
        Q = -1;
    }

    private record Face(int index, FT_Face face, float size, float shiftX, float shiftY, int unitsPerEm) {
    }

    private record Layout(Map<Integer, List<float[]>> quads, boolean upright) {
        void emit(DrawContext drawContext, int n) {
            GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(this.upright ? FilterMode.NEAREST : FilterMode.LINEAR);
            for (Map.Entry<Integer, List<float[]>> entry : this.quads.entrySet()) {
                float f = Float.MAX_VALUE;
                float f2 = Float.MAX_VALUE;
                float f3 = -3.4028235E38f;
                float f4 = -3.4028235E38f;
                for (float[] fArray : entry.getValue()) {
                    for (int i = 0; i < 4; ++i) {
                        f = Math.min(f, fArray[i * 2]);
                        f3 = Math.max(f3, fArray[i * 2]);
                        f2 = Math.min(f2, fArray[i * 2 + 1]);
                        f4 = Math.max(f4, fArray[i * 2 + 1]);
                    }
                }
                int n2 = (int)Math.floor(f);
                int n3 = (int)Math.floor(f2);
                ScreenRect screenRect = new ScreenRect(n2, n3, (int)Math.ceil(f3) - n2 + 1, (int)Math.ceil(f4) - n3 + 1);
                ScreenRect screenRect2 = drawContext.scissorStack.peekLast();
                drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Run(TextureSetup.of((GpuTextureView)V.get(entry.getKey()), (GpuSampler)gpuSampler), List.copyOf((Collection)entry.getValue()), n, screenRect2, screenRect2 == null ? screenRect : screenRect2.intersection(screenRect)));
            }
        }
    }

    private record Glyph(int page, int u, int v, int width, int height, int left, int top) {
        boolean empty() {
            return this.width == 0 || this.height == 0;
        }
    }

    private record Raster(int[] coverage, int width, int height, int left, int top) {
    }

    record Coverage(int[] alpha, int width, int height, float originX, float originY, float perUnit) {
    }

    private static final class Run
   
    implements SimpleGuiElementRenderState {
        private final TextureSetup textureSetup;
        private final List<float[]> quads;
        private final int color;
        private final ScreenRect scissorArea;
        private final ScreenRect bounds;

        private Run(TextureSetup textureSetup2, List<float[]> list, int n, ScreenRect screenRect, ScreenRect screenRect2) {
            this.textureSetup = textureSetup2;
            this.quads = list;
            this.color = n;
            this.scissorArea = screenRect;
            this.bounds = screenRect2;
        }

        public RenderPipeline pipeline() {
            return RenderPipelines.GUI_TEXTURED;
        }

        public void setupVertices(VertexConsumer vertexConsumer) {
            for (float[] fArray : this.quads) {
                vertexConsumer.vertex(fArray[0], fArray[1], 0.0f).texture(fArray[8], fArray[9]).color(this.color);
                vertexConsumer.vertex(fArray[2], fArray[3], 0.0f).texture(fArray[8], fArray[11]).color(this.color);
                vertexConsumer.vertex(fArray[4], fArray[5], 0.0f).texture(fArray[10], fArray[11]).color(this.color);
                vertexConsumer.vertex(fArray[6], fArray[7], 0.0f).texture(fArray[10], fArray[9]).color(this.color);
            }
        }




        public TextureSetup textureSetup() {
            return this.textureSetup;
        }

        public List<float[]> quads() {
            return this.quads;
        }

        public int color() {
            return this.color;
        }

        public ScreenRect scissorArea() {
            return this.scissorArea;
        }

        public ScreenRect bounds() {
            return this.bounds;
        }
    }
}


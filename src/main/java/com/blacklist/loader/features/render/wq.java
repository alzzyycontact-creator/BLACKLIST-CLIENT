/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.Headwear
 *  com.blacklist.loader.Headwear$HornStyle
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.ShaderManager
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.Headwear;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class wq {
    static final int V = 827216456;
    static final int b = 65535;
    static final int t = 8192;
    public static final int X = -61184;
    public static final int K = -42752;
    public static final int G = -2304;
    private static r O;
    private static boolean z;
    private static final int a;
    private static final Identifier[] M;
    private static final NativeImageBackedTexture[] s;
    private static final long[] F;
    private static final int[] j;
    private static final int[] d;
    private static final int[] coreColors;
    private static int[] S;
    private static int[] m;
    private static long n;

    private wq() {
    }

    public static r y() {
        if (O != null || z) {
            return O;
        }
        try (InputStream inputStream = wq.class.getResourceAsStream("/assets/blacklist-client/models/hats/horns.bin");){
            if (inputStream == null) {
                throw new IOException("missing resource");
            }
            O = wq.B(inputStream.readAllBytes());
            BlacklistLog.info((String)"ChinaHat", (String)"Horns mesh loaded; {} triangles ({} glowing), {} vertices, {} blocks tall", (Object[])new Object[]{O.B(), O.q().length, O.v(), String.format(Locale.ROOT, "%.3f", Float.valueOf(O.l()))});
        }
        catch (IOException | RuntimeException exception) {
            z = true;
            BlacklistLog.error((String)"ChinaHat", (String)"Horns mesh unavailable; horns hidden until restart", (Throwable)exception);
        }
        return O;
    }

    public static r B(byte[] byArray) {
        return wq.J(byArray, true);
    }

    static r J(byte[] byArray, boolean bl) {
        int n2;
        int n3;
        ByteBuffer byteBuffer = ByteBuffer.wrap(byArray).order(ByteOrder.LITTLE_ENDIAN);
        if (byArray.length < 12 || byteBuffer.getInt() != 827216456) {
            throw new IllegalArgumentException("Not an HRN1 mesh");
        }
        int n4 = byteBuffer.getInt();
        int n5 = byteBuffer.getInt();
        if (n4 <= 0 || n4 > 65535 || n5 <= 0 || n5 > 8192 || (long)byArray.length != 12L + (long)n4 * 22L + (long)n5 * 6L) {
            throw new IllegalArgumentException("Invalid HRN1 counts " + n4 + "/" + n5);
        }
        float[] fArray = new float[n4 * 3];
        float[] fArray2 = new float[n4 * 2];
        int[] nArray = new int[n4];
        int[] nArray2 = new int[n4];
        boolean[] blArray = new boolean[n4];
        float f2 = 0.0f;
        float f3 = 0.0f;
        for (int i2 = 0; i2 < n4; ++i2) {
            float f4;
            for (int i3 = 0; i3 < 5; ++i3) {
                f4 = byteBuffer.getFloat();
                if (!Float.isFinite(f4) || Math.abs(f4) > 2.0f) {
                    throw new IllegalArgumentException("Invalid HRN1 vertex");
                }
                if (i3 < 3) {
                    fArray[i2 * 3 + i3] = f4;
                    continue;
                }
                fArray2[i2 * 2 + i3 - 3] = f4;
            }
            float f5 = (float)(byteBuffer.get() & 0xFF) / 255.0f;
            f4 = (float)(byteBuffer.get() & 0xFF) / 255.0f;
            nArray[i2] = wq.M(f5 + (1.0f - f5) * f4);
            nArray2[i2] = wq.M((float)Math.pow(f4, 1.2) * 0.9f);
            blArray[i2] = f4 > 0.0f;
            f2 = Math.max(f2, fArray[i2 * 3 + 1]);
            f3 += fArray[i2 * 3 + 2];
        }
        int[] nArray3 = new int[n5 * 3];
        int n6 = 0;
        for (int i4 = 0; i4 < n5; ++i4) {
            n3 = 0;
            for (n2 = 0; n2 < 3; ++n2) {
                int n7 = byteBuffer.getShort() & 0xFFFF;
                if (n7 >= n4) {
                    throw new IllegalArgumentException("Invalid HRN1 index");
                }
                nArray3[i4 * 3 + n2] = n7;
                n3 |= blArray[n7] ? 1 : 0;
            }
            if (n3 == 0) continue;
            ++n6;
        }
        if (bl && n6 == 0) {
            throw new IllegalArgumentException("HRN1 mesh has no glowing tips");
        }
        int[] nArray4 = new int[n6];
        n2 = 0;
        for (n3 = 0; n3 < n5; ++n3) {
            if (!blArray[nArray3[n3 * 3]] && !blArray[nArray3[n3 * 3 + 1]] && !blArray[nArray3[n3 * 3 + 2]]) continue;
            nArray4[n2++] = n3;
        }
        return new r(fArray, fArray2, nArray, nArray2, nArray3, nArray4, f2, f3 / (float)n4);
    }

    public static double y(double d2) {
        r r10 = wq.y();
        return r10 == null ? 0.0 : (double)r10.l() * d2;
    }

    static float C(float f2, float f3, float f4) {
        float f5 = Math.clamp((f4 - f2) / (f3 - f2), 0.0f, 1.0f);
        return f5 * f5 * (3.0f - 2.0f * f5);
    }

    public static int C(int n2) {
        return Headwear.themeCore((int)n2);
    }

    public static int V(int n2, int n3, int n4, int n5) {
        float f2 = (float)(n2 >> 16 & 0xFF) / 255.0f;
        float f3 = (float)(n2 >> 8 & 0xFF) / 255.0f;
        float f4 = (float)(n2 & 0xFF) / 255.0f;
        float f5 = Math.max(f2, Math.max(f3, f4));
        float f6 = Math.min(f2, Math.min(f3, f4));
        if (f5 <= 0.0f) {
            return n2;
        }
        float f7 = (f5 - f6) / f5;
        float f8 = wq.C(0.34f, 0.55f, f7);
        if (f8 <= 0.0f) {
            return n2;
        }
        float f9 = Math.max(f5 - f6, 1.0E-6f);
        float f10 = f5 == f2 ? ((f3 - f4) / f9 % 6.0f + 6.0f) % 6.0f : (f5 == f3 ? (f4 - f2) / f9 + 2.0f : (f2 - f3) / f9 + 4.0f);
        if ((f10 *= 60.0f) > 300.0f) {
            f10 -= 360.0f;
        }
        float f11 = wq.C(9.0f, 20.0f, f10);
        float f12 = wq.C(18.0f, 60.0f, f10);
        int n6 = n2 & 0xFF000000;
        for (int i2 = 16; i2 >= 0; i2 -= 8) {
            float f13 = (float)(n2 >> i2 & 0xFF) / 255.0f;
            float f14 = (float)(n3 >> i2 & 0xFF) / 255.0f;
            float f15 = ((float)(n4 >> i2 & 0xFF) + (float)((n5 >> i2 & 0xFF) - (n4 >> i2 & 0xFF)) * f12) / 255.0f;
            float f16 = f14 + (f15 - f14) * f11;
            float f17 = f5 * (1.0f - f7 + f7 * f16);
            int n7 = Math.round(Math.clamp(f13 + (f17 - f13) * f8, 0.0f, 1.0f) * 255.0f);
            n6 |= n7 << i2;
        }
        return n6;
    }

    public static void j(int[] nArray, int[] nArray2, int n2, int n3, int n4) {
        for (int i2 = 0; i2 < nArray.length; ++i2) {
            nArray2[i2] = wq.V(nArray[i2], n2, n3, n4);
        }
    }

    public static boolean D(int n2, int n3, int n4) {
        return wq.k(Headwear.HornStyle.FIERY, n2, n3, n4);
    }

    public static boolean k(Headwear.HornStyle hornStyle, int n2, int n3, int n4) {
        if (n == (long)PostEffects.resourceGeneration) {
            return false;
        }
        int n5 = hornStyle.ordinal();
        try {
            if (wq.y() == null) {
                return false;
            }
            if (s[n5] == null || F[n5] != (long)PostEffects.resourceGeneration) {
                wq.G(hornStyle);
                wq.j[n5] = ~n2;
            }
            if (n2 != j[n5] || n3 != d[n5] || n4 != coreColors[n5]) {
                wq.j(S, m, n2, n3, n4);
                NativeImageBackedTexture nativeImageBackedTexture = s[n5];
                NativeImage nativeImage = nativeImageBackedTexture.getImage();
                int n6 = nativeImage.getWidth();
                for (int i2 = 0; i2 < m.length; ++i2) {
                    nativeImage.setColorArgb(i2 % n6, i2 / n6, m[i2]);
                }
                nativeImageBackedTexture.upload();
                wq.j[n5] = n2;
                wq.d[n5] = n3;
                wq.coreColors[n5] = n4;
                BlacklistLog.debug((String)"ChinaHat", (String)"{} recolored: horn #{}, fire #{}, core #{}", (Object[])new Object[]{hornStyle.label, Integer.toHexString(n2), Integer.toHexString(n3), Integer.toHexString(n4)});
            }
            return true;
        }
        catch (IOException | RuntimeException exception) {
            n = PostEffects.resourceGeneration;
            Arrays.fill(s, null);
            BlacklistLog.error((String)"ChinaHat", (String)(hornStyle.label + " texture unavailable; horns hidden until resource reload"), (Throwable)exception);
            return false;
        }
    }

    private static void G(Headwear.HornStyle hornStyle) throws IOException {
        try (InputStream inputStream = wq.class.getResourceAsStream("/assets/blacklist-client/models/hats/horns.png");){
            NativeImageBackedTexture nativeImageBackedTexture;
            if (inputStream == null) {
                throw new IOException("missing horns.png");
            }
            NativeImage nativeImage = NativeImage.read(inputStream);
            try {
                S = nativeImage.copyPixelsArgb();
                if (m == null || m.length != S.length) {
                    m = new int[S.length];
                }
                nativeImageBackedTexture = new NativeImageBackedTexture(() -> "Blacklist China Hat " + hornStyle.label, nativeImage);
            }
            catch (RuntimeException runtimeException) {
                nativeImage.close();
                throw runtimeException;
            }
            try {
                MinecraftClient.getInstance().getTextureManager().registerTexture(M[hornStyle.ordinal()], nativeImageBackedTexture);
            }
            catch (RuntimeException runtimeException) {
                nativeImageBackedTexture.close();
                throw runtimeException;
            }
            ShaderManager.check((RenderPipeline)com.blacklist.loader.features.render.wq.v.g);
            wq.s[hornStyle.ordinal()] = nativeImageBackedTexture;
            wq.F[hornStyle.ordinal()] = PostEffects.resourceGeneration;
            if (hornStyle != Headwear.HornStyle.FIERY) {
                BlacklistLog.info((String)"ChinaHat", (String)"{} texture ready", (Object[])new Object[]{hornStyle.label});
            }
        }
    }

    public static RenderLayer j() {
        return wq.Q(Headwear.HornStyle.FIERY);
    }

    public static RenderLayer Q(Headwear.HornStyle hornStyle) {
        return com.blacklist.loader.features.render.wq.v.r[hornStyle.ordinal()];
    }

    static RenderPipeline U() {
        return com.blacklist.loader.features.render.wq.v.g;
    }

    public static void R(VertexConsumer vertexConsumer, Matrix4f matrix4f, r r10, double d2) {
        float f2 = (float)d2;
        float[] fArray = r10.R;
        float[] fArray2 = r10.q;
        for (int n2 : r10.T) {
            vertexConsumer.vertex((Matrix4fc)matrix4f, fArray[n2 * 3] * f2, -0.5f - fArray[n2 * 3 + 1] * f2, fArray[n2 * 3 + 2] * f2).texture(fArray2[n2 * 2], fArray2[n2 * 2 + 1]).color(r10.H[n2]);
        }
        RenderProfiler.add((String)"China Hat horns triangles", (long)r10.B());
    }

    public static void T(VertexConsumer vertexConsumer, Matrix4f matrix4f, r r10, double d2) {
        float f2 = (float)d2;
        float[] fArray = r10.R;
        float[] fArray2 = r10.q;
        for (int n2 : r10.b) {
            for (int i2 = 0; i2 < 3; ++i2) {
                int n3 = r10.T[n2 * 3 + i2];
                vertexConsumer.vertex((Matrix4fc)matrix4f, fArray[n3 * 3] * f2, -0.5f - fArray[n3 * 3 + 1] * f2, fArray[n3 * 3 + 2] * f2).texture(fArray2[n3 * 2], fArray2[n3 * 2 + 1]).color(r10.o[n3]);
            }
        }
    }

    static int M(float f2) {
        int n2 = Math.round(Math.clamp(f2, 0.0f, 1.0f) * 255.0f);
        return 0xFF000000 | n2 << 16 | n2 << 8 | n2;
    }

    static {
        a = Headwear.HornStyle.values().length;
        M = new Identifier[a];
        s = new NativeImageBackedTexture[a];
        F = new long[a];
        j = new int[a];
        d = new int[a];
        coreColors = new int[a];
        n = -1L;
        for (Headwear.HornStyle hornStyle : Headwear.HornStyle.values()) {
            String string = hornStyle == Headwear.HornStyle.FIERY ? "" : "_" + hornStyle.name().toLowerCase(Locale.ROOT);
            wq.M[hornStyle.ordinal()] = Identifier.of("blacklist-client", "dynamic/china_hat_horns" + string);
            wq.F[hornStyle.ordinal()] = -1L;
        }
    }

    public static final class r {
        private final float[] R;
        private final float[] q;
        private final int[] H;
        private final int[] o;
        private final int[] T;
        private final int[] b;
        private final float L;
        private final float E;

        public r(float[] fArray, float[] fArray2, int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, float f2, float f3) {
            this.R = fArray;
            this.q = fArray2;
            this.H = nArray;
            this.o = nArray2;
            this.T = nArray3;
            this.b = nArray4;
            this.L = f2;
            this.E = f3;
        }

        public int v() {
            return this.H.length;
        }

        public int B() {
            return this.T.length / 3;
        }




        public float[] V() {
            return this.R;
        }

        public float[] Y() {
            return this.q;
        }

        public int[] T() {
            return this.H;
        }

        public int[] p() {
            return this.o;
        }

        public int[] U() {
            return this.T;
        }

        public int[] q() {
            return this.b;
        }

        public float l() {
            return this.L;
        }

        public float L() {
            return this.E;
        }
    }

    private static final class v {
        static final RenderPipeline g = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET).withLocation(Identifier.of("blacklist-client", "china_hat_horns")).withFragmentShader(Identifier.of("blacklist-client", "particle/sprite")).withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.TRIANGLES).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(true).withoutBlend().withCull(true).build();
        static final RenderLayer[] r = new RenderLayer[a];

        private v() {
        }

        static {
            for (Headwear.HornStyle hornStyle : Headwear.HornStyle.values()) {
                com.blacklist.loader.features.render.wq.v.r[hornStyle.ordinal()] = RenderLayer.of((String)(hornStyle == Headwear.HornStyle.FIERY ? "blacklist_china_hat_horns" : "blacklist_china_hat_horns_" + hornStyle.name().toLowerCase(Locale.ROOT)), RenderSetup.builder(g).texture("Sampler0", M[hornStyle.ordinal()]).build());
            }
        }
    }
}


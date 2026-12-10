/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.ShaderManager
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.wq;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class wb {
    private static wq.r L;
    private static boolean C;

    private wb() {
    }

    public static wq.r V() {
        if (L != null || C) {
            return L;
        }
        try (InputStream inputStream = wb.class.getResourceAsStream("/assets/blacklist-client/models/hats/dominus.bin");){
            if (inputStream == null) {
                throw new IOException("missing resource");
            }
            L = wb.g(inputStream.readAllBytes());
            BlacklistLog.info((String)"ChinaHat", (String)"Dominus mesh loaded; {} triangles, {} vertices, {} blocks above the head", (Object[])new Object[]{L.B(), L.v(), String.format(Locale.ROOT, "%.3f", Float.valueOf(L.l()))});
        }
        catch (IOException | RuntimeException exception) {
            C = true;
            BlacklistLog.error((String)"ChinaHat", (String)"Dominus mesh unavailable; Dominus hidden until restart", (Throwable)exception);
        }
        return L;
    }

    public static wq.r g(byte[] byArray) {
        return wq.J(byArray, false);
    }

    public static double X(double d2) {
        wq.r r10 = wb.V();
        return r10 == null ? 0.0 : (double)r10.l() * d2;
    }

    public static RenderLayer B() {
        if (m.S != (long)PostEffects.resourceGeneration) {
            ShaderManager.check((RenderPipeline)wq.U());
            m.S = PostEffects.resourceGeneration;
        }
        return m.Q;
    }

    static int h(int n2, int n3) {
        int n4 = -16777216;
        int n5 = n2 & 0xFF;
        for (int i2 = 16; i2 >= 0; i2 -= 8) {
            n4 |= ((n3 >> i2 & 0xFF) * n5 + 127) / 255 << i2;
        }
        return n4;
    }

    public static void P(VertexConsumer vertexConsumer, Matrix4f matrix4f, wq.r r10, double d2, int n2) {
        float f2 = (float)d2;
        float[] fArray = r10.V();
        float[] fArray2 = r10.Y();
        int[] nArray = r10.T();
        for (int n3 : r10.U()) {
            vertexConsumer.vertex((Matrix4fc)matrix4f, fArray[n3 * 3] * f2, -0.5f - fArray[n3 * 3 + 1] * f2, fArray[n3 * 3 + 2] * f2).texture(fArray2[n3 * 2], fArray2[n3 * 2 + 1]).color(wb.h(nArray[n3], n2));
        }
        RenderProfiler.add((String)"China Hat Dominus triangles", (long)r10.B());
    }

    private static final class m {
        static final RenderLayer Q = RenderLayer.of("blacklist_china_hat_dominus", RenderSetup.builder(wq.U()).texture("Sampler0", Identifier.of("blacklist-client", "models/hats/dominus.png")).build());
        static long S = -1L;

        private m() {
        }
    }
}


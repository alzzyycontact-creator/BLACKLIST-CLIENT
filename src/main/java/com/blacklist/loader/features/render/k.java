/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.BoneSpike
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.roblox.KorbloxLook
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.BoneSpike;
import com.blacklist.loader.features.render.rq;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.roblox.KorbloxLook;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.model.ModelPart;

public final class k
implements BoneSpike {
    private static final Identifier W = Identifier.of("blacklist-client", "dynamic/korblox_leg");
    private static final int O = 0xF000F0;
    private static final int H = 64;
    private static int c = -1;
    private static int L = -1;

    public boolean prepare() {
        return k.p();
    }

    public void submit(MatrixStack matrixStack, RenderCommandQueue renderCommandQueue, ModelPart modelPart, KorbloxLook korbloxLook, int n2, int n3, boolean bl) {
        k.f(matrixStack, renderCommandQueue, modelPart, korbloxLook, n2, n3, bl);
    }

    static boolean p() {
        int n2 = PostEffects.resourceGeneration;
        if (c == n2) {
            return true;
        }
        if (L == n2) {
            return false;
        }
        try {
            NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(() -> "Blacklist Korblox leg", 64, 64, false);
            try {
                int[] nArray = rq.j();
                NativeImage nativeImage = nativeImageBackedTexture.getImage();
                for (int i2 = 0; i2 < nArray.length; ++i2) {
                    nativeImage.setColorArgb(i2 % 64, i2 / 64, nArray[i2]);
                }
                nativeImageBackedTexture.upload();
                MinecraftClient.getInstance().getTextureManager().registerTexture(W, nativeImageBackedTexture);
            }
            catch (RuntimeException runtimeException) {
                nativeImageBackedTexture.close();
                throw runtimeException;
            }
            c = n2;
            BlacklistLog.info((String)"Korblox", (String)"Leg ready: {} faces, generated {}x{} texture, resource generation {}", (Object[])new Object[]{rq.U().l(), 64, 64, n2});
            return true;
        }
        catch (RuntimeException runtimeException) {
            L = n2;
            BlacklistLog.error((String)"Korblox", (String)"Leg texture unavailable; native legs stay until resource reload", (Throwable)runtimeException);
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void f(MatrixStack matrixStack, RenderCommandQueue renderCommandQueue, ModelPart modelPart, KorbloxLook korbloxLook, int n2, int n3, boolean bl) {
        matrixStack.push();
        try {
            modelPart.applyTransform(matrixStack);
            renderCommandQueue.submitCustom(matrixStack, a.X, (entry, vertexConsumer) -> k.o(entry, vertexConsumer, korbloxLook, n2, n3, bl, false));
            if (korbloxLook.glow() > 0.0f) {
                renderCommandQueue.submitCustom(matrixStack, a.t, (entry, vertexConsumer) -> k.o(entry, vertexConsumer, korbloxLook, 0xF000F0, OverlayTexture.DEFAULT_UV, bl, true));
            }
        }
        finally {
            matrixStack.pop();
        }
    }

    public void render(MatrixStack matrixStack, VertexConsumerProvider$Immediate immediate, ModelPart modelPart, KorbloxLook korbloxLook, int n2, int n3, boolean bl) {
        k.C(matrixStack, immediate, modelPart, korbloxLook, n2, n3, bl);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void C(MatrixStack matrixStack, VertexConsumerProvider$Immediate immediate, ModelPart modelPart, KorbloxLook korbloxLook, int n2, int n3, boolean bl) {
        matrixStack.push();
        try {
            modelPart.applyTransform(matrixStack);
            k.o(matrixStack.peek(), immediate.getBuffer(a.X), korbloxLook, n2, n3, bl, false);
            if (korbloxLook.glow() > 0.0f) {
                k.o(matrixStack.peek(), immediate.getBuffer(a.t), korbloxLook, 0xF000F0, OverlayTexture.DEFAULT_UV, bl, true);
            }
            immediate.draw();
        }
        finally {
            matrixStack.pop();
        }
    }

    static void o(MatrixStack$Entry entry, VertexConsumer vertexConsumer, KorbloxLook korbloxLook, int n2, int n3, boolean bl, boolean bl2) {
        long l5 = RenderProfiler.begin();
        rq.c c2 = rq.U();
        float[] fArray = c2.v();
        float[] fArray2 = c2.b();
        float[] fArray3 = new float[6];
        int[] nArray = c2.h();
        float f2 = bl2 ? 0.5f : 0.0f;
        for (int i2 = 0; i2 < c2.l(); ++i2) {
            for (int i3 = 0; i3 < 4; ++i3) {
                int n4 = nArray[i2 * 4 + (bl ? (4 - i3) % 4 : i3)];
                rq.l(c2, n4, korbloxLook.length(), korbloxLook.thickness(), bl, fArray3);
                int n5 = bl2 ? rq.E(korbloxLook.tip(), korbloxLook.glow(), fArray2[n4]) : rq.O(korbloxLook.hip(), korbloxLook.tip(), fArray2[n4]);
                vertexConsumer.vertex(entry, fArray3[0] / 16.0f, fArray3[1] / 16.0f, fArray3[2] / 16.0f).color(n5).texture(fArray[n4 * 2] + f2, fArray[n4 * 2 + 1]).overlay(n3).light(n2).normal(entry, fArray3[3], fArray3[4], fArray3[5]);
            }
        }
        RenderProfiler.end((String)"Korblox", (long)l5);
    }

    private static final class a {
        static final RenderLayer X = RenderLayers.entityCutout(W);
        static final RenderLayer t = RenderLayers.eyes(W);

        private a() {
        }
    }
}


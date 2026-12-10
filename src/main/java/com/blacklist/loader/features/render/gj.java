/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.module.modules.render.PlayerModel
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.emote.EmoteAnimation$Part
 *  com.blacklist.render.emote.EmoteRenderState
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.b2;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.EmoteRenderState;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Arm;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourceManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

public final class gj {
    private static final Identifier c = gj.S("textures/particles/cash.png");
    private static final Identifier K = gj.S("dynamic/cash_fan");
    public static final int h = 4;
    private static NativeImageBackedTexture l;
    private static long D;
    private static long F;

    private gj() {
    }

    private static Identifier S(String string) {
        return Identifier.of("blacklist-client", string);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean N(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n2) {
        EmoteRenderState emoteRenderState = (EmoteRenderState)playerEntityRenderState;
        float f2 = emoteRenderState.blacklist$emoteWeight();
        if (f2 <= 0.0f || !"cash_fans".equals(emoteRenderState.blacklist$emoteProp())) {
            return false;
        }
        PlayerModel playerModel = PlayerModel.getInstance();
        if (playerModel != null && playerModel.isModelState((EntityRenderState)playerEntityRenderState)) {
            return false;
        }
        float[] fArray = emoteRenderState.blacklist$emoteSample();
        int n3 = EmoteAnimation.Part.PROP.ordinal() * 10;
        double d2 = gj.j(fArray[n3 + 7], 1.0) * (double)f2;
        if (!gj.x()) {
            return false;
        }
        if (d2 < 0.001) {
            return true;
        }
        double d3 = gj.j(fArray[n3 + 3], 0.0);
        double d4 = gj.j(fArray[n3 + 4], 0.0);
        double d5 = gj.j(fArray[n3 + 5], 0.0);
        double d6 = gj.j(fArray[n3 + 8], 0.0);
        for (Arm arm : Arm.values()) {
            float[] fArray2 = b2.y(arm == Arm.RIGHT, d3, d4, d5, d6, d2, emoteRenderState.blacklist$emoteCycle());
            matrixStack.push();
            try {
                playerEntityModel.setArmAngle(playerEntityRenderState, arm, matrixStack);
                orderedRenderCommandQueue.submitCustom(matrixStack, i.X, (entry, vertexConsumer) -> gj.p(fArray2, entry, vertexConsumer, n2));
            }
            finally {
                matrixStack.pop();
            }
        }
        com.blacklist.loader.WorldSmoke.propRendered("cash_fans");
        RenderProfiler.count((String)"Cash fan bills", (long)14L);
        return true;
    }

    private static double j(float f2, double d2) {
        return Float.isNaN(f2) ? d2 : (double)f2;
    }

    private static void p(float[] fArray, MatrixStack.Entry entry, VertexConsumer vertexConsumer, int n2) {
        for (int i2 = 0; i2 < fArray.length; i2 += 9) {
            int n3 = Math.round(Math.clamp(fArray[i2 + 8], 0.0f, 1.0f) * 255.0f);
            vertexConsumer.vertex(entry, fArray[i2], fArray[i2 + 1], fArray[i2 + 2]).color(0xFF000000 | n3 * 65793).texture(fArray[i2 + 3], fArray[i2 + 4]).overlay(OverlayTexture.DEFAULT_UV).light(n2).normal(entry, fArray[i2 + 5], fArray[i2 + 6], fArray[i2 + 7]);
        }
    }

    public static Identifier menuTexture() { return x() ? K : null; }

    private static boolean x() {
        if (F == (long)PostEffects.resourceGeneration) {
            return false;
        }
        if (l != null && D == (long)PostEffects.resourceGeneration) {
            return true;
        }
        try {
            gj.U();
            return true;
        }
        catch (IOException | RuntimeException exception) {
            F = PostEffects.resourceGeneration;
            l = null;
            BlacklistLog.error((String)"Emotes", (String)"Cash fan atlas unavailable; Money Spread shows held items until resource reload", (Throwable)exception);
            return false;
        }
    }

    private static void U() throws IOException {
        int[] nArray;
        int n2;
        int n3;
        AutoCloseable autoCloseable;
        ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();
        try (java.io.InputStream autoCloseable2 = resourceManager.getResourceOrThrow(c).getInputStream();){
            autoCloseable = NativeImage.read((InputStream)autoCloseable2);
            try {
                n3 = ((NativeImage)autoCloseable).getWidth() / 4;
                n2 = ((NativeImage)autoCloseable).getHeight() / 4;
                if (n3 * 4 != ((NativeImage)autoCloseable).getWidth() || n2 * 4 != ((NativeImage)autoCloseable).getHeight()) {
                    throw new IOException("Cash atlas size " + ((NativeImage)autoCloseable).getWidth() + "x" + ((NativeImage)autoCloseable).getHeight() + " is not a multiple of 4");
                }
                nArray = gj.y(((NativeImage)autoCloseable).copyPixelsArgb(), ((NativeImage)autoCloseable).getWidth(), ((NativeImage)autoCloseable).getHeight(), 4);
            }
            finally {
                if (autoCloseable != null) {
                    ((NativeImage)autoCloseable).close();
                }
            }
        }
        NativeImage autoCloseable2 = new NativeImage(n3, n2, false);
        try {
            for (int i2 = 0; i2 < nArray.length; ++i2) {
                ((NativeImage)autoCloseable2).setColorArgb(i2 % n3, i2 / n3, nArray[i2]);
            }
            autoCloseable = new NativeImageBackedTexture(() -> "Blacklist cash fan", (NativeImage)autoCloseable2);
        }
        catch (RuntimeException runtimeException) {
            ((NativeImage)autoCloseable2).close();
            throw runtimeException;
        }
        try {
            MinecraftClient.getInstance().getTextureManager().registerTexture(K, (AbstractTexture)autoCloseable);
        }
        catch (RuntimeException runtimeException) {
            ((NativeImageBackedTexture)autoCloseable).close();
            throw runtimeException;
        }
        l = (NativeImageBackedTexture)autoCloseable;
        D = PostEffects.resourceGeneration;
        BlacklistLog.info((String)"Emotes", (String)"Cash fan atlas ready: {}x{}, resource generation {}", (Object[])new Object[]{n3, n2, D});
    }

    public static int[] y(int[] nArray, int n2, int n3, int n4) {
        int n5;
        int n6;
        int n7;
        int n8;
        long l5;
        long l9;
        long l10;
        int n9;
        int n10 = n2 / n4;
        int n11 = n3 / n4;
        int[] nArray2 = new int[n10 * n11];
        for (n9 = 0; n9 < n11; ++n9) {
            for (int i2 = 0; i2 < n10; ++i2) {
                long l11 = 0L;
                l10 = 0L;
                l9 = 0L;
                l5 = 0L;
                for (n8 = 0; n8 < n4; ++n8) {
                    for (n7 = 0; n7 < n4; ++n7) {
                        n6 = nArray[(n9 * n4 + n8) * n2 + i2 * n4 + n7];
                        n5 = n6 >>> 24;
                        l11 += (long)n5;
                        l10 += (long)((n6 >> 16 & 0xFF) * n5);
                        l9 += (long)((n6 >> 8 & 0xFF) * n5);
                        l5 += (long)((n6 & 0xFF) * n5);
                    }
                }
                if (l11 == 0L) continue;
                n8 = (int)Math.round((double)l11 / (double)(n4 * n4));
                nArray2[n9 * n10 + i2] = n8 << 24 | (int)Math.round((double)l10 / (double)l11) << 16 | (int)Math.round((double)l9 / (double)l11) << 8 | (int)Math.round((double)l5 / (double)l11);
            }
        }
        for (n9 = 0; n9 < 2; ++n9) {
            int[] nArray3 = (int[])nArray2.clone();
            for (int i3 = 0; i3 < n11; ++i3) {
                for (int i4 = 0; i4 < n10; ++i4) {
                    if (nArray2[i3 * n10 + i4] >>> 24 != 0) continue;
                    l10 = 0L;
                    l9 = 0L;
                    l5 = 0L;
                    n8 = 0;
                    for (n7 = -1; n7 <= 1; ++n7) {
                        for (n6 = -1; n6 <= 1; ++n6) {
                            int n12;
                            n5 = i4 + n6;
                            int n13 = i3 + n7;
                            if (n5 < 0 || n13 < 0 || n5 >= n10 || n13 >= n11 || (n12 = nArray2[n13 * n10 + n5]) >>> 24 < 128) continue;
                            l10 += (long)(n12 >> 16 & 0xFF);
                            l9 += (long)(n12 >> 8 & 0xFF);
                            l5 += (long)(n12 & 0xFF);
                            ++n8;
                        }
                    }
                    if (n8 <= 0) continue;
                    nArray3[i3 * n10 + i4] = 0xFF000000 | (int)(l10 / (long)n8) << 16 | (int)(l9 / (long)n8) << 8 | (int)(l5 / (long)n8);
                }
            }
            nArray2 = nArray3;
        }
        return nArray2;
    }

    static {
        D = -1L;
        F = -1L;
    }

    private static final class i {
        static final RenderLayer X = RenderLayer.of("blacklist_cash_fan", RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT).texture("Sampler0", K, () -> RenderSystem.getSamplerCache().get(FilterMode.LINEAR)).useLightmap().useOverlay().crumbling().outlineMode(RenderSetup.OutlineMode.AFFECTS_OUTLINE).build());

        private i() {
        }
    }
}


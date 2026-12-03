/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.module.modules.render.PlayerModel
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.emote.CryptoMine
 *  com.blacklist.render.emote.EmoteAnimation$Part
 *  com.blacklist.render.emote.EmoteRenderState
 *  com.blacklist.render.emote.PropMesh
 *  com.blacklist.render.emote.PropMesh$Data
 *  com.blacklist.render.emote.Rifle
 *  com.blacklist.render.emote.RifleRenderer
 */
package com.blacklist.loader.features.render;

import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.emote.CryptoMine;
import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.EmoteRenderState;
import com.blacklist.render.emote.PropMesh;
import com.blacklist.render.emote.Rifle;
import com.blacklist.render.emote.RifleRenderer;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

public final class wg {
    private static final Identifier t = wg.h("models/emotes/diamond_pickaxe/mesh.bin");
    private static final Identifier d = wg.h("models/emotes/diamond_pickaxe/albedo.png");
    private static float[] c;
    private static long u;
    private static long k;

    private wg() {
    }

    private static Identifier h(String string) {
        return Identifier.of("blacklist-client", string);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean e(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n2) {
        int n3;
        EmoteRenderState emoteRenderState = (EmoteRenderState)playerEntityRenderState;
        float f2 = emoteRenderState.blacklist$emoteWeight();
        if (f2 <= 0.0f || !"crypto_rock".equals(emoteRenderState.blacklist$emoteProp())) {
            return false;
        }
        PlayerModel playerModel = PlayerModel.getInstance();
        if (playerModel != null && playerModel.isModelState((EntityRenderState)playerEntityRenderState)) {
            return false;
        }
        if (!wg.N()) {
            return false;
        }
        float[] fArray = emoteRenderState.blacklist$emoteSample();
        double d2 = wg.I(fArray[(n3 = EmoteAnimation.Part.TOOL.ordinal() * 10) + 7], 1.0) * (double)f2;
        if (d2 < 0.001) {
            return true;
        }
        matrixStack.push();
        try {
            playerEntityModel.getRootPart().applyTransform(matrixStack);
            CryptoMine.placeTool((MatrixStack)matrixStack, (double)wg.I(fArray[n3], 0.0), (double)wg.I(fArray[n3 + 1], 0.0), (double)wg.I(fArray[n3 + 2], 0.0), (double)wg.I(fArray[n3 + 3], 0.0), (double)wg.I(fArray[n3 + 4], 0.0), (double)wg.I(fArray[n3 + 5], 0.0), (double)d2);
            float[] fArray2 = c;
            orderedRenderCommandQueue.submitCustom(matrixStack, RenderLayers.entitySolid(d), (entry, vertexConsumer) -> RifleRenderer.emit((float[])fArray2, (MatrixStack$Entry)entry, (VertexConsumer)vertexConsumer, (int)n2));
            RenderProfiler.count((String)"Pickaxe quads", (long)(fArray2.length / 8 / 4));
        }
        finally {
            matrixStack.pop();
        }
        return true;
    }

    private static double I(float f2, double d2) {
        return Float.isNaN(f2) ? d2 : (double)f2;
    }

    private static boolean N() {
        boolean bl;
        block10: {
            if (k == (long)PostEffects.resourceGeneration) {
                return false;
            }
            if (c != null && u == (long)PostEffects.resourceGeneration) {
                return true;
            }
            InputStream inputStream = MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(t).getInputStream();
            try {
                MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(d);
                c = Rifle.quads((PropMesh.Data)PropMesh.load((InputStream)inputStream));
                u = PostEffects.resourceGeneration;
                BlacklistLog.info((String)"Emotes", (String)"Pickaxe ready: {} quads, resource generation {}", (Object[])new Object[]{c.length / 8 / 4, u});
                bl = true;
                if (inputStream == null) break block10;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException | RuntimeException exception) {
                    k = PostEffects.resourceGeneration;
                    c = null;
                    BlacklistLog.error((String)"Emotes", (String)"Pickaxe model unavailable; Crypto Mining shows held items until resource reload", (Throwable)exception);
                    return false;
                }
            }
            inputStream.close();
        }
        return bl;
    }

    static {
        u = -1L;
        k = -1L;
    }
}


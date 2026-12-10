/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.client.render.RenderLayers
 *  net.minecraft.util.Arm
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.util.math.MatrixStack$Entry
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.render.OverlayTexture
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 */
package com.blacklist.render.emote;

import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.EmoteRenderState;
import com.blacklist.render.emote.HitProp;
import com.blacklist.render.emote.RifleRenderer;
import com.blacklist.render.emote.Vape;
import com.blacklist.render.emote.Yart;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

public final class YartRenderer {
    private static final int Y = 16742436;
    private static final int B = 5949695;
    private static final Map<HitProp, Long> k = new EnumMap<HitProp, Long>(HitProp.class);
    private static final Map<HitProp, Long> S = new EnumMap<HitProp, Long>(HitProp.class);

    private YartRenderer() {
    }

    public static Identifier texture(HitProp hitProp) {
        return Identifier.of((String)"blacklist-client", (String)("models/emotes/" + hitProp.model + "/albedo.png"));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean submitArm(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState, Arm arm, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n) {
        int n2;
        if (arm != Arm.RIGHT) {
            return false;
        }
        EmoteRenderState emoteRenderState = (EmoteRenderState)playerEntityRenderState;
        float f = emoteRenderState.blacklist$emoteWeight();
        HitProp hitProp = HitProp.of(emoteRenderState.blacklist$emoteProp());
        if (f <= 0.0f || hitProp == null) {
            return false;
        }
        PlayerModel playerModel = PlayerModel.getInstance();
        if (playerModel != null && playerModel.isModelState((EntityRenderState)playerEntityRenderState)) {
            return false;
        }
        if (!YartRenderer.ready(hitProp)) {
            return false;
        }
        float[] fArray = emoteRenderState.blacklist$emoteSample();
        double d = YartRenderer.C(fArray[(n2 = EmoteAnimation.Part.PROP.ordinal() * 10) + 7], 1.0) * (double)f;
        if (d < 0.001) {
            return true;
        }
        matrixStack.push();
        try {
            playerEntityModel.setArmAngle(playerEntityRenderState, Arm.RIGHT, matrixStack);
            hitProp.place(matrixStack, YartRenderer.C(fArray[n2 + 3], 0.0), YartRenderer.C(fArray[n2 + 4], 0.0), YartRenderer.C(fArray[n2 + 5], 0.0), d);
            YartRenderer.draw(hitProp, matrixStack, orderedRenderCommandQueue, n, hitProp.glow(emoteRenderState.blacklist$emoteCycle()) * f);
            com.blacklist.loader.WorldSmoke.propRendered(hitProp.model);
        }
        finally {
            matrixStack.pop();
        }
        return true;
    }

    public static void draw(HitProp hitProp, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, float f) {
        Identifier identifier = YartRenderer.texture(hitProp);
        int n2 = 0xFF000000 | YartRenderer.t(hitProp == HitProp.YART ? 16742436 : 5949695, f);
        if (hitProp == HitProp.YART) {
            orderedRenderCommandQueue.submitCustom(matrixStack, RenderLayers.entitySolid((Identifier)identifier), (entry, vertexConsumer) -> RifleRenderer.emit(Yart.BODY, entry, vertexConsumer, n));
            if (f > 0.0f) {
                orderedRenderCommandQueue.getBatchingQueue(1).submitCustom(matrixStack, RenderLayers.eyes((Identifier)identifier), (entry, vertexConsumer) -> YartRenderer.N(Yart.EMBER_SHELL, entry, vertexConsumer, n2));
            }
            RenderProfiler.count("Yart quads", (Yart.BODY.length + Yart.EMBER_SHELL.length) / 8 / 4);
            return;
        }
        orderedRenderCommandQueue.submitCustom(matrixStack, RenderLayers.entitySolid((Identifier)identifier), (entry, vertexConsumer) -> RifleRenderer.emit(Vape.SOLID, entry, vertexConsumer, n));
        orderedRenderCommandQueue.getBatchingQueue(1).submitCustom(matrixStack, RenderLayers.entityTranslucent((Identifier)identifier), (entry, vertexConsumer) -> RifleRenderer.emit(Vape.TANK, entry, vertexConsumer, n));
        if (f > 0.0f) {
            orderedRenderCommandQueue.getBatchingQueue(2).submitCustom(matrixStack, RenderLayers.eyes((Identifier)identifier), (entry, vertexConsumer) -> YartRenderer.N(Vape.LIT, entry, vertexConsumer, n2));
        }
        RenderProfiler.count("Yart quads", (Vape.SOLID.length + Vape.TANK.length + Vape.LIT.length) / 8 / 4);
    }

    private static int t(int n, float f) {
        float f2 = Math.clamp(f, 0.0f, 1.0f);
        return Math.round((float)(n >> 16 & 0xFF) * f2) << 16 | Math.round((float)(n >> 8 & 0xFF) * f2) << 8 | Math.round((float)(n & 0xFF) * f2);
    }

    private static double C(float f, double d) {
        return Float.isNaN(f) ? d : (double)f;
    }

    private static void N(float[] fArray, MatrixStack.Entry entry, VertexConsumer vertexConsumer, int n) {
        for (int i = 0; i < fArray.length; i += 8) {
            vertexConsumer.vertex(entry, fArray[i], fArray[i + 1], fArray[i + 2]).color(n).texture(fArray[i + 3], fArray[i + 4]).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(entry, fArray[i + 5], fArray[i + 6], fArray[i + 7]);
        }
    }

    public static boolean ready(HitProp hitProp) {
        long l = PostEffects.resourceGeneration;
        if (Long.valueOf(l).equals(S.get((Object)hitProp))) {
            return false;
        }
        if (Long.valueOf(l).equals(k.get((Object)hitProp))) {
            return true;
        }
        try {
            MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(YartRenderer.texture(hitProp));
            k.put(hitProp, l);
            BlacklistLog.info("Yart", "{} palette ready for resource generation {}", hitProp.label, l);
            return true;
        }
        catch (IOException | RuntimeException exception) {
            S.put(hitProp, l);
            BlacklistLog.error("Yart", hitProp.label + " palette unavailable; held items stay visible until resource reload", exception);
            return false;
        }
    }
}


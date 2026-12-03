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
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Vector3f
 */
package com.blacklist.render.emote;

import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.EmoteRenderState;
import com.blacklist.render.emote.PropMesh;
import com.blacklist.render.emote.Rifle;
import java.io.IOException;
import java.io.InputStream;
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
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Vector3f;

public final class RifleRenderer {
    private static final Identifier u = RifleRenderer.s("models/emotes/ak47/mesh.bin");
    private static final Identifier g = RifleRenderer.s("models/emotes/ak47/albedo.png");
    private static final int A = 0xF000F0;
    private static float[] f;
    private static long v;
    private static long y;

    private RifleRenderer() {
    }

    private static Identifier s(String string) {
        return Identifier.of((String)"blacklist-client", (String)string);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean submit(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n) {
        int n2;
        EmoteRenderState emoteRenderState = (EmoteRenderState)playerEntityRenderState;
        float f = emoteRenderState.blacklist$emoteWeight();
        if (f <= 0.0f || !"ak47".equals(emoteRenderState.blacklist$emoteProp())) {
            return false;
        }
        PlayerModel playerModel = PlayerModel.getInstance();
        if (playerModel != null && playerModel.isModelState((EntityRenderState)playerEntityRenderState)) {
            return false;
        }
        if (!RifleRenderer.v()) {
            return false;
        }
        float[] fArray = emoteRenderState.blacklist$emoteSample();
        double d = RifleRenderer.U(fArray[(n2 = EmoteAnimation.Part.PROP.ordinal() * 10) + 7], 1.0) * (double)f;
        if (d < 0.001) {
            return true;
        }
        boolean bl = RifleRenderer.U(fArray[n2 + 9], 0.0) >= 0.5;
        matrixStack.push();
        try {
            if (bl) {
                playerEntityModel.method_72859(playerEntityRenderState, Arm.field_6183, matrixStack);
            } else {
                playerEntityModel.getRootPart().applyTransform(matrixStack);
                playerEntityModel.body.applyTransform(matrixStack);
            }
            Rifle.place(matrixStack, bl, RifleRenderer.U(fArray[n2 + 3], 0.0), RifleRenderer.U(fArray[n2 + 4], 0.0), RifleRenderer.U(fArray[n2 + 5], 0.0), d);
            float[] fArray2 = RifleRenderer.f;
            orderedRenderCommandQueue.submitCustom(matrixStack, RenderLayers.entitySolid((Identifier)g), (entry, vertexConsumer) -> RifleRenderer.emit(fArray2, entry, vertexConsumer, n));
            RenderProfiler.count("Rifle quads", fArray2.length / 8 / 4);
            if (bl && f >= 0.999f) {
                RifleRenderer.X(matrixStack, orderedRenderCommandQueue, n, emoteRenderState.blacklist$emoteCycle());
            }
        }
        finally {
            matrixStack.pop();
        }
        return true;
    }

    private static void X(MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, float f) {
        Vector3f vector3f;
        float[] fArray = Rifle.glow(f);
        if (fArray.length > 0) {
            orderedRenderCommandQueue.getBatchingQueue(1).submitCustom(matrixStack, RenderLayers.eyes((Identifier)g), (entry, vertexConsumer) -> RifleRenderer.emit(fArray, entry, vertexConsumer, 0xF000F0));
        }
        if (!((vector3f = new Matrix3f((Matrix3fc)matrixStack.peek().getNormalMatrix()).invert().transform(new Vector3f(0.0f, -1.0f, 0.0f))).lengthSquared() > 1.0E-8f)) {
            return;
        }
        float[] fArray2 = Rifle.casings(f, vector3f.normalize());
        if (fArray2.length > 0) {
            orderedRenderCommandQueue.submitCustom(matrixStack, RenderLayers.entitySolid((Identifier)g), (entry, vertexConsumer) -> RifleRenderer.emit(fArray2, entry, vertexConsumer, n));
        }
    }

    private static double U(float f, double d) {
        return Float.isNaN(f) ? d : (double)f;
    }

    public static void emit(float[] fArray, MatrixStack$Entry entry, VertexConsumer vertexConsumer, int n) {
        for (int i = 0; i < fArray.length; i += 8) {
            vertexConsumer.vertex(entry, fArray[i], fArray[i + 1], fArray[i + 2]).color(-1).texture(fArray[i + 3], fArray[i + 4]).overlay(OverlayTexture.DEFAULT_UV).light(n).normal(entry, fArray[i + 5], fArray[i + 6], fArray[i + 7]);
        }
    }

    private static boolean v() {
        boolean bl;
        block10: {
            if (y == (long)PostEffects.resourceGeneration) {
                return false;
            }
            if (f != null && v == (long)PostEffects.resourceGeneration) {
                return true;
            }
            InputStream inputStream = MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(u).getInputStream();
            try {
                MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(g);
                f = Rifle.quads(PropMesh.load(inputStream));
                v = PostEffects.resourceGeneration;
                BlacklistLog.info("Emotes", "Rifle ready: {} quads, resource generation {}", f.length / 8 / 4, v);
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
                    y = PostEffects.resourceGeneration;
                    f = null;
                    BlacklistLog.error("Emotes", "Rifle model unavailable; AK Spray shows held items until resource reload", exception);
                    return false;
                }
            }
            inputStream.close();
        }
        return bl;
    }

    static {
        v = -1L;
        y = -1L;
    }
}


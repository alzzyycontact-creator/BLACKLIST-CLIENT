/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.RenderBatch
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.ShaderManager
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.bx;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class wo {
    public static final String B = "Banana";
    private static final Identifier u = Identifier.of("blacklist-client", "models/player/banana/mesh.bin");
    private static final RenderLayer q = RenderLayer.of("blacklist_banana_player", RenderSetup.builder(RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET).withLocation(Identifier.of("blacklist-client", "banana_player")).withFragmentShader(Identifier.of("blacklist-client", "particle/sprite")).withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(true).withoutBlend().withCull(true).build()).texture("Sampler0", Identifier.of("blacklist-client", "models/player/banana/albedo.png")).build());
    private static bx.r t;
    private static long k;

    public static boolean z() {
        return t != null && k == (long)PostEffects.resourceGeneration;
    }

    public static bx.r Z() {
        if (!wo.z()) {
            throw new IllegalStateException("Banana asset is not prepared");
        }
        return t;
    }

    public static void prepare() {
        if (wo.z()) {
            return;
        }
        t = null;
        try (InputStream inputStream = MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(u).getInputStream();){
            bx.r r10 = bx.L(inputStream);
            ShaderManager.check((RenderPipeline)q.getRenderPipeline());
            t = r10;
            k = PostEffects.resourceGeneration;
            BlacklistLog.debug((String)B, (String)"Mesh ready: {} triangles, {} vertices, {} bones, resource generation {}", (Object[])new Object[]{t.i(), t.T(), 11, k});
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Banana asset load failed; reload resources to retry", iOException);
        }
    }

    public static void R(MatrixStack matrixStack, RenderBatch renderBatch, Matrix4f matrix4f, bx bx2) {
        if (!wo.z()) {
            return;
        }
        Matrix4f matrix4f2 = new Matrix4f((Matrix4fc)matrixStack.peek().getPositionMatrix()).mul((Matrix4fc)matrix4f);
        Render3D.texturedModel((RenderBatch)renderBatch, (RenderLayer)q, (Matrix4f)matrix4f2, (float[])bx2.x(), (int[])bx2.s());
        RenderProfiler.add((String)"Banana triangles", (long)(bx2.s().length / 3));
    }

    private wo() {
    }

    static {
        k = -1L;
    }
}


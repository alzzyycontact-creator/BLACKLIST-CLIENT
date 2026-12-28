/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.vertex.VertexFormat$DrawMode
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.render.RenderSetup
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumer
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 */
package com.blacklist.render;

import com.blacklist.cosmetic.SahurMesh;
import com.blacklist.render.ColorUtil;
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

public final class SahurRenderer {
    public static final String STYLE = "Tung Tung Tung Sahur";
    private static final Identifier M = Identifier.of((String)"blacklist-client", (String)"models/pets/sahur/mesh.bin");
    private static final RenderLayer Y = SahurRenderer.j(false);
    private static final RenderLayer s = SahurRenderer.j(true);
    private static SahurMesh.Data n;
    private static long l;
    private static long I;

    private static RenderLayer j(boolean bl) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)(bl ? "sahur_strike" : "sahur_pet"))).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"particle/sprite")).withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.TRIANGLES).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(true).withoutBlend().withCull(true);
        if (bl) {
            builder.withShaderDefine("DITHER_FADE");
        }
        return RenderLayer.of((String)(bl ? "blacklist_sahur_strike" : "blacklist_sahur_pet"), (RenderSetup)RenderSetup.builder((RenderPipeline)builder.build()).texture("Sampler0", Identifier.of((String)"blacklist-client", (String)"models/pets/sahur/albedo.png")).build());
    }

    public static void renderMenu(MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider.Immediate buffers, float height) {
        prepare();float unit=height/n.height();
        Matrix4f matrix=new Matrix4f(matrices.peek().getPositionMatrix()).translate(0,1.5f,0)
                .scale(-unit,-unit,unit).translate(0,-n.minimumY(),0);
        var vertex=buffers.getBuffer(Y);float[] data=n.vertices();int[] colors=n.colors();
        for(int i=0;i<colors.length;i++) vertex.vertex(matrix,data[i*5],data[i*5+1],data[i*5+2]).texture(data[i*5+3],data[i*5+4]).color(colors[i]);
        buffers.draw();
    }

    public static void renderMenuCompanion(Render3D render, Vec3d position, float height) {
        prepare();float unit=height/n.height();
        Matrix4f matrix=new Matrix4f(render.poses().peek().getPositionMatrix())
                .translate((float)position.x,(float)position.y,(float)position.z)
                .scale(unit).translate(0,-n.minimumY(),0);
        Render3D.texturedModel(render.batch(),Y,matrix,n.vertices(),n.colors());
    }

    public static boolean ready() {
        return n != null && l == (long)PostEffects.resourceGeneration;
    }

    public static SahurMesh.Data data() {
        if (!SahurRenderer.ready()) {
            throw new IllegalStateException("Sahur asset is not prepared");
        }
        return n;
    }

    public static void prepare() {
        if (n != null && l == (long)PostEffects.resourceGeneration) {
            return;
        }
        n = null;
        try (InputStream inputStream = MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(M).getInputStream();){
            SahurMesh.Data data = SahurMesh.load(inputStream);
            ShaderManager.check(Y.getRenderPipeline());
            n = data;
            l = PostEffects.resourceGeneration;
            BlacklistLog.debug("Sahur", "Static mesh ready: {} triangles, resource generation {}", n.triangles(), l);
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Sahur asset load failed; reload resources to retry", iOException);
        }
    }

    public static void prepareStrike() {
        SahurRenderer.prepare();
        if (I == (long)PostEffects.resourceGeneration) {
            return;
        }
        ShaderManager.check(s.getRenderPipeline());
        I = PostEffects.resourceGeneration;
    }

    public static void render(Render3D render3D, Vec3d vec3d, Quaternionfc quaternionfc, float f) {
        if (!SahurRenderer.ready()) {
            return;
        }
        render3D.texturedModel(Y, vec3d, quaternionfc, f, n.vertices(), n.colors());
        RenderProfiler.add("Sahur triangles", n.triangles());
    }

    public static void render(MatrixStack matrixStack, RenderBatch renderBatch, Matrix4f matrix4f) {
        if (!SahurRenderer.ready()) {
            return;
        }
        Matrix4f matrix4f2 = new Matrix4f((Matrix4fc)matrixStack.peek().getPositionMatrix()).mul((Matrix4fc)matrix4f);
        Render3D.texturedModel(renderBatch, Y, matrix4f2, n.vertices(), n.colors());
        RenderProfiler.add("Sahur triangles", n.triangles());
    }

    public static void render(MatrixStack matrixStack, RenderBatch renderBatch, Matrix4f matrix4f, float[] fArray, int[] nArray) {
        if (!SahurRenderer.ready()) {
            return;
        }
        Matrix4f matrix4f2 = new Matrix4f((Matrix4fc)matrixStack.peek().getPositionMatrix()).mul((Matrix4fc)matrix4f);
        Render3D.texturedModel(renderBatch, Y, matrix4f2, fArray, nArray);
        RenderProfiler.add("Sahur triangles", nArray.length / 3);
    }

    public static void render(MatrixStack matrixStack, RenderBatch renderBatch, Matrix4f matrix4f, float[] fArray, int[] nArray, double d) {
        if (!SahurRenderer.ready() || d <= 0.001) {
            return;
        }
        Matrix4f matrix4f2 = new Matrix4f((Matrix4fc)matrixStack.peek().getPositionMatrix()).mul((Matrix4fc)matrix4f);
        VertexConsumer vertexConsumer = renderBatch.getBuffer(s);
        for (int i = 0; i < nArray.length; ++i) {
            int n = i * 5;
            vertexConsumer.vertex((Matrix4fc)matrix4f2, fArray[n], fArray[n + 1], fArray[n + 2]).texture(fArray[n + 3], fArray[n + 4]).color(ColorUtil.fade(nArray[i], d));
        }
        RenderProfiler.add("Sahur triangles", nArray.length / 3);
    }

    private SahurRenderer() {
    }

    static {
        l = -1L;
        I = -1L;
    }
}


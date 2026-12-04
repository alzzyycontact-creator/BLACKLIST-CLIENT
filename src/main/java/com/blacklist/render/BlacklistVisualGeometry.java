/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.render.RenderSetup
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumer
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.render;

import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class BlacklistVisualGeometry {
    private static final RenderLayer n = RenderLayer.of((String)"blacklist_glyphs", (RenderSetup)RenderSetup.builder((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)"blacklist/glyphs")).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withBlend(BlendFunction.LIGHTNING).withCull(false).build()).build());
    private static final RenderLayer q = RenderLayer.of((String)"blacklist_pearls", (RenderSetup)RenderSetup.builder((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)"blacklist/pearls")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"blacklist/pearl")).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(false).withBlend(BlendFunction.LIGHTNING).withCull(false).build()).texture("Sampler0", Identifier.of((String)"blacklist-client", (String)"shaders/blacklist/pearl_bloom.png")).build());
    private static final int[] C = new int[]{-1, 1, 1, -1};
    private static final int[] x = new int[]{1, 1, -1, -1};
    private static int J = -1;
    private final RenderBatch F;
    private final Matrix4f O;
    private final Vec3d s;
    private final Vector3f f;
    private final Vector3f k;

    public BlacklistVisualGeometry(MatrixStack matrixStack, RenderBatch renderBatch, CameraRenderState cameraRenderState) {
        if (J != PostEffects.resourceGeneration) {
            ShaderManager.check(n.getRenderPipeline());
            ShaderManager.check(q.getRenderPipeline());
            J = PostEffects.resourceGeneration;
        }
        this.F = renderBatch;
        this.O = matrixStack.peek().getPositionMatrix();
        this.s = cameraRenderState.pos;
        this.f = new Vector3f(1.0f, 0.0f, 0.0f).rotate((Quaternionfc)cameraRenderState.orientation);
        this.k = new Vector3f(0.0f, 1.0f, 0.0f).rotate((Quaternionfc)cameraRenderState.orientation);
    }

    private void q(VertexConsumer vertexConsumer, double d, double d2, double d3, int n) {
        vertexConsumer.vertex((Matrix4fc)this.O, (float)(d - this.s.x), (float)(d2 - this.s.y), (float)(d3 - this.s.z)).color(n);
    }

    public void ribbon(Vec3d vec3d, Vec3d vec3d2, double d, int n, int n2) {
        double d2;
        double d3 = vec3d2.x + -vec3d.x;
        double d4 = vec3d2.y + -vec3d.y;
        double d5 = vec3d2.z + -vec3d.z;
        if (d3 * d3 + d4 * d4 + d5 * d5 < 1.0E-10) {
            return;
        }
        double d6 = this.s.z + -vec3d.z;
        double d7 = this.s.y + -vec3d.y;
        double d8 = d4 * d6 - d5 * d7;
        double d9 = this.s.x + -vec3d.x;
        double d10 = d5 * d9 - d3 * d6;
        double d11 = d3 * d7 - d4 * d9;
        if (d8 * d8 + d10 * d10 + d11 * d11 < 1.0E-10) {
            d8 = this.f.x;
            d10 = this.f.y;
            d11 = this.f.z;
        }
        if ((d2 = Math.sqrt(d8 * d8 + d10 * d10 + d11 * d11)) < (double)1.0E-5f) {
            d11 = 0.0;
            d10 = 0.0;
            d8 = 0.0;
        } else {
            d8 /= d2;
            d10 /= d2;
            d11 /= d2;
        }
        double d12 = d * 0.5;
        VertexConsumer vertexConsumer = this.F.getBuffer(BlacklistVisualGeometry.n);
        this.q(vertexConsumer, vec3d.x + (d8 *= d12), vec3d.y + (d10 *= d12), vec3d.z + (d11 *= d12), n);
        this.q(vertexConsumer, vec3d2.x + d8, vec3d2.y + d10, vec3d2.z + d11, n2);
        this.q(vertexConsumer, vec3d2.x + -d8, vec3d2.y + -d10, vec3d2.z + -d11, n2);
        this.q(vertexConsumer, vec3d.x + -d8, vec3d.y + -d10, vec3d.z + -d11, n);
    }

    public void pearl(Vec3d vec3d, double d, int n) {
        VertexConsumer vertexConsumer = this.F.getBuffer(q);
        float f = (float)(d * 0.5);
        for (int i = 0; i < 4; ++i) {
            float f2 = (float)(vec3d.x - this.s.x) + (this.f.x * (float)C[i] + this.k.x * (float)x[i]) * f;
            float f3 = (float)(vec3d.y - this.s.y) + (this.f.y * (float)C[i] + this.k.y * (float)x[i]) * f;
            float f4 = (float)(vec3d.z - this.s.z) + (this.f.z * (float)C[i] + this.k.z * (float)x[i]) * f;
            vertexConsumer.vertex((Matrix4fc)this.O, f2, f3, f4).texture(C[i] < 0 ? 0.0f : 1.0f, x[i] < 0 ? 0.0f : 1.0f).color(n);
        }
    }
}


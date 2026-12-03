/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.pipeline.RenderPipeline$UniformDescription
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.client.gl.UniformType
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 */
package com.blacklist.render;

import com.blacklist.render.Gpu;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

public final class ShaderManager {
    public static final RenderPipeline WORLD = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET}).withLocation(Identifier.of((String)"blacklist-client", (String)"world")).build();
    public static final RenderPipeline HORIZONTAL = ShaderManager.e("horizontal", "blur_h", false);
    public static final RenderPipeline VERTICAL = ShaderManager.e("vertical", "blur_v", false);
    public static final RenderPipeline COPY = ShaderManager.e("copy", "copy", false);
    public static final RenderPipeline COMPOSITE = ShaderManager.e("composite", "bloom", true);
    public static final RenderPipeline BLUR_DOWN = ShaderManager.e("blur_down", "blur_down", false);
    public static final RenderPipeline BLUR_UP = ShaderManager.e("blur_up", "blur_up", false);
    public static final RenderPipeline BLUR_PANEL = ShaderManager.i();

    private static RenderPipeline i() {
        return RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withSampler("Source").withUniform("PanelParameters", UniformType.field_60031).withBlend(BlendFunction.TRANSLUCENT).withLocation(Identifier.of((String)"blacklist-client", (String)"blur_panel")).withVertexShader(Identifier.of((String)"blacklist-client", (String)"post/fullscreen")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"post/blur_panel")).withVertexFormat(VertexFormats.EMPTY, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    }

    private static RenderPipeline e(String string, String string2, boolean bl) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withSampler("Source");
        if (!string2.equals("copy")) {
            builder.withUniform("PostParameters", UniformType.field_60031);
        }
        if (bl) {
            builder.withBlend(BlendFunction.ADDITIVE);
        }
        return builder.withLocation(Identifier.of((String)"blacklist-client", (String)string)).withVertexShader(Identifier.of((String)"blacklist-client", (String)"post/fullscreen")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)("post/" + string2))).withVertexFormat(VertexFormats.EMPTY, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    }

    public static RenderPipeline.Builder copy(RenderPipeline renderPipeline) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withVertexShader(Gpu.vertexShader(renderPipeline)).withFragmentShader(Gpu.fragmentShader(renderPipeline)).withVertexFormat(renderPipeline.getVertexFormat(), renderPipeline.getVertexFormatMode()).withDepthTestFunction(renderPipeline.getDepthTestFunction()).withDepthWrite(renderPipeline.isWriteDepth()).withColorWrite(renderPipeline.isWriteColor(), renderPipeline.isWriteAlpha()).withCull(renderPipeline.isCull()).withPolygonMode(renderPipeline.getPolygonMode()).withColorLogic(renderPipeline.getColorLogic()).withDepthBias(renderPipeline.getDepthBiasScaleFactor(), renderPipeline.getDepthBiasConstant());
        renderPipeline.getBlendFunction().ifPresentOrElse(arg_0 -> ((RenderPipeline.Builder)builder).withBlend(arg_0), () -> ((RenderPipeline.Builder)builder).withoutBlend());
        renderPipeline.getSamplers().forEach(arg_0 -> ((RenderPipeline.Builder)builder).withSampler(arg_0));
        for (RenderPipeline.UniformDescription uniformDescription : renderPipeline.getUniforms()) {
            if (uniformDescription.textureFormat() == null) {
                builder.withUniform(uniformDescription.name(), uniformDescription.type());
                continue;
            }
            builder.withUniform(uniformDescription.name(), uniformDescription.type(), uniformDescription.textureFormat());
        }
        renderPipeline.getShaderDefines().comp_3104().forEach(arg_0 -> ((RenderPipeline.Builder)builder).withShaderDefine(arg_0));
        renderPipeline.getShaderDefines().comp_3103().forEach((string, string2) -> builder.withShaderDefine(string, Float.parseFloat(string2)));
        return builder;
    }

    public static void check(RenderPipeline renderPipeline) {
        if (!Gpu.compile(renderPipeline, null)) {
            throw new IllegalStateException("Pipeline " + String.valueOf(renderPipeline.getLocation()) + " failed; shader=" + String.valueOf(Gpu.fragmentShader(renderPipeline)) + "; diagnostics=" + String.valueOf(RenderSystem.getDevice().getLastDebugMessages()));
        }
    }
}


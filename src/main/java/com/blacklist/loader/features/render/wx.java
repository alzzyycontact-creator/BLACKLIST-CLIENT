/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.ShaderManager
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.PostEffects;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

public final class wx {
    private static int L = -1;
    private static final RenderLayer J = RenderLayer.of("blacklist_snowflakes", RenderSetup.builder(RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET).withLocation(Identifier.of("blacklist-client", "snowflakes")).withFragmentShader(Identifier.of("blacklist-client", "particle/snow")).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(false).withBlend(BlendFunction.TRANSLUCENT).withCull(false).build()).texture("Sampler0", Identifier.of("blacklist-client", "textures/particles/effects.png")).translucent().build());

    public static RenderLayer A() {
        if (L != PostEffects.resourceGeneration) {
            ShaderManager.check((RenderPipeline)J.getRenderPipeline());
            L = PostEffects.resourceGeneration;
        }
        return J;
    }

    private wx() {
    }
}


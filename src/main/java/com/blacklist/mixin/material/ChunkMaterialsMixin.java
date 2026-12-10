/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.systems.RenderPass
 *  net.minecraft.client.render.SectionRenderState
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package com.blacklist.mixin.material;

import com.blacklist.material.TerrainMaterials;
import com.blacklist.render.Gpu;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import net.minecraft.client.render.SectionRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={SectionRenderState.class})
public abstract class ChunkMaterialsMixin {
    @Redirect(method={"renderSection"}, at={@At(value="INVOKE", target="Lcom/mojang/blaze3d/systems/RenderPass;setPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V")})
    private void blacklist$material(RenderPass renderPass, RenderPipeline renderPipeline) {
        RenderPipeline renderPipeline2 = TerrainMaterials.replacement(renderPipeline);
        Gpu.setPipeline(renderPass, renderPipeline2);
        TerrainMaterials.bind(renderPass, renderPipeline2);
    }
}


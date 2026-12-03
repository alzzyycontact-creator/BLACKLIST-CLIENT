/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.client.util.Window
 *  net.minecraft.client.gui.render.GuiRenderer
 *  net.minecraft.client.gui.render.state.SimpleGuiElementRenderState
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.gui.ScreenRect
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.render.GuiWarp;
import com.blacklist.render.RoundedUi;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.util.Window;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gui.ScreenRect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={GuiRenderer.class})
public abstract class Ui3DGuiRendererMixin {
    @WrapOperation(method={"prepareSimpleElement"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;comp_4055()Lcom/mojang/blaze3d/pipeline/RenderPipeline;")})
    private RenderPipeline x(SimpleGuiElementRenderState simpleGuiElementRenderState, Operation<RenderPipeline> operation) {
        RenderPipeline renderPipeline = (RenderPipeline)operation.call(new Object[]{simpleGuiElementRenderState});
        if (GuiWarp.drawing() == null) {
            return renderPipeline;
        }
        RenderPipeline renderPipeline2 = RoundedUi.sized(renderPipeline);
        return renderPipeline2 != null ? renderPipeline2 : renderPipeline;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @WrapOperation(method={"prepareSimpleElement"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;setupVertices(Lnet/minecraft/client/render/VertexConsumer;)V")})
    private void I(SimpleGuiElementRenderState simpleGuiElementRenderState, VertexConsumer vertexConsumer, Operation<Void> operation) {
        GuiWarp.Projection projection = GuiWarp.drawing();
        if (projection == null) {
            operation.call(new Object[]{simpleGuiElementRenderState, vertexConsumer});
            return;
        }
        RenderPipeline renderPipeline = simpleGuiElementRenderState.comp_4055();
        GuiWarp.Shape shape = !RoundedUi.shape(renderPipeline) ? GuiWarp.Shape.PLAIN : (RoundedUi.sized(renderPipeline) != null ? GuiWarp.Shape.SIZED : GuiWarp.Shape.CORNERS);
        GuiWarp.Vertices vertices = GuiWarp.vertices(vertexConsumer, projection, renderPipeline.getVertexFormatMode() == VertexFormat.class_5596.field_27382, simpleGuiElementRenderState.comp_4069(), shape);
        try {
            operation.call(new Object[]{simpleGuiElementRenderState, vertices});
        }
        finally {
            vertices.finish();
        }
    }

    @WrapOperation(method={"prepareSimpleElement"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;comp_4069()Lnet/minecraft/client/gui/ScreenRect;")})
    private ScreenRect S(SimpleGuiElementRenderState simpleGuiElementRenderState, Operation<ScreenRect> operation) {
        GuiWarp.Projection projection = GuiWarp.drawing();
        ScreenRect screenRect = (ScreenRect)operation.call(new Object[]{simpleGuiElementRenderState});
        if (projection == null || screenRect == null) {
            return screenRect;
        }
        Window window = MinecraftClient.getInstance().getWindow();
        return projection.scissor(screenRect, window.getScaledWidth(), window.getScaledHeight());
    }
}

